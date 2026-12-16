import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import 'chart_page.dart';
import 'quote_stream.dart';
import 'market_repository.dart';
import 'trade_page.dart';

class InstrumentPage extends StatelessWidget {
  const InstrumentPage(
      {required this.api,
      required this.repository,
      required this.ticks,
      this.initialQuote,
      required this.symbol,
      required this.accountId,
      super.key});

  final VtsApiClient api;
  final QuoteTick? initialQuote;
  final Stream<QuoteTick> ticks;
  final MarketRepository repository;
  final Map<String, dynamic> symbol;
  final String accountId;

  @override
  Widget build(BuildContext context) {
    final name = '${symbol['symbol'] ?? '品种'}';
    return Scaffold(
      appBar: AppBar(title: Text(name)),
      body: ListView(padding: const EdgeInsets.all(16), children: [
        Card(
            child: ListTile(
                title:
                    Text(name, style: Theme.of(context).textTheme.titleLarge),
                subtitle: Text(
                    '合约大小 ${symbol['contractSize'] ?? symbol['symbolConf']?['contractSize'] ?? '—'}'))),
        const SizedBox(height: 12),
        FilledButton.icon(
            onPressed: () => Navigator.of(context).push(MaterialPageRoute(
                builder: (_) => ChartPage(
                    api: api,
                    symbol: symbol,
                    ticks: ticks,
                    initialQuote: initialQuote,
                    repository: repository,
                    accountId: accountId))),
            icon: const Icon(Icons.candlestick_chart),
            label: const Text('TradingView K 线')),
        OutlinedButton.icon(
            onPressed: () => Navigator.of(context).push(MaterialPageRoute(
                builder: (_) => TradePage(
                    ticks: ticks,
                    initialQuote: initialQuote,
                    repository: repository,
                    symbol: symbol,
                    accountId: accountId))),
            icon: const Icon(Icons.flash_on),
            label: const Text('进入交易')),
      ]),
    );
  }
}
