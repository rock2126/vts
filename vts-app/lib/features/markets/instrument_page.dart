import 'package:flutter/material.dart';

import '../../core/theme/app_theme.dart';
import 'instrument_icon.dart';
import 'market_book.dart';
import 'market_session.dart';
import 'quote_view.dart';
import 'symbol_list.dart';

class InstrumentPage extends StatelessWidget {
  const InstrumentPage(
      {required this.book,
      required this.symbol,
      required this.order,
      this.chart,
      super.key});
  final MarketBook book;
  final Instrument symbol;
  final VoidCallback? chart;
  final ValueChanged<String> order;
  String _hm(int m) =>
      '${(m ~/ 60).toString().padLeft(2, '0')}:${(m % 60).toString().padLeft(2, '0')}';

  @override
  Widget build(BuildContext context) {
    final name = '${symbol['symbol']}';
    final config = symbol['symbolConf'];
    final hours = book.hours(symbol);
    Widget line(String label, Object? value) => Padding(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 10),
        child: Row(crossAxisAlignment: CrossAxisAlignment.start, children: [
          Text(label, style: TextStyle(color: context.muted)),
          const SizedBox(width: 12),
          Expanded(
              child: Text('${value ?? '—'}',
                  textAlign: TextAlign.end, style: prices))
        ]));
    return Scaffold(
        appBar: AppBar(title: Text('$name · 合约详情')),
        body: SafeArea(
            child: ListView(padding: const EdgeInsets.all(14), children: [
          Card(
              child: Column(children: [
            ListTile(
                leading: InstrumentIcon(name),
                title: Text(symbolLabel(symbol), style: prices),
                trailing: chart == null
                    ? null
                    : IconButton(
                        tooltip: '查看图表',
                        onPressed: chart,
                        icon: const Icon(Icons.candlestick_chart_outlined))),
            QuoteFrame(
                listenable: book.frames,
                builder: (context, _) {
                  final p = book.price(symbol);
                  return Column(children: [
                    line('市场状态',
                        p.session.closed ? p.session.description : p.label),
                    if (p.session.closed)
                      line('收盘价', p.close?.toStringAsFixed(digitsOf(symbol))),
                    if (p.last != null) ...[
                      line(
                          '末笔时间',
                          localStamp(
                              DateTime.fromMillisecondsSinceEpoch(p.last!.time),
                              seconds: true)),
                      line('卖出 / 买入',
                          '${p.last!.bid.toStringAsFixed(digitsOf(symbol))} / ${p.last!.ask.toStringAsFixed(digitsOf(symbol))}'),
                    ],
                    line('点差', p.spread),
                    if (!p.session.closed)
                      Padding(
                          padding: const EdgeInsets.all(12),
                          child: TwoWayPrice(
                              digits: digitsOf(symbol),
                              quote: p.live,
                              canBuy: p.canOrder("BUY"),
                              canSell: p.canOrder("SELL"),
                              disabledLabel: p.executable ? null : p.label,
                              select: (side) {
                                // Use the same origin as chart/list tickets, so a
                                // direct receipt link can return to the Trade tab.
                                Navigator.pop(context);
                                order(side);
                              })),
                  ]);
                })
          ])),
          MenuGroup('合约规格', [
            line('交易权限', book.rules(symbol).label),
            line(
                '挂单及止盈止损最小距离',
                book.rules(symbol).level == null
                    ? null
                    : '${book.rules(symbol).level} 点'),
            line('合约大小', config?['contractSize'] ?? symbol['contractSize']),
            line('价格小数位', symbol['symbolDecimal']),
            line('最小手数', config?['minTrade']),
            line('手数步长', config?['tradeStep']),
            line('最大手数', config?['maxTrade']),
            line('保证金币种', config?['prepaymentCurrency']),
            line('盈亏币种', config?['profitCurrency']),
          ]),
          if (hours != null)
            MenuGroup('常规交易时段 · ${hours.zone.name}', [
              for (final (index, day)
                  in ['一', '二', '三', '四', '五', '六', '日'].indexed)
                line(
                    '周$day',
                    hours.days[index + 1]?.isNotEmpty == true
                        ? hours.days[index + 1]!
                            .map((r) => '${_hm(r.$1)} – ${_hm(r.$2)}')
                            .join('\n')
                        : '休市')
            ]),
          if (hours != null)
            Padding(
                padding: const EdgeInsets.only(top: 10),
                child: Text('以上为合约当地时间，节假日时段以实际交易安排为准。',
                    style: TextStyle(fontSize: 12, color: context.muted))),
        ])));
  }
}
