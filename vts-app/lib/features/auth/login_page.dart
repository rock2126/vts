import 'package:flutter/material.dart';

import '../../core/auth/session_store.dart';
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
  var _busy = false;
  String? _error;

  @override
  void dispose() {
    _username.dispose();
    _password.dispose();
    super.dispose();
  }

  Future<void> _openAccess(BuildContext context, AccessMode mode) async {
    await Navigator.of(context).push(MaterialPageRoute(
        builder: (_) => AccountAccessPage(
            repository: widget.repository,
            mode: mode,
            onDone: () => Navigator.of(context).pop())));
  }

  Future<void> _submit() async {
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
        body: SafeArea(
          child: Center(
            child: SingleChildScrollView(
              padding: const EdgeInsets.all(24),
              child: ConstrainedBox(
                constraints: const BoxConstraints(maxWidth: 420),
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.stretch,
                  children: [
                    Icon(Icons.candlestick_chart,
                        size: 72, color: Theme.of(context).colorScheme.primary),
                    const SizedBox(height: 16),
                    Text('BayGold',
                        textAlign: TextAlign.center,
                        style: Theme.of(context).textTheme.displaySmall),
                    const SizedBox(height: 32),
                    TextField(
                        controller: _username,
                        decoration: const InputDecoration(labelText: '邮箱或手机号'),
                        keyboardType: TextInputType.emailAddress),
                    const SizedBox(height: 16),
                    TextField(
                        controller: _password,
                        decoration: const InputDecoration(labelText: '密码'),
                        obscureText: true,
                        onSubmitted: (_) => _submit()),
                    if (_error != null) ...[
                      const SizedBox(height: 12),
                      Text(_error!,
                          style: TextStyle(
                              color: Theme.of(context).colorScheme.error)),
                    ],
                    const SizedBox(height: 24),
                    FilledButton(
                        onPressed: _busy ? null : _submit,
                        child: _busy
                            ? const SizedBox.square(
                                dimension: 20,
                                child:
                                    CircularProgressIndicator(strokeWidth: 2))
                            : const Text('登录')),
                    TextButton(
                        onPressed: _busy
                            ? null
                            : () => _openAccess(context, AccessMode.reset),
                        child: const Text('忘记密码')),
                    OutlinedButton(
                        onPressed: _busy
                            ? null
                            : () => _openAccess(context, AccessMode.register),
                        child: const Text('注册')),
                  ],
                ),
              ),
            ),
          ),
        ),
      );
}
