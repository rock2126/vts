import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class WalletPage extends StatefulWidget {
  const WalletPage({required this.api, required this.accountId, super.key});

  final VtsApiClient api;
  final String accountId;

  @override
  State<WalletPage> createState() => _WalletPageState();
}

class _WalletPageState extends State<WalletPage> {
  late Future<Map<String, dynamic>> _future = _load();

  Future<Map<String, dynamic>> _load() =>
      widget.api.getJson('/api/trade-core/coreApi/account/detail',
          query: {'id': widget.accountId});

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('资产账户')),
        body: RefreshIndicator(
          onRefresh: () async => setState(() => _future = _load()),
          child: ListView(padding: const EdgeInsets.all(16), children: [
            FutureBuilder<Map<String, dynamic>>(
              future: _future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (snapshot.hasError) return Text('加载失败：${snapshot.error}');
                final data = snapshot.data ?? const <String, dynamic>{};
                return Card(
                    child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Column(
                            crossAxisAlignment: CrossAxisAlignment.start,
                            children: [
                              Text('${data['name'] ?? '交易账户'}',
                                  style:
                                      Theme.of(context).textTheme.titleLarge),
                              const SizedBox(height: 12),
                              _Metric(
                                  label: '余额',
                                  value:
                                      '${data['money'] ?? '—'} ${data['currency'] ?? ''}'),
                              _Metric(
                                  label: '保证金',
                                  value: '${data['margin'] ?? '—'}'),
                              _Metric(
                                  label: '盈亏',
                                  value: '${data['profit'] ?? '—'}'),
                            ])));
              },
            ),
            const SizedBox(height: 16),
            FilledButton.icon(
                onPressed: () {},
                icon: const Icon(Icons.add),
                label: const Text('入金')),
            OutlinedButton.icon(
                onPressed: () {},
                icon: const Icon(Icons.arrow_upward),
                label: const Text('出金')),
          ]),
        ),
      );
}

class _Metric extends StatelessWidget {
  const _Metric({required this.label, required this.value});

  final String label;
  final String value;

  @override
  Widget build(BuildContext context) => Padding(
      padding: const EdgeInsets.only(bottom: 8),
      child: Row(mainAxisAlignment: MainAxisAlignment.spaceBetween, children: [
        Text(label),
        Text(value, style: const TextStyle(fontWeight: FontWeight.w600))
      ]));
}
