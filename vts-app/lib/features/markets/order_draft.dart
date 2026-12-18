import 'market_book.dart';
import 'order_rules.dart';
import 'quote_stream.dart';

export 'order_rules.dart' show EntryKind, OrderRules;

class OrderDraft {
  const OrderDraft(
      {required this.account,
      required this.instrument,
      required this.kind,
      required this.buy,
      required this.lots,
      this.entry = '',
      this.stop = '',
      this.target = ''});
  final String account, lots, entry, stop, target;
  final Map<String, dynamic> instrument;
  final EntryKind kind;
  final bool buy;

  String get side => buy ? 'BUY' : 'SELL';
  String get label => '${kind.label}${buy ? '买入' : '卖出'}';
  String get type => switch (kind) {
        EntryKind.market => 'MARKET_ORDER',
        EntryKind.limit => 'LIMIT_${side}_ORDER',
        EntryKind.stop => 'STOP_LOSS_MARKET_${side}_ORDER',
      };

  // Preserve original decimal strings in the API payload, and validate lot
  // increments using scaled integers, without binary floating point remainder.
  static BigInt units(String value, {int decimals = 10}) {
    final parts = value.split('.');
    if (value.length > 32 ||
        parts.length > 2 ||
        parts.any(
            (s) => s.isEmpty || s.codeUnits.any((ch) => ch < 48 || ch > 57))) {
      throw const FormatException('请输入有效的正数');
    }
    final fraction =
        parts.length == 2 ? parts.last.replaceFirst(RegExp(r'0+$'), '') : '';
    if (fraction.length > decimals) throw FormatException('最多支持 $decimals 位小数');
    final amount = BigInt.parse(parts.first + fraction.padRight(decimals, '0'));
    if (amount <= BigInt.zero) throw const FormatException('数值必须大于零');
    return amount;
  }

  void validate(QuoteTick? q) {
    final rules = OrderRules.from(instrument);
    if (account.isEmpty ||
        q == null ||
        !q.fresh(DateTime.now().millisecondsSinceEpoch,
            lifetime: rules.lifetime) ||
        q.symbol != instrument['symbol'] ||
        q.group != '${instrument['accountGroupId']}') {
      throw const FormatException('等待当前账户的有效报价');
    }
    final reason = rules.restriction(buy, kind);
    if (reason != null) throw FormatException(reason);
    if (stop.isNotEmpty && !rules.stopLoss) {
      throw const FormatException('该合约不支持止损');
    }
    if (target.isNotEmpty && !rules.takeProfit) {
      throw const FormatException('该合约不支持止盈');
    }
    final conf = instrument['symbolConf'];
    final volume = units(lots);
    if (conf is! Map || conf['minTrade'] == null || conf['tradeStep'] == null) {
      throw const FormatException('缺少交易规格，请刷新行情');
    }
    final minimum = units('${conf['minTrade']}');
    final step = units('${conf['tradeStep']}');
    if (volume < minimum || (volume - minimum) % step != BigInt.zero) {
      throw FormatException('最小手数 ${conf['minTrade']}，步长 ${conf['tradeStep']}');
    }
    if (conf['maxTrade'] != null && volume > units('${conf['maxTrade']}')) {
      throw FormatException('最大手数 ${conf['maxTrade']}');
    }
    final digits = digitsOf(instrument);
    BigInt price(String value) => units(value, decimals: digits);
    final reference = price((buy ? q.ask : q.bid).toStringAsFixed(digits));
    final trigger = kind == EntryKind.market ? reference : price(entry);
    final distance = BigInt.from(rules.level!);
    void check(String label, BigInt value, BigInt base, {required bool below}) {
      final boundary = below ? base - distance : base + distance;
      if (below ? value > boundary : value < boundary) {
        throw FormatException(
            '$label须${below ? "不高于" : "不低于"} ${priceText(boundary, digits)}');
      }
    }

    if (kind != EntryKind.market) {
      check('挂单价', trigger, reference, below: (kind == EntryKind.limit) == buy);
    }
    // Market protection is checked against the exit side. Pending orders
    // use their trigger as the base for both stop loss and take profit.
    final exit = kind == EntryKind.market
        ? price((buy ? q.bid : q.ask).toStringAsFixed(digits))
        : trigger;
    if (stop.isNotEmpty) check('止损价', price(stop), exit, below: buy);
    if (target.isNotEmpty) check('止盈价', price(target), exit, below: !buy);
  }

  static String priceText(BigInt amount, int digits) {
    if (digits == 0) return '$amount';
    final text = amount.abs().toString().padLeft(digits + 1, '0');
    final cut = text.length - digits;
    return "${amount.isNegative ? '-' : ''}${text.substring(0, cut)}.${text.substring(cut)}";
  }

  Map<String, dynamic> get payload => {
        'tradeAccountId': account,
        'symbol': instrument['symbol'],
        'buySell': side,
        'type': type,
        'marginType': 'CROSS_MARGIN',
        'leverageMultiple': 1,
        'orderVolume': lots,
        if (kind != EntryKind.market) 'limitPrice': entry,
        if (stop.isNotEmpty) 'stopLoss': stop,
        if (target.isNotEmpty) 'takeProfit': target,
      };
}
