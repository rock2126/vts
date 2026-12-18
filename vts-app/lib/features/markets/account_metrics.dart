import 'dart:convert';
import '../../core/models/order_identity.dart';
import 'quote_stream.dart';
import 'quote_view.dart';

// Decimal arithmetic with explicit truncation points matching the web worker.
// Keep division as a ratio until the next display or settlement boundary.
class _Amount {
  const _Amount(this.n, this.d);
  final BigInt n, d;
  static final zero = _Amount(BigInt.zero, BigInt.one);
  static final hundred = _Amount(BigInt.from(100), BigInt.one);
  factory _Amount.read(Object? raw) {
    final s = '$raw';
    // Java BigDecimal can serialize fees as 0E-8 or 1.23E-7.
    // Bound the exponent before allocating powers of ten.
    final match = s.length <= 48 ? _decimal.firstMatch(s) : null;
    if (match == null) throw const FormatException('Missing amount');
    final fraction = match[2] ?? '';
    final exponent = int.parse(match[3] ?? '0');
    if (exponent.abs() > 48) throw const FormatException('Invalid exponent');
    final n = BigInt.parse('${match[1]}$fraction', radix: 10);
    if (n == BigInt.zero) return zero;
    final scale = fraction.length - exponent;
    final power = BigInt.from(10).pow(scale.abs());
    return scale < 0 ? _Amount(n * power, BigInt.one) : _Amount(n, power);
  }

  static final _decimal =
      RegExp(r'^(-?\d+)(?:\.(\d+))?(?:[eE]([+-]?\d{1,2}))?$');

  _Amount operator +(_Amount other) => d == other.d
      ? _Amount(n + other.n, d)
      : _Amount(n * other.d + other.n * d, d * other.d);
  _Amount operator -(_Amount other) => this + _Amount(-other.n, other.d);
  _Amount operator *(_Amount other) => _Amount(n * other.n, d * other.d);
  _Amount operator /(_Amount other) {
    if (other.n <= BigInt.zero) throw const FormatException('Invalid divisor');
    return _Amount(n * other.d, d * other.n);
  }

  _Amount truncate(int digits) {
    final scale = BigInt.from(10).pow(digits);
    return _Amount(n * scale ~/ d, scale);
  }

  _Amount get absolute => _Amount(n.abs(), d);
  String format(int digits) {
    final v = truncate(digits).n;
    if (digits == 0) return '$v';
    final s = v.abs().toString().padLeft(digits + 1, '0');
    final cut = s.length - digits;
    return "${v.isNegative ? '-' : ''}${s.substring(0, cut)}.${s.substring(cut)}";
  }
}

class AccountMetrics {
  const AccountMetrics(
      {required this.equity,
      required this.available,
      required this.profit,
      required this.occupied,
      required this.crossEquity,
      required this.rate,
      required this.maintenance,
      required this.byPosition});
  final String equity, profit, occupied;
  final String? available, crossEquity, rate, maintenance;
  final Map<String, String> byPosition;

  // Keep reported fee and profit precision, including scientific BigDecimal
  // values, without passing order IDs or money through double.
  static String? displayDecimal(Object? raw, {int minimumDigits = 0}) {
    try {
      final amount = _Amount.read(raw);
      final digits = amount.d.toString().length - 1;
      final text = amount.format(digits);
      final significant = digits == 0
          ? 0
          : text.split('.').last.replaceFirst(RegExp(r'0+$'), '').length;
      return amount
          .format(significant > minimumDigits ? significant : minimumDigits);
    } on FormatException {
      return null;
    }
  }

  static String? estimated(Object? raw, int digits) {
    try {
      return _Amount.read(raw).absolute.format(digits);
    } on FormatException {
      return null;
    }
  }

  static String? capacity(String? available, String? oneLot, int digits) {
    if (available == null || oneLot == null) return null;
    try {
      final money = _Amount.read(available);
      if (money.n.isNegative) return null;
      return (money / _Amount.read(oneLot).absolute).format(digits);
    } on FormatException {
      return null;
    }
  }

  // Mirrors vts-client/src/mobx/ws.worker.ts. Never value a missing quote as
  // zero P/L, or silently treat a missing conversion pair as a 1:1 rate.
  static AccountMetrics? calculate(Map<String, dynamic> account,
      List<Map<String, dynamic>> positions, Map<String, QuoteTick> quotes) {
    try {
      final digits =
          (int.tryParse('${account['currencyDecimal']}') ?? 2).clamp(0, 10);
      final currency = account['currencyUnit'];
      final group = account['accountGroupId'];
      final money = _Amount.read(account['money']);
      final cross = _Amount.read(account['margin']);
      final isolated = _Amount.read(account['isolatedMargin']);
      final occupied = (cross + isolated).truncate(digits);
      var total = _Amount.zero, isolatedEquity = _Amount.zero;
      var hasCross = false;
      final byPosition = <String, String>{};
      QuoteTick? get(String symbol) {
        final q = quotes['$group/$symbol'];
        return q != null && q.live && q.group == '$group' && q.symbol == symbol
            ? q
            : null;
      }

      for (final p in positions) {
        if (group == null ||
            currency == null ||
            p['symbol'] == null ||
            !orderBelongsTo(p, '${account['id'] ?? ''}') ||
            (p['accountGroupId'] != null &&
                '${p['accountGroupId']}' != '$group')) {
          return null;
        }
        final raw = p['conf'];
        final conf = raw is String ? jsonDecode(raw) : raw;
        if (conf is! Map || conf['profitCurrency'] == null) return null;
        final q = get('${p['symbol']}');
        if (q == null || !const ['BUY', 'SELL'].contains(p['buySell'])) {
          return null;
        }
        final buy = p['buySell'] == 'BUY';
        final open = _Amount.read(p['startPrice']);
        final volume = _Amount.read(p['orderVolume']);
        final size = _Amount.read(conf['contractSize']);
        if (open.n <= BigInt.zero ||
            size.n <= BigInt.zero ||
            volume.n <= BigInt.zero) {
          return null;
        }
        final precision =
            (int.tryParse('${p['symbolDecimal']}') ?? 10).clamp(0, 10);
        final close =
            _Amount.read((buy ? q.bid : q.ask).toStringAsFixed(precision));
        var gross = (buy ? close - open : open - close) * volume * size;
        final unit = conf['profitCurrency'];
        if (unit != currency) {
          final div = get('$currency$unit'), mul = get('$unit$currency');
          final fx = div ?? mul;
          if (fx == null) return null;
          final factor = _Amount.read(buy ? fx.bid : fx.ask);
          gross = div != null ? gross / factor : gross * factor;
        }
        final net = gross +
            _Amount.read(p['handlingFees'] ?? 0) -
            _Amount.read(p['paidHandlingFees'] ?? 0) +
            _Amount.read(p['interestFees'] ?? 0);
        total = total + net.truncate(digits);
        if (p['id'] != null) byPosition['${p['id']}'] = gross.format(digits);
        if (p['marginType'] == 'ISOLATED_MARGIN') {
          isolatedEquity = isolatedEquity +
              _Amount.read(p['orderMargin']) +
              gross.truncate(digits);
        } else if (p['marginType'] == 'CROSS_MARGIN') {
          hasCross = true;
        } else {
          return null;
        }
      }
      if (!hasCross && cross.n != BigInt.zero) return null;
      if (positions.isEmpty && isolated.n != BigInt.zero) return null;
      final equity = money + total;
      final crossEquity = (equity - isolatedEquity.truncate(2)).truncate(2);
      final available = money - occupied;
      final mode = account['usableAdvanceCharge'];
      final free = mode == 'PROFIT_LOSS'
          ? available + total
          : mode == 'NOT_PROFIT_LOSS' || total.n == BigInt.zero
              ? available
              : null;
      final ratio = positions.firstOrNull?['compelCloseRatio'] ??
          account['compelCloseRatio'];
      final used = cross.truncate(2);
      return AccountMetrics(
          equity: equity.format(digits),
          profit: total.format(digits),
          occupied: occupied.format(digits),
          available: free?.format(digits),
          crossEquity: hasCross ? crossEquity.format(2) : null,
          rate: hasCross && used.n > BigInt.zero
              ? (crossEquity * _Amount.hundred / used).format(2)
              : null,
          maintenance: hasCross && ratio != null
              ? (used * _Amount.read(ratio) / _Amount.hundred).format(2)
              : null,
          byPosition: byPosition);
    } on FormatException {
      return null;
    }
  }
}
