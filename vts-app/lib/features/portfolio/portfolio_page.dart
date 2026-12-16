import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import 'order_action_page.dart';

class PortfolioPage extends StatefulWidget {
  const PortfolioPage({required this.api, required this.accountId, super.key});

  final VtsApiClient api;
  final String accountId;

  @override
  State<PortfolioPage> createState() => _PortfolioPageState();
}

class _PortfolioPageState extends State<PortfolioPage> {
  var _kind = '持仓';
  late Future<List<Map<String, dynamic>>> _future = _load();

  Future<List<Map<String, dynamic>>> _load() async {
    if (widget.accountId.isEmpty) return [];
    final path = _kind == '资金流水'
        ? '/api/trade-core/coreApi/account/moneyRecords'
        : '/api/trade-core/coreApi/orders/${_kind == '持仓' ? 'bgaOrderPage' : 'orderPage'}';
    final status = _kind == '持仓'
        ? 'BAG'
        : _kind == '挂单'
            ? 'ENTRUST'
            : 'FINISH';
    final data = await widget.api.getJson(path, query: {
      'accountId': widget.accountId,
      'status': status,
      'current': 1,
      'size': 50
    });
    final rows = data['records'] ?? data['value'];
    return rows is List
        ? rows
            .whereType<Map>()
            .map((row) => Map<String, dynamic>.from(row))
            .toList()
        : const [];
  }

  @override
  void didUpdateWidget(PortfolioPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.accountId != oldWidget.accountId) _future = _load();
  }

  @override
  Widget build(BuildContext context) => RefreshIndicator(
        onRefresh: () async => setState(() => _future = _load()),
        child: ListView(padding: const EdgeInsets.all(16), children: [
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: '持仓', label: Text('持仓')),
                ButtonSegment(value: '挂单', label: Text('挂单')),
                ButtonSegment(value: '历史', label: Text('历史')),
                ButtonSegment(value: '资金流水', label: Text('资金'))
              ],
              selected: {
                _kind
              },
              onSelectionChanged: (value) => setState(() {
                    _kind = value.first;
                    _future = _load();
                  })),
          const SizedBox(height: 16),
          FutureBuilder<List<Map<String, dynamic>>>(
            future: _future,
            builder: (context, snapshot) {
              if (snapshot.connectionState == ConnectionState.waiting) {
                return const Center(child: CircularProgressIndicator());
              }
              if (snapshot.hasError) {
                return Card(
                    child: Padding(
                        padding: const EdgeInsets.all(16),
                        child: Text('加载失败：${snapshot.error}')));
              }
              final rows = snapshot.data ?? const [];
              if (rows.isEmpty) {
                return Card(
                    child: Padding(
                        padding: const EdgeInsets.all(24),
                        child: Center(child: Text('暂无$_kind记录'))));
              }
              return Column(
                  children: rows
                      .map((row) => Card(
                          margin: const EdgeInsets.only(bottom: 12),
                          child: ListTile(
                              title: Text('${row['symbol'] ?? '—'}'),
                              subtitle: Text(
                                  '方向 ${row['buySell'] ?? '—'} · 手数 ${row['orderVolume'] ?? '—'}'),
                              trailing: Text('${row['profit'] ?? '—'}'),
                              onTap: _kind == '持仓' || _kind == '挂单'
                                  ? () async {
                                      final changed = await Navigator.of(
                                              context)
                                          .push<bool>(MaterialPageRoute(
                                              builder: (_) => OrderActionPage(
                                                  api: widget.api,
                                                  accountId: widget.accountId,
                                                  order: row,
                                                  kind: _kind)));
                                      if (changed == true && mounted) {
                                        setState(() => _future = _load());
                                      }
                                    }
                                  : null)))
                      .toList());
            },
          ),
        ]),
      );
}
