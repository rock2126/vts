import 'package:flutter/material.dart';

import '../markets/market_repository.dart';
import '../markets/markets_page.dart';

class TradeHomePage extends StatefulWidget {
  const TradeHomePage(
      {required this.repository, required this.accountId, super.key});

  final MarketRepository repository;
  final String accountId;

  @override
  State<TradeHomePage> createState() => _TradeHomePageState();
}

class _TradeHomePageState extends State<TradeHomePage> {
  late Future<List<Map<String, dynamic>>> _future =
      widget.repository.symbols(widget.accountId);

  @override
  Widget build(BuildContext context) => RefreshIndicator(
        onRefresh: () async => setState(
            () => _future = widget.repository.symbols(widget.accountId)),
        child: ListView(padding: const EdgeInsets.all(16), children: [
          Text('交易', style: Theme.of(context).textTheme.headlineSmall),
          const SizedBox(height: 8),
          const Card(
              child: Padding(
                  padding: EdgeInsets.all(16),
                  child: Text('选择品种后填写手数、方向和保护条件。提交前请核对保证金、杠杆、止盈止损和风险提示。'))),
          const SizedBox(height: 16),
          FutureBuilder<List<Map<String, dynamic>>>(
            future: _future,
            builder: (context, snapshot) {
              if (snapshot.connectionState == ConnectionState.waiting) {
                return const Center(child: CircularProgressIndicator());
              }
              if (snapshot.hasError) return Text('加载品种失败：${snapshot.error}');
              final symbols = snapshot.data ?? const [];
              if (symbols.isEmpty) {
                return const Card(
                    child: Padding(
                        padding: EdgeInsets.all(24), child: Text('暂无可交易品种')));
              }
              return Column(
                children: symbols
                    .take(20)
                    .map((symbol) => Card(
                          child: ListTile(
                            title: Text('${symbol['symbol'] ?? '—'}'),
                            subtitle: const Text('市价单 · 点击进入订单确认'),
                            trailing: const Icon(Icons.chevron_right),
                            onTap: () =>
                                Navigator.of(context).push(MaterialPageRoute(
                              builder: (_) => TradePage(
                                  repository: widget.repository,
                                  symbol: symbol,
                                  accountId: widget.accountId),
                            )),
                          ),
                        ))
                    .toList(),
              );
            },
          ),
        ]),
      );
}
