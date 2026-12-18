import 'package:flutter/material.dart';
import '../../core/models/insight_models.dart';
import '../../core/theme/app_theme.dart';
import '../insights/insights_repository.dart';

String? signalInterval(String raw) =>
    switch (raw.toUpperCase().replaceAll(' ', '')) {
      '1MIN' || '1M' => '1',
      '5MIN' || '5M' => '5',
      '15MIN' || '15M' => '15',
      '30MIN' || '30M' => '30',
      '1H' || '1HOUR' || '60MIN' => '60',
      '4H' || '4HOUR' || '240MIN' => '240',
      '1D' || '1DAY' || 'DAILY' => '1D',
      '1W' || '1WEEK' || 'WEEKLY' => '1W',
      '1MONTH' || 'MONTHLY' => '1M',
      _ => null
    };

class Strategies extends StatefulWidget {
  const Strategies(
      {required this.insights,
      required this.instruments,
      required this.open,
      super.key});
  final InsightsRepository insights;
  final List<Map<String, dynamic>> instruments;
  final void Function(Map<String, dynamic>, {String? interval}) open;
  @override
  State<Strategies> createState() => _StrategiesState();
}

class _StrategiesState extends State<Strategies> {
  static const categories = {
    'forex': '外汇',
    'stocks': '股票',
    'commodities': '商品',
    'indices': '指数',
    'crypto': '加密'
  };
  String category = 'forex';
  late Future<List<Signal>> future =
      widget.insights.signals(category: category);
  Future<void> _refresh() async {
    setState(() => future = widget.insights.signals(category: category));
    try {
      await future;
    } catch (_) {}
  }

  String _direction(Signal s) => switch (s.direction.toLowerCase()) {
        'bullish' => '看涨',
        'bearish' => '看跌',
        _ => '中性'
      };
  Future<void> _detail(Signal s) async {
    String normalize(String key) =>
        key.replaceAll('/', '').trim().toUpperCase();
    final symbol = normalize(
        s.tradeSymbol?.isNotEmpty == true ? s.tradeSymbol! : s.symbol);
    final candidates = widget.instruments.where(
        (r) => symbol.isNotEmpty && normalize('${r['symbol']}') == symbol);
    final target = candidates.length == 1 ? candidates.single : null;
    final go = await showModalBottomSheet<bool>(
        context: context,
        isScrollControlled: true,
        useSafeArea: true,
        showDragHandle: true,
        builder: (ctx) => SafeArea(
            child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(20, 0, 20, 22),
                child: Column(
                    crossAxisAlignment: CrossAxisAlignment.stretch,
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text('${s.symbol}   ${_direction(s)}',
                          style: Theme.of(ctx).textTheme.titleLarge),
                      const SizedBox(height: 16),
                      for (final e in {
                        '周期': s.timeframe,
                        '预期波动': s.expectedMove,
                        '目标价': s.targetPrice,
                        '枢轴价': s.pivotPrice
                      }.entries)
                        Padding(
                            padding: const EdgeInsets.symmetric(vertical: 7),
                            child: Row(children: [
                              Text(e.key,
                                  style: TextStyle(color: context.muted)),
                              const SizedBox(width: 10),
                              Expanded(
                                  child: Text(e.value.isEmpty ? '—' : e.value,
                                      textAlign: TextAlign.right,
                                      style: AppTheme.figures))
                            ])),
                      if (s.preferredScenario?.trim().isNotEmpty == true)
                        Padding(
                            padding: const EdgeInsets.symmetric(vertical: 16),
                            child: Text(s.preferredScenario!)),
                      const SizedBox(height: 12),
                      if (target != null)
                        FilledButton(
                            onPressed: () => Navigator.pop(ctx, true),
                            child: Text('查看 ${target['symbol']} 图表'))
                      else
                        Text('当前账户未匹配到该品种',
                            style: TextStyle(color: context.muted))
                    ]))));
    if (mounted && go == true && target != null) {
      widget.open(target, interval: signalInterval(s.timeframe));
    }
  }

  @override
  Widget build(BuildContext context) => RefreshIndicator(
      onRefresh: _refresh,
      child: ListView(
          physics: const AlwaysScrollableScrollPhysics(),
          padding: const EdgeInsets.fromLTRB(14, 8, 14, 20),
          children: [
            SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                child: Row(children: [
                  for (final e in categories.entries)
                    Padding(
                        padding: const EdgeInsets.only(right: 6),
                        child: ChoiceChip(
                            label: Text(e.value),
                            selected: category == e.key,
                            showCheckmark: false,
                            labelStyle: TextStyle(
                                fontSize: 13,
                                color: category == e.key
                                    ? context.gain
                                    : context.muted),
                            side: BorderSide.none,
                            onSelected: (v) {
                              if (v) {
                                category = e.key;
                                _refresh();
                              }
                            }))
                ])),
            const SizedBox(height: 10),
            FutureBuilder<List<Signal>>(
                future: future,
                builder: (context, snapshot) {
                  if (snapshot.connectionState == ConnectionState.waiting) {
                    return const Center(child: CircularProgressIndicator());
                  }
                  if (snapshot.hasError) {
                    return TextButton(
                        onPressed: _refresh,
                        child: const Text('策略暂时无法加载，点击重试'));
                  }
                  final items = snapshot.data ?? [];
                  if (items.isEmpty) {
                    return const Center(
                        child: Padding(
                            padding: EdgeInsets.all(24),
                            child: Text('暂无该分类的交易策略')));
                  }
                  return Column(children: [
                    for (final s in items)
                      Card(
                          margin: const EdgeInsets.only(bottom: 10),
                          child: ListTile(
                              onTap: () => _detail(s),
                              title: Text(s.symbol,
                                  style: const TextStyle(
                                      fontWeight: FontWeight.w700)),
                              subtitle: Text([s.timeframe, s.expectedMove]
                                  .where((v) => v.isNotEmpty)
                                  .join(' · ')),
                              trailing: Text(_direction(s),
                                  style: TextStyle(
                                      fontWeight: FontWeight.w600,
                                      color: switch (_direction(s)) {
                                        '看涨' => context.gain,
                                        '看跌' => context.loss,
                                        _ => context.muted
                                      }))))
                  ]);
                })
          ]));
}
