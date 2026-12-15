import 'package:flutter/material.dart';

import 'social_repository.dart';

class SocialPage extends StatefulWidget {
  const SocialPage(
      {required this.repository, required this.accountId, super.key});

  final SocialRepository repository;
  final String accountId;

  @override
  State<SocialPage> createState() => _SocialPageState();
}

class _SocialPageState extends State<SocialPage> {
  var _mode = '发现';
  late Future<List<Map<String, dynamic>>> _future = _load();

  Future<List<Map<String, dynamic>>> _load() => _mode == '发现'
      ? widget.repository.discovery()
      : _mode == '管理'
          ? widget.repository.management()
          : widget.repository.history();

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('跟单交易')),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: '发现', label: Text('发现带单人')),
                ButtonSegment(value: '管理', label: Text('进行中')),
                ButtonSegment(value: '历史', label: Text('历史'))
              ],
              selected: {
                _mode
              },
              onSelectionChanged: (value) => setState(() {
                    _mode = value.first;
                    _future = _load();
                  })),
          const SizedBox(height: 16),
          FutureBuilder<List<Map<String, dynamic>>>(
            future: _future,
            builder: (context, snapshot) {
              if (snapshot.connectionState == ConnectionState.waiting) {
                return const Center(child: CircularProgressIndicator());
              }
              if (snapshot.hasError) return Text('加载失败：${snapshot.error}');
              final rows = snapshot.data ?? const [];
              if (rows.isEmpty) {
                return const Card(
                    child: Padding(
                        padding: EdgeInsets.all(24), child: Text('暂无跟单数据')));
              }
              return Column(
                  children: rows
                      .map((row) => Card(
                          child: ListTile(
                              title: Text(
                                  '${row['name'] ?? row['leadName'] ?? row['nickname'] ?? '带单人'}'),
                              subtitle: Text(
                                  '收益 ${row['profit'] ?? row['profitRate'] ?? '—'} · 回撤 ${row['maxDrawdown'] ?? '—'}'),
                              trailing: _mode == '发现'
                                  ? FilledButton(
                                      onPressed: () =>
                                          _showFollow(context, row),
                                      child: const Text('跟单'))
                                  : const Icon(Icons.chevron_right),
                              onTap: () => _detail(context, row))))
                      .toList());
            },
          ),
        ]),
      );

  Future<void> _detail(BuildContext context, Map<String, dynamic> row) async {
    final id = '${row['id'] ?? row['leadId'] ?? ''}';
    if (id.isEmpty) return;
    final detail = await widget.repository.detail(id);
    if (!context.mounted) return;
    await showModalBottomSheet<void>(
        context: context,
        isScrollControlled: true,
        builder: (_) => Padding(
            padding: const EdgeInsets.all(24),
            child: ListView(shrinkWrap: true, children: [
              Text('${detail['name'] ?? detail['leadName'] ?? '带单人'}',
                  style: Theme.of(context).textTheme.titleLarge),
              const SizedBox(height: 12),
              Text('收益：${detail['profit'] ?? detail['profitRate'] ?? '—'}'),
              Text('最大回撤：${detail['maxDrawdown'] ?? '—'}'),
              Text('说明：${detail['description'] ?? detail['remark'] ?? '暂无'}'),
              if (_mode == '管理' && (row['id'] ?? row['followerId']) != null)
                FilledButton(
                    onPressed: () async {
                      await widget.repository
                          .closeFollow('${row['id'] ?? row['followerId']}');
                      if (context.mounted) {
                        Navigator.pop(context);
                        setState(() => _future = _load());
                      }
                    },
                    child: const Text('结束跟单'))
            ])));
  }

  Future<void> _showFollow(
      BuildContext context, Map<String, dynamic> row) async {
    final leadId = '${row['id'] ?? row['leadId'] ?? ''}';
    if (leadId.isEmpty) return;
    final confirmed = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
                title: const Text('确认跟单'),
                content: const Text('跟单包含市场风险，请确认账户、跟单比例和风险承受能力。'),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(context, false),
                      child: const Text('取消')),
                  FilledButton(
                      onPressed: () => Navigator.pop(context, true),
                      child: const Text('确认'))
                ]));
    if (confirmed == true) {
      await widget.repository
          .follow({'leadId': leadId, 'tradeAccountId': widget.accountId});
      if (mounted) setState(() => _message(context, '跟单申请已提交'));
    }
  }

  void _message(BuildContext context, String text) =>
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(text)));
}
