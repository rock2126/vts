import '../markets/account_metrics.dart';
import '../markets/quote_stream.dart';
import 'package:flutter/material.dart';
import '../../core/theme/app_theme.dart';

class TradingAccount {
  TradingAccount(this.fields);
  final Map<String, dynamic> fields;
  final metrics = ValueNotifier<AccountMetrics?>(null);
  int get digits =>
      (int.tryParse('${fields['currencyDecimal']}') ?? 2).clamp(0, 10);
  List<Map<String, dynamic>>? _rows;
  DateTime? _loaded;
  Map<String, QuoteTick> _quotes = const {};
  int _revision = 0;
  bool _current = true;
  bool get isCurrent => _current;
  bool get needsRefresh =>
      _loaded == null || DateTime.now().difference(_loaded!).inSeconds >= 30;

  bool sameValuationInputs(TradingAccount next) {
    return _current &&
        const [
          'id',
          'accountGroupId',
          'currencyUnit',
          'currencyDecimal',
          'isSimulate',
          'status',
          'money',
          'margin',
          'isolatedMargin',
          'usableAdvanceCharge',
          'compelCloseRatio'
        ].every((key) => fields[key] == next.fields[key]);
  }

  void invalidate() {
    _current = false;
    _loaded = null;
    _quotes = const {};
    _revision++;
    _rows = null;
    metrics.value = null;
  }

  final snapshot = ValueNotifier<Future<List<Map<String, dynamic>>>?>(null);
  void positions(Future<List<Map<String, dynamic>>> future,
      {bool background = false}) async {
    final retain =
        background && _current && metrics.value != null && _rows != null;
    _current = true;
    final revision = ++_revision;
    snapshot.value = future;
    // A routine poll with unchanged account inputs can keep the last
    // complete valuation until it expires. Explicit reconciliation cannot.
    if (!retain) {
      _rows = null;
      _loaded = null;
      metrics.value = null;
    } else {
      revalue(_quotes);
    }
    try {
      final rows = await future;
      if (revision != _revision) return;
      _rows = rows;
      _loaded = DateTime.now();
      metrics.value = AccountMetrics.calculate(fields, rows, _quotes);
    } catch (_) {
      if (revision != _revision) return;
      _rows = null;
      _loaded = null;
      metrics.value = null;
    }
  }

  void revalue(Map<String, QuoteTick> quotes) {
    if (!_current) return;
    _quotes = quotes;
    final rows = _rows;
    if (rows == null ||
        _loaded == null ||
        DateTime.now().difference(_loaded!).inSeconds >= 60 ||
        _loaded!.isAfter(DateTime.now())) {
      metrics.value = null;
      return;
    }
    if (rows.isEmpty && metrics.value != null) return;
    metrics.value = AccountMetrics.calculate(fields, rows, quotes);
  }

  String get id => '${fields['id'] ?? ''}';
  String get suffix => id.length <= 4 ? id : id.substring(id.length - 4);
  bool get demo => fields['isSimulate'] == true;
  bool get live => fields['isSimulate'] == false;
  String get label => demo
      ? '模拟账户'
      : live
          ? '真实账户'
          : '交易账户';
  String get currency => '${fields['currencyUnit'] ?? ''}';
  String get badge => '$label  ·  $suffix';
  bool get tradingAllowed =>
      _current &&
      (demo || live) &&
      fields['status'] == 'ENABLE' &&
      fields['isTrade'] != false &&
      fields['enableTrade'] != false &&
      fields['enableConnect'] != false;
  String amount(String key) {
    final raw = '${fields[key]}';
    if (!RegExp(r'^-?\d+(\.\d+)?$').hasMatch(raw)) return '—';
    final digits =
        (int.tryParse('${fields['currencyDecimal']}') ?? 2).clamp(0, 10);
    final parts = raw.split('.');
    final decimals =
        parts.length > 1 ? parts.last.replaceFirst(RegExp(r'0+$'), '') : '';
    return decimals.isEmpty && digits == 0
        ? parts.first
        : '${parts.first}.${decimals.padRight(digits, '0')}';
  }
}

class BalancePanel extends StatelessWidget {
  const BalancePanel(
      {required this.account,
      required this.hidden,
      required this.toggle,
      this.actions,
      this.openPortfolio,
      super.key});
  final TradingAccount account;
  final bool hidden;
  final VoidCallback toggle;
  final Widget? actions;
  final VoidCallback? openPortfolio;
  @override
  Widget build(BuildContext context) => ValueListenableBuilder<AccountMetrics?>(
      valueListenable: account.metrics,
      builder: (context, m, child) {
        String value(String key) => hidden
            ? '••••••'
            : switch (key) {
                'net' => m?.equity ?? '—',
                'available' => m?.available ?? '—',
                'profit' => m?.profit ?? '—',
                'occupied' => m?.occupied ?? '—',
                'cross' => m?.crossEquity ?? '—',
                'rate' => m?.rate == null ? '—' : '${m!.rate}%',
                'maintenance' => m?.maintenance ?? '—',
                _ => account.amount(key)
              };
        String formatted(String key) {
          final raw = value(key);
          // Group only the integer digits, retaining server precision.
          return raw.replaceFirstMapped(
              RegExp(r'^-?\d+'),
              (match) => match[0]!.replaceAllMapped(
                  RegExp(r'(\d)(?=(\d{3})+$)'), (part) => '${part[1]},'));
        }

        Widget metric(String label, String key) {
          final amount = value(key);
          final pnl =
              key == 'profit' && !hidden ? double.tryParse(amount) : null;
          final color = pnl == null || pnl == 0
              ? context.ink
              : pnl > 0
                  ? context.gain
                  : context.loss;
          return Expanded(
              child: Padding(
                  padding: const EdgeInsets.only(right: 5),
                  child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        FittedBox(
                            fit: BoxFit.scaleDown,
                            child: Text(label,
                                style: TextStyle(
                                    color: context.muted, fontSize: 12))),
                        const SizedBox(height: 4),
                        FittedBox(
                            fit: BoxFit.scaleDown,
                            child: Text(formatted(key),
                                style: AppTheme.figures
                                    .copyWith(fontSize: 16, color: color)))
                      ])));
        }

        final visibility = IconButton(
            onPressed: toggle,
            tooltip: hidden ? '显示金额' : '隐藏金额',
            icon: Icon(
                hidden
                    ? Icons.visibility_off_outlined
                    : Icons.visibility_outlined,
                size: 19));
        if (openPortfolio != null) {
          return Material(
              color: context.strip,
              borderRadius: BorderRadius.circular(8),
              clipBehavior: Clip.antiAlias,
              child: InkWell(
                  onTap: openPortfolio,
                  child: Padding(
                      padding: const EdgeInsets.fromLTRB(14, 0, 8, 14),
                      child: Column(children: [
                        Row(children: [
                          Expanded(
                              child: FittedBox(
                                  alignment: Alignment.centerLeft,
                                  fit: BoxFit.scaleDown,
                                  child: Text(
                                      '${account.badge}  ·  ${account.currency}',
                                      style: TextStyle(
                                          fontSize: 14,
                                          fontWeight: FontWeight.w600,
                                          color: account.demo
                                              ? context.palette.primary
                                              : context.ink)))),
                          visibility,
                          Text('持仓',
                              style: TextStyle(
                                  fontSize: 13, color: context.muted)),
                          Icon(Icons.chevron_right,
                              color: context.muted, size: 18)
                        ]),
                        Row(children: [
                          metric('账户净值', 'net'),
                          metric('可用保证金', 'available'),
                          metric('浮动盈亏（含费用）', 'profit')
                        ])
                      ]))));
        }
        return Container(
            padding: const EdgeInsets.fromLTRB(14, 0, 10, 14),
            decoration: BoxDecoration(
                borderRadius: BorderRadius.circular(6), color: context.panel),
            child: Column(
                crossAxisAlignment: CrossAxisAlignment.stretch,
                children: [
                  Row(children: [
                    Expanded(
                        child: FittedBox(
                            alignment: Alignment.centerLeft,
                            fit: BoxFit.scaleDown,
                            child: Text('账户总览  ·  ${account.currency}',
                                style: const TextStyle(
                                    fontSize: 14,
                                    fontWeight: FontWeight.w600)))),
                    if (account.demo)
                      Text('模拟',
                          style: TextStyle(
                              fontSize: 13,
                              color: context.gain,
                              fontWeight: FontWeight.w600)),
                    visibility,
                  ]),
                  Row(children: [
                    metric('账户余额', 'money'),
                    metric('账户净值', 'net'),
                    metric('可用保证金', 'available')
                  ]),
                  const SizedBox(height: 14),
                  Row(children: [
                    metric('浮动盈亏（含费用）', 'profit'),
                    metric('占用保证金', 'occupied'),
                    metric('全仓保证金率', 'rate'),
                  ]),
                  if (m?.crossEquity != null || m?.maintenance != null) ...[
                    const SizedBox(height: 14),
                    Row(children: [
                      metric('全仓净值', 'cross'),
                      metric('维持保证金', 'maintenance'),
                      const Spacer()
                    ])
                  ],
                  if (m == null)
                    Padding(
                        padding: const EdgeInsets.only(top: 8),
                        child: Text('等待持仓或最新行情，可下拉刷新',
                            style:
                                TextStyle(fontSize: 12, color: context.muted))),
                  if (actions != null) ...[const SizedBox(height: 16), actions!]
                ]));
      });
}
