import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class AccountSwitchPage extends StatefulWidget {
  const AccountSwitchPage(
      {required this.api,
      required this.userId,
      required this.onSelected,
      super.key});

  final VtsApiClient api;
  final String userId;
  final ValueChanged<String> onSelected;

  @override
  State<AccountSwitchPage> createState() => _AccountSwitchPageState();
}

class _AccountSwitchPageState extends State<AccountSwitchPage> {
  late final Future<List<Map<String, dynamic>>> _future = _load();

  Future<List<Map<String, dynamic>>> _load() async {
    final data = await widget.api.getJson('/api/trade-crm/crmApi/client/detail',
        query: {'id': widget.userId});
    final values = data['accountList'];
    return values is List
        ? values
            .whereType<Map>()
            .map((row) => Map<String, dynamic>.from(row))
            .toList()
        : const [];
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('选择交易账户')),
        body: FutureBuilder<List<Map<String, dynamic>>>(
          future: _future,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return Center(child: Text('加载失败：${snapshot.error}'));
            }
            final accounts = snapshot.data ?? const [];
            return ListView(
                padding: const EdgeInsets.all(16),
                children: accounts
                    .map((account) => Card(
                        child: ListTile(
                            title: Text('${account['name'] ?? '交易账户'}'),
                            subtitle: Text(
                                '${account['id'] ?? ''} · ${account['currency'] ?? ''}'),
                            trailing: Text('${account['money'] ?? '—'}'),
                            onTap: () {
                              widget.onSelected('${account['id'] ?? ''}');
                              Navigator.pop(context);
                            })))
                    .toList());
          },
        ),
      );
}
