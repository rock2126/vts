import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class TransferPage extends StatefulWidget {
  const TransferPage({required this.api, required this.userId, super.key});

  final VtsApiClient api;
  final String userId;

  @override
  State<TransferPage> createState() => _TransferPageState();
}

class _TransferPageState extends State<TransferPage> {
  late final Future<List<Map<String, dynamic>>> _future = _load();
  String? _from;
  String? _to;
  final _amount = TextEditingController();
  String? _message;
  var _busy = false;

  Future<List<Map<String, dynamic>>> _load() async {
    final data = await widget.api.getJson('/api/trade-crm/crmApi/client/detail',
        query: {'id': widget.userId});
    final list = data['accountList'];
    return list is List
        ? list
            .whereType<Map>()
            .map((row) => Map<String, dynamic>.from(row))
            .where((row) => row['isSimulate'] != true)
            .toList()
        : const [];
  }

  Future<void> _submit() async {
    final amount = double.tryParse(_amount.text);
    if (_from == null ||
        _to == null ||
        _from == _to ||
        amount == null ||
        amount <= 0) {
      setState(() => _message = '请选择不同账户并填写有效金额');
      return;
    }
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      await widget.api.postJson('/api/trade-core/coreApi/account/transfer',
          {'fromAccountId': _from, 'toAccountId': _to, 'money': _amount.text});
      if (mounted) setState(() => _message = '划转申请已提交');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _amount.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('账户划转')),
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
            return ListView(padding: const EdgeInsets.all(16), children: [
              DropdownButtonFormField<String>(
                  // Flutter 3.24 CI predates the initialValue parameter.
                  // ignore: deprecated_member_use
                  value: _from,
                  decoration: const InputDecoration(labelText: '转出账户'),
                  items: accounts
                      .map((account) => DropdownMenuItem(
                          value: '${account['id']}',
                          child: Text('${account['name'] ?? account['id']}')))
                      .toList(),
                  onChanged: (value) => setState(() => _from = value)),
              const SizedBox(height: 12),
              DropdownButtonFormField<String>(
                  // Flutter 3.24 CI predates the initialValue parameter.
                  // ignore: deprecated_member_use
                  value: _to,
                  decoration: const InputDecoration(labelText: '转入账户'),
                  items: accounts
                      .map((account) => DropdownMenuItem(
                          value: '${account['id']}',
                          child: Text('${account['name'] ?? account['id']}')))
                      .toList(),
                  onChanged: (value) => setState(() => _to = value)),
              const SizedBox(height: 12),
              TextField(
                  controller: _amount,
                  decoration: const InputDecoration(labelText: '金额'),
                  keyboardType:
                      const TextInputType.numberWithOptions(decimal: true)),
              if (_message != null)
                Padding(
                    padding: const EdgeInsets.only(top: 12),
                    child: Text(_message!)),
              const SizedBox(height: 16),
              FilledButton(
                  onPressed: _busy ? null : _submit,
                  child: _busy
                      ? const CircularProgressIndicator()
                      : const Text('确认划转')),
            ]);
          },
        ),
      );
}
