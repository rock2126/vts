import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class SupportPage extends StatefulWidget {
  const SupportPage({required this.api, super.key});

  final VtsApiClient api;

  @override
  State<SupportPage> createState() => _SupportPageState();
}

class _SupportPageState extends State<SupportPage> {
  final _message = TextEditingController();
  late Future<Map<String, dynamic>> _future = _load();
  String? _error;
  var _sending = false;

  Future<Map<String, dynamic>> _load() =>
      widget.api.getJson('/api/im-manager/user/sessions',
          query: {'language': widget.api.locale});

  Future<void> _send() async {
    if (_message.text.trim().isEmpty) return;
    final text = _message.text.trim();
    setState(() {
      _sending = true;
      _error = null;
    });
    try {
      final session = (await _future)['active'];
      if (session is! Map || session['id'] == null) {
        throw const FormatException('客服会话不可用');
      }
      await widget.api.postJson(
          '/api/im-manager/user/sessions/${session['id']}/messages', {
        'body': text,
        'clientId': DateTime.now().microsecondsSinceEpoch.toString()
      });
      _message.clear();
      if (mounted) setState(() => _future = _load());
    } catch (error) {
      if (mounted) setState(() => _error = '$error');
    } finally {
      if (mounted) setState(() => _sending = false);
    }
  }

  @override
  void dispose() {
    _message.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('在线客服')),
        body: FutureBuilder<Map<String, dynamic>>(
          future: _future,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return Center(child: Text('加载失败：${snapshot.error}'));
            }
            final active = snapshot.data?['active'];
            final messages = active is Map && active['messages'] is List
                ? (active['messages'] as List).whereType<Map>().toList()
                : const [];
            return Column(children: [
              Expanded(
                  child: messages.isEmpty
                      ? const Center(child: Text('暂无消息'))
                      : ListView(
                          padding: const EdgeInsets.all(16),
                          children: messages
                              .map((message) => Card(
                                  child: ListTile(
                                      title: Text('${message['body'] ?? ''}'),
                                      subtitle: Text(
                                          '${message['createdAt'] ?? ''}'))))
                              .toList())),
              if (_error != null)
                Text(_error!,
                    style:
                        TextStyle(color: Theme.of(context).colorScheme.error)),
              Padding(
                  padding: const EdgeInsets.all(12),
                  child: Row(children: [
                    Expanded(
                        child: TextField(
                            controller: _message,
                            decoration:
                                const InputDecoration(labelText: '消息'))),
                    IconButton(
                        onPressed: _sending ? null : _send,
                        icon: const Icon(Icons.send))
                  ])),
            ]);
          },
        ),
      );
}
