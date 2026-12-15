import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class NotificationsPage extends StatefulWidget {
  const NotificationsPage({required this.api, super.key});

  final VtsApiClient api;

  @override
  State<NotificationsPage> createState() => _NotificationsPageState();
}

class _NotificationsPageState extends State<NotificationsPage> {
  late Future<List<Map<String, dynamic>>> _future = _load();

  Future<List<Map<String, dynamic>>> _load() async {
    final data = await widget.api.getJson('/api/blade-message/message/list',
        query: {'current': 1, 'size': 50});
    final rows = data['records'] ?? data['value'];
    return rows is List
        ? rows
            .whereType<Map>()
            .map((row) => Map<String, dynamic>.from(row))
            .toList()
        : const [];
  }

  Future<void> _detail(
      BuildContext context, Map<dynamic, dynamic> message) async {
    final id = message['id'];
    if (id == null) return;
    final detail = await widget.api
        .getJson('/api/blade-message/message/detail', query: {'id': id});
    if (!context.mounted) return;
    await showDialog<void>(
        context: context,
        builder: (_) => AlertDialog(
                title: Text('${detail['title'] ?? message['title'] ?? '通知'}'),
                content: SingleChildScrollView(
                    child: Text(
                        '${detail['content'] ?? message['content'] ?? ''}')),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(context),
                      child: const Text('关闭'))
                ]));
  }

  Future<void> _readAll() async {
    await widget.api.postJson('/api/blade-message/message/readAll', {});
    if (mounted) setState(() => _future = _load());
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('通知消息'), actions: [
          IconButton(onPressed: _readAll, icon: const Icon(Icons.done_all))
        ]),
        body: FutureBuilder<List<Map<String, dynamic>>>(
          future: _future,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return Center(child: Text('加载失败：${snapshot.error}'));
            }
            final messages = snapshot.data ?? const [];
            if (messages.isEmpty) return const Center(child: Text('暂无通知'));
            return ListView(
                padding: const EdgeInsets.all(16),
                children: messages
                    .map((message) => Card(
                        child: ListTile(
                            title: Text('${message['title'] ?? '通知'}'),
                            subtitle: Text(
                                '${message['content'] ?? ''}\n${message['createTime'] ?? ''}'),
                            onTap: () => _detail(context, message))))
                    .toList());
          },
        ),
      );
}
