import 'strategies.dart';
import 'dart:math' as math;
import 'package:flutter/material.dart';
import '../../core/network/vts_api_client.dart';
import '../../core/theme/app_theme.dart';
import '../insights/insights_page.dart';
import '../insights/insights_repository.dart';
import '../markets/chart_history.dart';
import '../markets/quote_stream.dart';
import '../markets/quote_view.dart';
import '../profile/risk_disclosure_page.dart';
import '../social/social_page.dart';
import '../social/social_repository.dart';

typedef Instrument = Map<String, dynamic>;

class Dashboard extends StatelessWidget {
  const Dashboard(
      {required this.api,
      required this.insights,
      required this.rows,
      required this.accountId,
      required this.quote,
      required this.open,
      required this.trade,
      required this.switchAccount,
      required this.refresh,
      super.key});
  final VtsApiClient api;
  final String accountId;
  final InsightsRepository insights;
  final List<Instrument> rows;
  final QuoteTick? Function(Instrument) quote;
  final void Function(Instrument, {String? interval}) open;
  final VoidCallback trade, switchAccount;
  final Future<void> Function() refresh;
  double? _change(Instrument r) {
    final price = quote(r);
    final start = double.tryParse('${r['symbolNewTicker']?['open']}') ?? 0;
    if (price == null || !price.live || start <= 0 || !start.isFinite) {
      return null;
    }
    return (price.bid / start - 1) * 100;
  }

  void _rank(BuildContext context) {
    final changes = [
      for (final r in rows)
        if (_change(r) != null) (r, _change(r)!)
    ];
    changes.sort((a, b) => b.$2.compareTo(a.$2));
    showModalBottomSheet<void>(
        context: context,
        showDragHandle: true,
        isScrollControlled: true,
        builder: (ctx) => FractionallySizedBox(
            heightFactor: .74,
            child: SafeArea(
                child: DefaultTabController(
                    length: 2,
                    child: Column(children: [
                      const Text('涨跌排行 · 较开盘快照',
                          style: TextStyle(
                              fontWeight: FontWeight.bold, fontSize: 18)),
                      const TabBar(tabs: [Tab(text: '涨幅榜'), Tab(text: '跌幅榜')]),
                      Expanded(
                          child: TabBarView(children: [
                        for (final rise in [true, false])
                          Builder(builder: (_) {
                            final list = (rise ? changes : changes.reversed)
                                .where((p) => rise ? p.$2 > 0 : p.$2 < 0)
                                .toList();
                            if (list.isEmpty) {
                              return const Center(child: Text('暂无符合条件的报价'));
                            }
                            return ListView.builder(
                                itemCount: list.length,
                                itemBuilder: (_, i) {
                                  final (row, move) = list[i];
                                  return ListTile(
                                      leading: Text('${i + 1}'),
                                      title: Text('${row['symbol']}'),
                                      trailing: Text(
                                          '${move.toStringAsFixed(2)}%',
                                          style: AppTheme.figures.copyWith(
                                              color:
                                                  rise ? upColor : downColor)),
                                      onTap: () {
                                        Navigator.pop(ctx);
                                        open(row);
                                      });
                                });
                          })
                      ]))
                    ])))));
  }

  @override
  Widget build(BuildContext context) {
    final byName = {for (final r in rows) '${r['symbol']}': r};
    final picks = <Instrument>{
      for (final name in ['XAUUSD', 'EURUSD', 'UKOIL', 'USOIL', 'BTC'])
        if (byName.containsKey(name)) byName[name]!,
      ...rows
    }.take(3);
    void push(Widget w) =>
        Navigator.push(context, MaterialPageRoute<void>(builder: (_) => w));
    Widget quick(IconData icon, String name, Color color, VoidCallback tap) =>
        Expanded(
            child: InkWell(
                onTap: tap,
                child: Padding(
                    padding: const EdgeInsets.symmetric(vertical: 12),
                    child: Column(children: [
                      Icon(icon, color: color, size: 27),
                      const SizedBox(height: 7),
                      Text(name, style: const TextStyle(fontSize: 12))
                    ]))));
    return DefaultTabController(
        length: 3,
        child: NestedScrollView(
            headerSliverBuilder: (ctx, scrolled) => [
                  SliverToBoxAdapter(
                      child: Padding(
                          padding: const EdgeInsets.fromLTRB(14, 12, 14, 0),
                          child: Column(children: [
                            Material(
                                clipBehavior: Clip.antiAlias,
                                borderRadius: BorderRadius.circular(12),
                                child: Ink(
                                    decoration: const BoxDecoration(
                                        gradient: LinearGradient(colors: [
                                      Color(0xff0659d4),
                                      Color(0xff418cff)
                                    ])),
                                    child: InkWell(
                                        onTap: trade,
                                        child: Padding(
                                            padding: const EdgeInsets.fromLTRB(
                                                18, 15, 14, 15),
                                            child: Row(children: [
                                              Expanded(
                                                  child: Column(
                                                      crossAxisAlignment:
                                                          CrossAxisAlignment
                                                              .start,
                                                      children: [
                                                    const Text('全球市场',
                                                        style: TextStyle(
                                                            color: Colors.white,
                                                            fontSize: 23,
                                                            fontWeight:
                                                                FontWeight
                                                                    .bold)),
                                                    const SizedBox(height: 7),
                                                    Text(
                                                        '查看 ${rows.length} 个交易品种  ›',
                                                        style: const TextStyle(
                                                            color: Colors.white,
                                                            fontSize: 13))
                                                  ])),
                                              const Icon(
                                                  Icons
                                                      .candlestick_chart_rounded,
                                                  size: 70,
                                                  color: Color(0x65ffffff)),
                                              const Icon(
                                                  Icons.trending_up_rounded,
                                                  size: 48,
                                                  color: Colors.white)
                                            ]))))),
                            const SizedBox(height: 10),
                            Card(
                                child: Row(children: [
                              quick(
                                  Icons.leaderboard_rounded,
                                  '涨跌排行',
                                  const Color(0xffef8058),
                                  () => _rank(context)),
                              quick(Icons.account_balance_wallet_rounded,
                                  '切换账户', AppTheme.blue, switchAccount),
                              quick(
                                  Icons.groups_rounded,
                                  '跟单交易',
                                  const Color(0xff08a994),
                                  () => push(SocialPage(
                                      repository: SocialRepository(api),
                                      accountId: accountId))),
                              quick(
                                  Icons.menu_book_rounded,
                                  '风险披露',
                                  const Color(0xffbc7831),
                                  () => push(const RiskDisclosurePage()))
                            ])),
                            Row(children: [
                              const Text('精选行情',
                                  style: TextStyle(
                                      fontWeight: FontWeight.w700,
                                      fontSize: 17)),
                              const Spacer(),
                              IconButton(
                                  tooltip: '刷新行情',
                                  onPressed: refresh,
                                  icon: const Icon(Icons.refresh, size: 19)),
                              TextButton(
                                  onPressed: trade, child: const Text('全部  ›'))
                            ]),
                            Card(
                                clipBehavior: Clip.antiAlias,
                                child: Column(children: [
                                  if (picks.isEmpty)
                                    const Padding(
                                        padding: EdgeInsets.all(20),
                                        child: Text('当前账户暂无可交易品种')),
                                  for (final r in picks)
                                    Builder(
                                        key: ValueKey(r['symbol']),
                                        builder: (_) {
                                          final symbol = '${r['symbol']}';
                                          final label = {
                                                'XAUUSD': '黄金',
                                                'EURUSD': '欧元 / 美元',
                                                'UKOIL': '布伦特原油',
                                                'USOIL': '美原油',
                                                'BTC': '比特币'
                                              }[symbol] ??
                                              symbol;
                                          final q = quote(r);
                                          final change = _change(r);
                                          final color =
                                              change == null || change == 0
                                                  ? muted
                                                  : change > 0
                                                      ? upColor
                                                      : downColor;
                                          return InkWell(
                                              onTap: () => open(r),
                                              child: Padding(
                                                  padding: const EdgeInsets
                                                      .symmetric(
                                                      horizontal: 13,
                                                      vertical: 12),
                                                  child: Row(children: [
                                                    CircleAvatar(
                                                        radius: 16,
                                                        backgroundColor:
                                                            symbol == 'XAUUSD'
                                                                ? const Color(
                                                                    0xffffedbf)
                                                                : AppTheme
                                                                    .canvas,
                                                        child: Icon(
                                                            symbol == 'XAUUSD'
                                                                ? Icons
                                                                    .layers_rounded
                                                                : symbol.contains(
                                                                        'OIL')
                                                                    ? Icons
                                                                        .water_drop
                                                                    : Icons
                                                                        .currency_exchange,
                                                            color: symbol ==
                                                                    'XAUUSD'
                                                                ? const Color(
                                                                    0xffc68818)
                                                                : AppTheme.blue,
                                                            size: 19)),
                                                    const SizedBox(width: 10),
                                                    Expanded(
                                                        child: Column(
                                                            crossAxisAlignment:
                                                                CrossAxisAlignment
                                                                    .start,
                                                            children: [
                                                          Text(label,
                                                              style: const TextStyle(
                                                                  fontWeight:
                                                                      FontWeight
                                                                          .w600),
                                                              maxLines: 1,
                                                              overflow:
                                                                  TextOverflow
                                                                      .ellipsis),
                                                          Text(symbol,
                                                              style:
                                                                  const TextStyle(
                                                                      color:
                                                                          muted,
                                                                      fontSize:
                                                                          11))
                                                        ])),
                                                    _Trend(
                                                        api: api,
                                                        symbol: symbol,
                                                        color: color),
                                                    SizedBox(
                                                        width: 88,
                                                        child: Column(
                                                            crossAxisAlignment:
                                                                CrossAxisAlignment
                                                                    .end,
                                                            children: [
                                                              Text(
                                                                  change == null
                                                                      ? '—'
                                                                      : '${change > 0 ? '+' : ''}${change.toStringAsFixed(2)}%',
                                                                  style: AppTheme
                                                                      .figures
                                                                      .copyWith(
                                                                          color:
                                                                              color)),
                                                              FittedBox(
                                                                  child: Text(
                                                                      q?.live ==
                                                                              true
                                                                          ? q!.bid.toStringAsFixed(digitsOf(
                                                                              r))
                                                                          : '—',
                                                                      style: const TextStyle(
                                                                          fontSize:
                                                                              13)))
                                                            ]))
                                                  ])));
                                        })
                                ])),
                            const TabBar(
                                isScrollable: true,
                                tabAlignment: TabAlignment.start,
                                labelPadding:
                                    EdgeInsets.symmetric(horizontal: 14),
                                labelStyle: TextStyle(
                                    fontSize: 16, fontWeight: FontWeight.bold),
                                tabs: [
                                  Tab(text: '策略'),
                                  Tab(text: '新闻'),
                                  Tab(text: '日历')
                                ])
                          ])))
                ],
            body: TabBarView(children: [
              Strategies(insights: insights, instruments: rows, open: open),
              NewsTab(repository: insights),
              CalendarTab(repository: insights)
            ])));
  }
}

class _Trend extends StatefulWidget {
  const _Trend({required this.symbol, required this.api, required this.color});
  final String symbol;
  final VtsApiClient api;
  final Color color;
  @override
  State<_Trend> createState() => _TrendState();
}

class _TrendState extends State<_Trend> {
  late final history = _load();
  Future<List<double>> _load() async {
    final data = await ChartHistory(widget.api, widget.symbol).load({
      'klineTime': DateTime.now().millisecondsSinceEpoch,
      'klineType': '5min',
      'first': true
    });
    final sorted = <int, double>{};
    for (final row in (data['bars'] as List).whereType<String>()) {
      final fields = row.split(',');
      if (fields.length != 6) continue;
      final time = int.tryParse(fields.first);
      final price = double.tryParse(fields[4]);
      if (time != null && price != null && price.isFinite) sorted[time] = price;
    }
    final keys = sorted.keys.toList()..sort();
    return keys.reversed
        .take(48)
        .toList()
        .reversed
        .map((k) => sorted[k]!)
        .toList();
  }

  @override
  Widget build(BuildContext context) => SizedBox(
      width: 64,
      height: 28,
      child: FutureBuilder<List<double>>(
          future: history,
          builder: (_, s) => s.hasData && s.data!.length > 1
              ? CustomPaint(painter: _Line(s.data!, widget.color))
              : const SizedBox.shrink()));
}

class _Line extends CustomPainter {
  _Line(this.points, this.color);
  final List<double> points;
  final Color color;
  @override
  void paint(Canvas canvas, Size size) {
    final low = points.reduce(math.min), high = points.reduce(math.max);
    final path = Path();
    for (final (i, p) in points.indexed) {
      final x = i * size.width / (points.length - 1),
          y = high == low
              ? size.height / 2
              : (high - p) * size.height / (high - low);
      if (i == 0) {
        path.moveTo(x, y);
      } else {
        path.lineTo(x, y);
      }
    }
    canvas.drawPath(
        path,
        Paint()
          ..color = color
          ..style = PaintingStyle.stroke
          ..strokeWidth = 1.35
          ..isAntiAlias = true);
  }

  @override
  bool shouldRepaint(_Line old) => old.points != points || old.color != color;
}
