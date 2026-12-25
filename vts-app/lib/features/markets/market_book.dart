import 'dart:async';
import 'package:flutter/foundation.dart';

import 'market_session.dart';
import 'order_rules.dart';
import 'quote_stream.dart';

typedef Instrument = Map<String, dynamic>;
String instrumentKey(Map row) => "${row['accountGroupId']}/${row['symbol']}";

double? positivePrice(Object? value) {
  final parsed = double.tryParse('$value');
  return parsed != null && parsed.isFinite && parsed > 0 ? parsed : null;
}

extension CustomerPrices on QuoteTick {
  // Feed fields use the dealer's side, as in vts-client getCurrentQuote.
  double get bid => buy;
  double get ask => sell;
  bool validAt(int now) =>
      timestamp != null &&
      timestamp! > 0 &&
      timestamp! <= now + 5000 &&
      bid.isFinite &&
      ask.isFinite &&
      bid > 0 &&
      ask >= bid;
  bool fresh(int now, {int lifetime = 15000}) =>
      lifetime > 0 && validAt(now) && now - timestamp! < lifetime;

  bool get live => fresh(DateTime.now().millisecondsSinceEpoch);
  String spread(int digits) => (double.parse(ask.toStringAsFixed(digits)) -
          double.parse(bid.toStringAsFixed(digits)))
      .toStringAsFixed(digits);
}

/// A closing pair is display-only. It cannot be submitted to OrderDraft,
/// sent to TradingView as a new bar, or used to revalue positions.
typedef ClosingPair = ({double bid, double ask, int time});

ClosingPair? closingPair(Instrument row, QuoteTick? last, int now) {
  final ticker = row['symbolNewTicker'];
  final start = ticker is Map ? int.tryParse('${ticker['time']}') : null;
  ClosingPair? best;
  void consider(int? time, double? bid, double? ask) {
    if (time == null ||
        time <= 0 ||
        time > now ||
        time <= (best?.time ?? 0) ||
        bid == null ||
        ask == null ||
        !bid.isFinite ||
        !ask.isFinite ||
        bid <= 0 ||
        ask < bid) {
      return;
    }
    best = (bid: bid, ask: ask, time: time);
  }

  if (last != null && '${last.group}/${last.symbol}' == instrumentKey(row)) {
    consider(last.timestamp, last.bid, last.ask);
  }
  for (final key in ['symbolNewPrice', 'symbolClosingQuote']) {
    final data = row[key];
    if (data is! Map) continue;
    final time = int.tryParse('${data['id']}');
    // The latest daily bar can be backfilled independently of the tick feed.
    // Check a recovered pair against its own trading day (including DST).
    if (key == 'symbolClosingQuote') {
      final session = int.tryParse('${data['sessionStart']}');
      if (session == null ||
          session <= 0 ||
          time == null ||
          time < session ||
          time >= session + Duration.millisecondsPerHour * 25 ||
          (start != null && time >= start && session < start)) {
        continue;
      }
    }
    consider(time, positivePrice(data['buy']), positivePrice(data['sell']));
  }
  return best;
}

class MarketPrice {
  MarketPrice(this.row, this.session, QuoteTick? tick,
      {required int now,
      this.reconnecting = false,
      OrderRules? rules,
      QuoteTick? previous})
      : rules = rules ?? OrderRules.from(row) {
    final fresh = tick?.fresh(now, lifetime: this.rules.lifetime) == true;
    live = !session.closed && !reconnecting && fresh ? tick : null;
    // List rows can show a dated reference during sync, expiry or reconnect.
    // Keep it out of live, bid/ask, change, charts, orders and valuations.
    final pair = live == null ? closingPair(row, previous ?? tick, now) : null;
    last = session.closed ? pair : null;
    reference = session.closed ? null : pair;
    expired = (tick != null && !fresh) ||
        (reference != null && now - reference!.time >= this.rules.lifetime);
  }

  final Instrument row;
  final SessionStatus session;
  final OrderRules rules;
  late final QuoteTick? live;
  late final ClosingPair? last, reference;
  late final bool expired;
  final bool reconnecting;
  bool canOrder(String side) =>
      executable &&
      (side == 'BUY' || side == 'SELL') &&
      rules.allows(side == 'BUY');
  bool get executable => session.canTrade && live != null;
  double? get bid => live?.bid ?? last?.bid;
  double? get ask => live?.ask ?? last?.ask;
  int? get time => live?.timestamp ?? last?.time;
  double? daily(String field) {
    final bar = row['symbolNewTicker'];
    return bar is Map ? positivePrice(bar[field]) : null;
  }

  double? get close => session.closed ? daily('close') : null;
  double? get change {
    final open = daily('open');
    final value = session.closed ? close : bid;
    if (open == null || value == null) return null;
    final percent = (value / open - 1) * 100;
    return percent.isFinite ? percent : null;
  }

  String get label {
    if (session.closed) return session.label;
    if (reconnecting) return '重新连接中';
    if (expired) return '报价过期';
    if (reference != null) return '同步报价';
    if (live == null) return '等待报价';
    return session.canTrade ? '实时' : session.label;
  }

  String get spread {
    final digits = digitsOf(row);
    if (bid == null || ask == null) return '—';
    return (double.parse(ask!.toStringAsFixed(digits)) -
            double.parse(bid!.toStringAsFixed(digits)))
        .toStringAsFixed(digits);
  }
}

int digitsOf(Map row) =>
    (int.tryParse('${row['symbolDecimal']}') ?? 2).clamp(0, 10);

/// Account-scoped. Only list renderers subscribe to frames. Chart and ticket
/// consumers receive the unthrottled stream and session/disconnect changes.
class MarketBook extends ChangeNotifier {
  final watch = ValueNotifier<Set<String>>({});
  final frames = ValueNotifier<int>(0);
  final _events = StreamController<QuoteTick>.broadcast();
  final Map<String, QuoteTick> _latest = {};
  final Map<String, QuoteTick> _lastSeen = {};
  final Map<String, Instrument> _byKey = {};
  final Map<String, OrderRules> _rules = {};
  final Map<String, ContractHours?> _hours = {};
  final Map<String, SessionStatus> _statuses = {};
  Map<String, bool> _allowed = {};
  Map<String, SymbolHolidayStatus> _holidayStatuses = {};
  List<Instrument> rows = const [];
  int _minute = -1, _notifiedMinute = -1;
  bool reconnecting = false;
  bool _disposed = false;
  Timer? _paint;
  Map<String, QuoteTick> get quotes => _latest;

  void replace(List<Instrument> instruments) {
    rows = instruments;
    _hours.clear();
    _byKey.clear();
    _rules.clear();
    _allowed = {};
    _holidayStatuses = {};
    for (final row in rows) {
      _byKey[instrumentKey(row)] = row;
      _rules[instrumentKey(row)] = OrderRules.from(row);
      final conf = row['symbolConf'];
      _hours[instrumentKey(row)] =
          ContractHours.parse(conf is Map ? conf['tradeTimeConf'] : null);
    }
    _latest.removeWhere((key, _) => !_hours.containsKey(key));
    _lastSeen.removeWhere((key, _) => !_hours.containsKey(key));
    _invalidate();
  }

  void calendar(
    Map<String, bool> holidayAllowed, {
    Map<String, SymbolHolidayStatus> holidayStatuses = const {},
  }) {
    _allowed = holidayAllowed;
    _holidayStatuses = holidayStatuses;
    _invalidate();
  }

  void _invalidate() {
    _statuses.clear();
    notifyListeners();
    frames.value++;
  }

  void pulse(DateTime now) {
    final minute = now.millisecondsSinceEpoch ~/ 60000;
    if (minute != _notifiedMinute) {
      _notifiedMinute = _minute = minute;
      _invalidate();
    } else if (rows.isNotEmpty && _paint == null) {
      frames.value++;
    }
  }

  void connection({required bool retry}) {
    reconnecting = retry;
    if (retry) _latest.clear();
    notifyListeners();
    frames.value++;
  }

  ContractHours? hours(Instrument row) => _hours[instrumentKey(row)];
  SessionStatus status(Instrument row, {DateTime? at}) {
    final now = at ?? DateTime.now();
    final key = instrumentKey(row);
    if (_disposed || !_hours.containsKey(key)) {
      return const SessionStatus(SessionState.unknown);
    }
    final minute = now.millisecondsSinceEpoch ~/ 60000;
    if (minute != _minute) {
      _minute = minute;
      _statuses.clear();
    }
    return _statuses.putIfAbsent(key, () {
      final symbol = row['symbol'];
      final allowed = _allowed[symbol];
      final detail = _holidayStatuses[symbol];
      final contract = hours(row);
      if (allowed == false) {
        return contract?.status(
              now,
              holidayAllowed: false,
              holidayEndTime: detail?.endTime,
              holidayRanges: detail?.windows ?? const [],
            ) ??
            const SessionStatus(SessionState.holiday);
      }
      return contract?.status(
            now,
            holidayAllowed: allowed,
            holidayEndTime: detail?.endTime,
            holidayRanges: detail?.windows ?? const [],
          ) ??
          const SessionStatus(SessionState.unknown);
    });
  }

  MarketPrice price(Instrument row, {DateTime? at}) {
    final now = at ?? DateTime.now();
    final key = instrumentKey(row);
    final current = _byKey[key] ?? row;
    final session = status(current, at: now);
    return MarketPrice(current, session, _latest[key],
        previous: _lastSeen[key],
        now: now.millisecondsSinceEpoch,
        reconnecting: reconnecting,
        rules: _rules[key]);
  }

  OrderRules rules(Instrument row) =>
      _rules[instrumentKey(row)] ?? OrderRules.from(row);
  Instrument? current(Instrument row) => _byKey[instrumentKey(row)];

  QuoteTick? latest(Instrument row) => _latest[instrumentKey(row)];
  Stream<QuoteTick> ticks(Instrument row) {
    final key = instrumentKey(row);
    return _events.stream.where((q) => '${q.group}/${q.symbol}' == key);
  }

  void accept(QuoteTick tick) {
    final key = '${tick.group}/${tick.symbol}';
    final now = DateTime.now().millisecondsSinceEpoch;
    if (_disposed ||
        reconnecting ||
        !_hours.containsKey(key) ||
        !tick.validAt(now) ||
        (_lastSeen[key]?.timestamp ?? 0) > tick.timestamp!) {
      return;
    }
    _lastSeen[key] = tick;
    if (tick.fresh(now)) {
      _latest[key] = tick;
      _events.add(tick);
    }
    _paint ??= Timer(const Duration(milliseconds: 200), () {
      _paint = null;
      frames.value++;
    });
  }

  @override
  void dispose() {
    _disposed = true;
    _paint?.cancel();
    _events.close();
    _latest.clear();
    _lastSeen.clear();
    watch.dispose();
    frames.dispose();
    super.dispose();
  }
}
