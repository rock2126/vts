import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class AccountOperationsPage extends StatefulWidget {
  const AccountOperationsPage(
      {required this.api, required this.accountId, super.key});

  final VtsApiClient api;
  final String accountId;

  @override
  State<AccountOperationsPage> createState() => _AccountOperationsPageState();
}

class _AccountOperationsPageState extends State<AccountOperationsPage> {
  final _amount = TextEditingController();
  var _mode = 'deposit';
  var _busy = false;
  String? _message;

  @override
  void dispose() {
    _amount.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    final amount = double.tryParse(_amount.text);
    if (amount == null || amount <= 0) {
      setState(() => _message = '请输入有效金额');
      return;
    }
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(_mode == 'deposit' ? '确认入金' : '确认出金'),
        content: Text('金额 ${_amount.text}，提交后请通过记录确认最终状态。'),
        actions: [
          TextButton(
              onPressed: () => Navigator.pop(context, false),
              child: const Text('取消')),
          FilledButton(
              onPressed: () => Navigator.pop(context, true),
              child: const Text('确认')),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      final path = _mode == 'deposit'
          ? '/api/trade-payment/paymentClient/deposit/create'
          : '/api/trade-payment/paymentClient/withdrawl/create';
      await widget.api.postJson(path, {
        'tradeAccountId': widget.accountId,
        'baseOrderAmount': _amount.text
      });
      if (mounted) setState(() => _message = '申请已提交，请在记录中确认状态');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) =>
      ListView(padding: const EdgeInsets.all(16), children: [
        SegmentedButton<String>(
            segments: const [
              ButtonSegment(value: 'deposit', label: Text('入金')),
              ButtonSegment(value: 'withdraw', label: Text('出金'))
            ],
            selected: {
              _mode
            },
            onSelectionChanged: (value) => setState(() {
                  _mode = value.first;
                  _message = null;
                })),
        const SizedBox(height: 16),
        TextField(
            controller: _amount,
            decoration: const InputDecoration(labelText: '金额'),
            keyboardType: const TextInputType.numberWithOptions(decimal: true)),
        if (_message != null)
          Padding(
              padding: const EdgeInsets.only(top: 12), child: Text(_message!)),
        const SizedBox(height: 16),
        FilledButton(
            onPressed: _busy ? null : _submit,
            child: _busy
                ? const CircularProgressIndicator()
                : Text(_mode == 'deposit' ? '提交入金申请' : '提交出金申请')),
      ]);
}
