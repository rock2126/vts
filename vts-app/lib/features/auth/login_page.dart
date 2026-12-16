import 'package:flutter/material.dart';

import '../../core/auth/session_store.dart';
import '../../core/theme/app_theme.dart';
import 'account_access_page.dart';
import 'auth_repository.dart';

class LoginPage extends StatefulWidget {
  const LoginPage(
      {required this.repository, required this.onAuthenticated, super.key});

  final AuthRepository repository;
  final void Function(VtsSession session) onAuthenticated;

  @override
  State<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final _username = TextEditingController();
  final _password = TextEditingController();
  bool _obscure = true;
  var _busy = false;
  String? _error;

  @override
  void dispose() {
    _username.dispose();
    _password.dispose();
    super.dispose();
  }

  Future<void> _openAccess(BuildContext context, AccessMode mode) async {
    final done = await Navigator.of(context).push<bool>(MaterialPageRoute(
        builder: (_) => AccountAccessPage(
            repository: widget.repository,
            mode: mode,
            onDone: () => Navigator.of(context).pop(true))));
    if (context.mounted && done == true) {
      _password.clear();
      setState(() => _error = null);
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(
          content: Text(
              mode == AccessMode.register ? '注册成功，请登录' : '密码已重置，请使用新密码登录')));
    }
  }

  Future<void> _submit() async {
    if (_busy) return;
    if (_username.text.trim().isEmpty || _password.text.isEmpty) {
      setState(() => _error = '请输入账号和密码');
      return;
    }
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      final session = await widget.repository
          .signIn(username: _username.text, password: _password.text);
      if (mounted) widget.onAuthenticated(session);
    } catch (error) {
      if (mounted) setState(() => _error = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
      backgroundColor: Colors.white,
      body: SafeArea(
          child: Center(
              child: SingleChildScrollView(
                  padding:
                      const EdgeInsets.symmetric(horizontal: 26, vertical: 30),
                  child: ConstrainedBox(
                      constraints: const BoxConstraints(maxWidth: 420),
                      child: AutofillGroup(
                          child: Column(
                              crossAxisAlignment: CrossAxisAlignment.stretch,
                              children: [
                            const Align(
                                alignment: Alignment.centerLeft,
                                child: Brand()),
                            const SizedBox(height: 52),
                            const Text('登录账户',
                                style: TextStyle(
                                    fontWeight: FontWeight.w700, fontSize: 28)),
                            const SizedBox(height: 24),
                            TextField(
                                controller: _username,
                                enabled: !_busy,
                                autofillHints: const [AutofillHints.username],
                                textInputAction: TextInputAction.next,
                                autocorrect: false,
                                decoration: const InputDecoration(
                                    labelText: '邮箱或手机号',
                                    prefixIcon: Icon(Icons.person_outline)),
                                keyboardType: TextInputType.emailAddress),
                            const SizedBox(height: 14),
                            TextField(
                                controller: _password,
                                enabled: !_busy,
                                autofillHints: const [AutofillHints.password],
                                obscureText: _obscure,
                                enableSuggestions: false,
                                autocorrect: false,
                                decoration: InputDecoration(
                                    labelText: '密码',
                                    prefixIcon: const Icon(Icons.lock_outline),
                                    suffixIcon: IconButton(
                                        tooltip: _obscure ? '显示密码' : '隐藏密码',
                                        onPressed: () => setState(
                                            () => _obscure = !_obscure),
                                        icon: Icon(_obscure
                                            ? Icons.visibility_off_outlined
                                            : Icons.visibility_outlined))),
                                onSubmitted: (_) => _submit()),
                            if (_error != null)
                              Padding(
                                  padding: const EdgeInsets.only(top: 10),
                                  child: Text(_error!,
                                      style: TextStyle(
                                          color: Theme.of(context)
                                              .colorScheme
                                              .error))),
                            Align(
                                alignment: Alignment.centerRight,
                                child: TextButton(
                                    onPressed: _busy
                                        ? null
                                        : () => _openAccess(
                                            context, AccessMode.reset),
                                    child: const Text('忘记密码？'))),
                            const SizedBox(height: 8),
                            FilledButton(
                                onPressed: _busy ? null : _submit,
                                style: FilledButton.styleFrom(
                                    minimumSize: const Size.fromHeight(52)),
                                child: _busy
                                    ? const SizedBox.square(
                                        dimension: 20,
                                        child: CircularProgressIndicator(
                                            strokeWidth: 2))
                                    : const Text('登录',
                                        style: TextStyle(
                                            fontSize: 16,
                                            fontWeight: FontWeight.w600))),
                            const SizedBox(height: 12),
                            Row(
                                mainAxisAlignment: MainAxisAlignment.center,
                                children: [
                                  const Text('还没有账户？',
                                      style: TextStyle(color: AppTheme.muted)),
                                  TextButton(
                                      onPressed: _busy
                                          ? null
                                          : () => _openAccess(
                                              context, AccessMode.register),
                                      child: const Text('立即注册'))
                                ]),
                            const SizedBox(height: 46),
                            const Text('杠杆交易涉及高风险，请在交易前了解相关风险。',
                                textAlign: TextAlign.center,
                                style: TextStyle(
                                    color: AppTheme.muted, fontSize: 12))
                          ])))))));
}
