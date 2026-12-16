import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import 'funding_repository.dart';

class FundingPage extends StatefulWidget {
  const FundingPage(
      {required this.api,
      required this.accountId,
      this.withdraw = false,
      this.initialPane = "渠道",
      super.key});

  final VtsApiClient api;
  final bool withdraw;
  final String initialPane;
  final String accountId;

  @override
  State<FundingPage> createState() => _FundingPageState();
}

class _FundingPageState extends State<FundingPage> {
  late final _repository = FundingRepository(widget.api);
  late String _mode = widget.withdraw ? '出金' : '入金';
  late String _pane = widget.initialPane;
  late Future<List<Map<String, dynamic>>> _future = _load();

  Future<List<Map<String, dynamic>>> _load() {
    if (_pane == '渠道') {
      return _repository.methods(
          fundsType: _mode == '入金' ? 1 : 2, accountId: widget.accountId);
    }
    if (_pane == '记录') {
      return _repository.orders(
          deposit: _mode == '入金', accountId: widget.accountId);
    }
    return _repository.addresses(bank: _mode == '出金');
  }

  void _reload() => setState(() => _future = _load());

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: Text(_mode)),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: '入金', label: Text('入金')),
                ButtonSegment(value: '出金', label: Text('出金'))
              ],
              selected: {
                _mode
              },
              onSelectionChanged: (value) {
                _mode = value.first;
                _reload();
              }),
          const SizedBox(height: 12),
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: '渠道', label: Text('支付渠道')),
                ButtonSegment(value: '记录', label: Text('订单记录')),
                ButtonSegment(value: '地址', label: Text('收款地址'))
              ],
              selected: {
                _pane
              },
              onSelectionChanged: (value) {
                _pane = value.first;
                _reload();
              }),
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
                return const Card(
                    child: Padding(
                        padding: EdgeInsets.all(24), child: Text('暂无数据')));
              }
              return Column(
                  children: rows
                      .map((row) => _FundingRow(
                          row: row,
                          mode: _mode,
                          pane: _pane,
                          accountId: widget.accountId,
                          repository: _repository,
                          onChanged: _reload))
                      .toList());
            },
          ),
        ]),
      );
}

class _FundingRow extends StatelessWidget {
  const _FundingRow(
      {required this.row,
      required this.mode,
      required this.pane,
      required this.accountId,
      required this.repository,
      required this.onChanged});

  final Map<String, dynamic> row;
  final String mode;
  final String accountId;
  final String pane;
  final FundingRepository repository;
  final VoidCallback onChanged;

  @override
  Widget build(BuildContext context) {
    final id = '${row['id'] ?? ''}';
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        title: Text(
            '${row['name'] ?? row['channelName'] ?? row['paymentType'] ?? mode}'),
        subtitle: Text(
            '${row['status'] ?? row['remark'] ?? row['address'] ?? ''}\n${row['createTime'] ?? row['updatedAt'] ?? ''}'),
        trailing: Text(
            '${row['money'] ?? row['amount'] ?? row['baseOrderAmount'] ?? ''}'),
        onTap: pane == '记录' && id.isNotEmpty
            ? () => _showActions(context, id)
            : pane == '渠道'
                ? () => _createOrder(context)
                : null,
      ),
    );
  }

  Future<void> _createOrder(BuildContext context) async {
    final amount = TextEditingController();
    final value = await showDialog<String>(
        context: context,
        builder: (context) => AlertDialog(
                title: Text('创建$mode订单'),
                content: TextField(
                    controller: amount,
                    decoration: const InputDecoration(labelText: '金额'),
                    keyboardType:
                        const TextInputType.numberWithOptions(decimal: true)),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(context),
                      child: const Text('取消')),
                  FilledButton(
                      onPressed: () => Navigator.pop(context, amount.text),
                      child: const Text('继续'))
                ]));
    if (value == null ||
        double.tryParse(value) == null ||
        double.parse(value) <= 0) {
      amount.dispose();
      return;
    }
    try {
      if (mode == '入金') {
        await repository.createDeposit({
          'channelId': row['id'],
          'tradeAccountId': accountId,
          'baseOrderAmount': value
        });
      } else {
        await repository.createWithdrawal({
          'channelId': row['id'],
          'tradeAccountId': accountId,
          'baseOrderAmount': value
        });
      }
      onChanged();
    } finally {
      amount.dispose();
    }
  }

  Future<void> _showActions(BuildContext context, String id) async {
    if (mode == '入金') {
      final cancel = await showDialog<bool>(
          context: context,
          builder: (context) => AlertDialog(
                  title: const Text('入金订单'),
                  content: Text('订单 $id'),
                  actions: [
                    TextButton(
                        onPressed: () => Navigator.pop(context, false),
                        child: const Text('关闭')),
                    FilledButton(
                        onPressed: () => Navigator.pop(context, true),
                        child: const Text('取消订单'))
                  ]));
      if (cancel == true) {
        await repository.cancelDeposit(id);
        onChanged();
      }
    }
  }
}
