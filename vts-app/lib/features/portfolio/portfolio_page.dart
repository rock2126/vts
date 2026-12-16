import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import 'order_action_page.dart';

class PortfolioPage extends StatefulWidget {
  const PortfolioPage(
      {required this.api,
      required this.accountId,
      required this.summary,
      required this.refresh,
      required this.onNew,
      super.key});

  final VtsApiClient api;
  final String accountId;
  final Widget summary;
  final Future<void> Function() refresh;
  final VoidCallback onNew;

  @override
  State<PortfolioPage> createState() => _PortfolioPageState();
}

class _PortfolioPageState extends State<PortfolioPage> {
  var _kind = '持仓';
  late Future<List<Map<String, dynamic>>> _future = _load();

  Future<List<Map<String, dynamic>>> _load() async {
    if (widget.accountId.isEmpty) return [];
    final path =
        '/api/trade-core/coreApi/orders/${_kind == '持仓' ? 'bgaOrderPage' : 'orderPage'}';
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
        onRefresh: () async {
          setState(() => _future = _load());
          try {
            await Future.wait([widget.refresh(), _future]);
          } catch (_) {}
        },
        child: ListView(
            physics: const AlwaysScrollableScrollPhysics(),
            padding: const EdgeInsets.all(14),
            children: [
              widget.summary,
              const SizedBox(height: 12),
              DefaultTabController(
                  length: 3,
                  initialIndex: ['持仓', '挂单', '已平仓'].indexOf(_kind),
                  child: TabBar(
                      isScrollable: true,
                      tabAlignment: TabAlignment.start,
                      onTap: (i) => setState(() {
                            _kind = ['持仓', '挂单', '已平仓'][i];
                            _future = _load();
                          }),
                      tabs: const [
                        Tab(text: '持仓'),
                        Tab(text: '挂单'),
                        Tab(text: '已平仓')
                      ])),
              const SizedBox(height: 12),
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
                            child: TextButton(
                                onPressed: () =>
                                    setState(() => _future = _load()),
                                child: Text('$_kind加载失败，点击重试'))));
                  }
                  final rows = snapshot.data ?? const [];
                  if (rows.isEmpty) {
                    return Card(
                        child: Padding(
                            padding: const EdgeInsets.all(24),
                            child: Column(children: [
                              const SizedBox(height: 24),
                              const Icon(Icons.bar_chart_rounded,
                                  size: 46, color: Color(0xffbac9dc)),
                              const SizedBox(height: 12),
                              Text('暂无$_kind记录'),
                              const SizedBox(height: 16),
                              FilledButton(
                                  onPressed: widget.onNew,
                                  child: const Text('前往交易')),
                              const SizedBox(height: 24)
                            ])));
                  }
                  return Column(
                      children: rows
                          .map((row) => Card(
                              margin: const EdgeInsets.only(bottom: 12),
                              child: ListTile(
                                  title: Text('${row['symbol'] ?? '—'}'),
                                  subtitle: Text(
                                      '${row['buySell'] == 'BUY' ? '买入' : row['buySell'] == 'SELL' ? '卖出' : '—'} · ${row['orderVolume'] ?? '—'} 手'),
                                  trailing: Text(_kind == '挂单'
                                      ? '@ ${row['limitPrice'] ?? '—'}'
                                      : '${row['profit'] ?? '—'}'),
                                  onTap: _kind == '持仓' || _kind == '挂单'
                                      ? () async {
                                          final changed =
                                              await Navigator.of(context)
                                                  .push<bool>(MaterialPageRoute(
                                                      builder: (_) =>
                                                          OrderActionPage(
                                                              api: widget.api,
                                                              accountId: widget
                                                                  .accountId,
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
