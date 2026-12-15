import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class SecurityPage extends StatefulWidget {
  const SecurityPage({required this.api, super.key});

  final VtsApiClient api;

  @override
  State<SecurityPage> createState() => _SecurityPageState();
}

class _SecurityPageState extends State<SecurityPage> {
  final _contact = TextEditingController();
  final _code = TextEditingController();
  final _password = TextEditingController();
  var _phone = false;
  var _busy = false;
  String? _message;

  Future<void> _bindContact() async {
    if (_contact.text.trim().isEmpty || _code.text.trim().isEmpty) {
      setState(() => _message = '请填写联系方式和验证码');
      return;
    }
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      await widget.api.postJson(
          '/api/trade-crm/crmClient/user/bind${_phone ? 'Phone' : 'Email'}', {
        (_phone ? 'phone' : 'email'): _contact.text.trim(),
        'validateCode': int.tryParse(_code.text)
      });
      if (mounted) setState(() => _message = '联系方式绑定成功');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Future<void> _changePassword() async {
    if (_password.text.length < 6 || _code.text.trim().isEmpty) {
      setState(() => _message = '请输入新密码和验证码');
      return;
    }
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      await widget.api.postJson(
          '/api/trade-crm/crmClient/user/editPassword${_phone ? 'Phone' : 'Email'}',
          {
            'newPassword': _password.text,
            'validateCode': int.tryParse(_code.text)
          });
      if (mounted) setState(() => _message = '密码修改成功');
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _contact.dispose();
    _code.dispose();
    _password.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: const Text('账户安全')),
        body: ListView(padding: const EdgeInsets.all(24), children: [
          SegmentedButton<bool>(
              segments: const [
                ButtonSegment(value: false, label: Text('邮箱')),
                ButtonSegment(value: true, label: Text('手机号'))
              ],
              selected: {
                _phone
              },
              onSelectionChanged: (value) =>
                  setState(() => _phone = value.first)),
          const SizedBox(height: 12),
          TextField(
              controller: _contact,
              decoration: InputDecoration(labelText: _phone ? '手机号' : '邮箱')),
          const SizedBox(height: 12),
          TextField(
              controller: _code,
              decoration: const InputDecoration(labelText: '验证码'),
              keyboardType: TextInputType.number),
          FilledButton(
              onPressed: _busy ? null : _bindContact,
              child: const Text('绑定联系方式')),
          const Divider(height: 32),
          TextField(
              controller: _password,
              decoration: const InputDecoration(labelText: '新密码'),
              obscureText: true),
          FilledButton(
              onPressed: _busy ? null : _changePassword,
              child: const Text('修改密码')),
          if (_message != null)
            Padding(
                padding: const EdgeInsets.only(top: 12),
                child: Text(_message!)),
        ]),
      );
}
