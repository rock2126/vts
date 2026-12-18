import 'package:flutter/material.dart';

import '../../core/theme/app_theme.dart';
import '../home/assets_page.dart';
import '../markets/account_metrics.dart';
import '../markets/market_book.dart';

class OrderRow extends StatefulWidget {
  const OrderRow(
      {required this.row,
      required this.kind,
      required this.account,
      required this.hidden,
      required this.action,
      required this.chart,
      super.key});
  final Instrument row;
  final String kind;
  final TradingAccount account;
  final bool hidden;
  final VoidCallback? action, chart;
  @override
  State<OrderRow> createState() => _OrderRowState();
}

class _OrderRowState extends State<OrderRow> {
  bool _open = false;

  @override
  Widget build(BuildContext context) {
    final row = widget.row;
    final account = widget.account;
    final pending = widget.kind == '挂单' || widget.kind == '已撤单';
    final closed = widget.kind == '已平仓';
    final cancelled = widget.kind == '已撤单';
    final side =
        switch (row['buySell']) { 'BUY' => '买入', 'SELL' => '卖出', _ => '—' };
    final type = switch (row['type']) {
      'LIMIT_BUY_ORDER' || 'LIMIT_SELL_ORDER' => '限价',
      'STOP_LOSS_MARKET_BUY_ORDER' || 'STOP_LOSS_MARKET_SELL_ORDER' => '止损市价',
      'MARKET_ORDER' => '市价',
      _ => ''
    };
    final volume = AccountMetrics.displayDecimal(row['orderVolume']) ?? '—';
    String price(String field) =>
        AccountMetrics.displayDecimal(row[field],
            minimumDigits:
                (int.tryParse('${row['symbolDecimal']}') ?? 0).clamp(0, 10)) ??
        '—';
    String money(String field) {
      if (widget.hidden) return '••••';
      final value = AccountMetrics.displayDecimal(row[field],
          minimumDigits: account.digits);
      return value == null ? '—' : '$value ${account.currency}'.trim();
    }

    String stamp(String field) => '${row[field] ?? '—'}';
    Color sideColor() => side == '买入'
        ? context.gain
        : side == '卖出'
            ? context.loss
            : context.muted;
    final amount = ValueListenableBuilder<AccountMetrics?>(
        valueListenable: account.metrics,
        builder: (_, metrics, __) {
          final pnl = widget.hidden
              ? '••••'
              : closed
                  ? money('profit')
                  : metrics?.byPosition['${row['id']}'] ?? '—';
          final neutral = widget.hidden ||
              pnl == '—' ||
              RegExp(r'^0(\.0+)?( |$)').hasMatch(pnl);
          return FittedBox(
              fit: BoxFit.scaleDown,
              child: Text(pnl,
                  style: AppTheme.figures.copyWith(
                      fontSize: 16,
                      color: neutral
                          ? context.muted
                          : pnl.startsWith('-')
                              ? context.loss
                              : context.gain)));
        });
    final line = pending
        ? '委托价 ${price('limitPrice')}'
        : closed
            ? "${price('startPrice')}  →  ${price('closePrice')}"
            : "开仓价 ${price('startPrice')}";
    return Material(
        color: context.panel,
        child: Column(children: [
          InkWell(
              onTap: () => setState(() => _open = !_open),
              child: Padding(
                  padding: const EdgeInsets.fromLTRB(13, 12, 9, 12),
                  child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(children: [
                          Expanded(
                              flex: 6,
                              child: Column(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Text('${row['symbol'] ?? '—'}',
                                        style: AppTheme.figures
                                            .copyWith(fontSize: 17)),
                                    const SizedBox(height: 3),
                                    Text(
                                        '${pending ? type : ''}$side · $volume 手',
                                        style: AppTheme.figures.copyWith(
                                            color: sideColor(), fontSize: 13))
                                  ])),
                          Expanded(
                              flex: 5,
                              child: Align(
                                  alignment: Alignment.centerRight,
                                  child: pending
                                      ? Text(cancelled ? '已撤单' : '委托中',
                                          style:
                                              TextStyle(color: context.muted))
                                      : amount)),
                          Icon(_open ? Icons.expand_less : Icons.expand_more,
                              color: context.muted, size: 19)
                        ]),
                        const SizedBox(height: 5),
                        Wrap(spacing: 14, runSpacing: 3, children: [
                          Text(line,
                              style: AppTheme.figures.copyWith(fontSize: 13)),
                          if (row[closed || cancelled
                                  ? 'finishTime'
                                  : 'createTime'] !=
                              null)
                            Text(
                                stamp(closed || cancelled
                                    ? 'finishTime'
                                    : 'createTime'),
                                style: TextStyle(
                                    fontSize: 12, color: context.muted))
                        ])
                      ]))),
          if (_open)
            Container(
                color: context.strip,
                padding:
                    const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                child: Column(children: [
                  for (final e in <String, String>{
                    '订单号': '${row['id'] ?? '—'}',
                    pending ? '委托时间' : '开仓时间': stamp('createTime'),
                    if (closed || cancelled)
                      cancelled ? '撤单时间' : '平仓时间': stamp('finishTime'),
                    '止损': row['stopLoss'] == null ? '未设置' : price('stopLoss'),
                    '止盈':
                        row['takeProfit'] == null ? '未设置' : price('takeProfit'),
                    if (!pending) '保证金': money('orderMargin'),
                    if (!pending) '手续费': money('handlingFees'),
                    if (!pending) '库存费': money('interestFees'),
                    if (closed) '已实现盈亏': money('profit'),
                  }.entries)
                    Padding(
                        padding: const EdgeInsets.symmetric(vertical: 4),
                        child: Row(children: [
                          Text(e.key,
                              style: TextStyle(
                                  fontSize: 13, color: context.muted)),
                          const SizedBox(width: 12),
                          Expanded(
                              child: Text(e.value,
                                  textAlign: TextAlign.end,
                                  style:
                                      AppTheme.figures.copyWith(fontSize: 13)))
                        ])),
                  if (widget.chart != null || !closed && !cancelled)
                    Row(children: [
                      if (widget.chart != null)
                        TextButton.icon(
                            onPressed: widget.chart,
                            icon: const Icon(Icons.candlestick_chart_outlined,
                                size: 19),
                            label: const Text('查看图表')),
                      const Spacer(),
                      if (!closed && !cancelled)
                        TextButton(
                            onPressed: widget.action,
                            style: TextButton.styleFrom(
                                foregroundColor: context.loss),
                            child: Text(pending ? '撤单' : '平仓'))
                    ])
                ]))
        ]));
  }
}
