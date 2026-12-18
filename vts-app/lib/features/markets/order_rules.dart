/// Order codes and direction rules mirror TradeValidateServiceImpl. Prices
/// can still be displayed when the contract does not permit new positions.
enum EntryKind {
  market('市价'),
  limit('限价'),
  stop('止损市价');

  const EntryKind(this.label);
  final String label;

  String code(bool buy) => switch (this) {
        EntryKind.market => '10',
        EntryKind.limit => buy ? '40' : '50',
        EntryKind.stop => buy ? '80' : '90',
      };
}

class OrderRules {
  OrderRules._(this.license, this.types, this.level, this.lifetime);
  final String license;
  final Set<String> types;
  final int? level;
  final int lifetime;

  factory OrderRules.from(Map row) {
    final raw = row['symbolConf'];
    final conf = raw is Map ? raw : const {};
    final orderTypes = conf['orderType'];
    final types = (orderTypes is List ? orderTypes : '$orderTypes'.split(','))
        .map((e) => '$e'.trim())
        .toSet();
    final level = int.tryParse('${conf["limitStopLevel"]}');
    final delay = conf['quotationDelay'];
    final seconds = delay == null ? 15 : int.tryParse('$delay') ?? 0;
    return OrderRules._(
        '${conf["tradeLicense"]}',
        types,
        level != null && level >= 0 ? level : null,
        seconds.clamp(0, 15) * 1000);
  }

  bool get stopLoss => types.contains('20');
  bool get takeProfit => types.contains('30');
  String get label => switch (license) {
        '10' || 'ENABLE' => '双向交易',
        '30' || 'ONLY_BUY' => '仅买入',
        '40' || 'ONLY_SELL' => '仅卖出',
        '50' || 'ONLY_CLOSE' => '仅平仓',
        '20' || 'DISABLED' => '禁止交易',
        _ => '交易权限待确认'
      };

  bool allows(bool buy, [EntryKind? kind]) {
    if (level == null || lifetime == 0) return false;
    final permitted = switch (license) {
      '10' || 'ENABLE' => true,
      '30' || 'ONLY_BUY' => buy,
      '40' || 'ONLY_SELL' => !buy,
      _ => false,
    };
    return permitted &&
        (kind != null
            ? types.contains(kind.code(buy))
            : EntryKind.values.any((k) => types.contains(k.code(buy))));
  }

  String? restriction(bool buy, [EntryKind? kind]) {
    if (level == null || lifetime == 0) return '交易规格待确认';
    if (!allows(buy)) {
      if (license == 'ENABLE' || license == '10') return '不支持当前方向的订单';
      return label;
    }
    if (kind != null && !allows(buy, kind)) return '不支持该订单类型';
    return null;
  }
}
