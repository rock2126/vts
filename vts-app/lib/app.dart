import 'package:flutter/material.dart';

import 'core/auth/session_store.dart';
import 'core/network/vts_api_client.dart';
import 'core/theme/app_theme.dart';
import 'features/auth/auth_repository.dart';
import 'features/auth/login_page.dart';
import 'features/home/home_page.dart';
import 'features/insights/insights_repository.dart';

class VtsApp extends StatefulWidget {
  const VtsApp({super.key});

  @override
  State<VtsApp> createState() => _VtsAppState();
}

class _VtsAppState extends State<VtsApp> {
  final _api = VtsApiClient();
  late final _sessions = SessionStore();
  late final _auth = AuthRepository(_api, _sessions);
  late final _insights = InsightsRepository(_api);
  VtsSession? _session;
  Object? _startupError;
  var _loading = true;

  @override
  void initState() {
    super.initState();
    _restoreSession();
  }

  Future<void> _restoreSession() async {
    try {
      final session = await _auth.restore();
      if (mounted) setState(() => _session = session);
    } catch (error) {
      if (mounted) setState(() => _startupError = error);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  void dispose() {
    _api.close();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => MaterialApp(
        title: 'VTS',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light,
        home: _loading
            ? const Scaffold(body: Center(child: CircularProgressIndicator()))
            : _startupError != null
                ? _StartupError(error: _startupError!, retry: _restoreSession)
                : _session == null
                    ? LoginPage(
                        repository: _auth,
                        onAuthenticated: (session) =>
                            setState(() => _session = session))
                    : HomePage(
                        insights: _insights,
                        api: _api,
                        sessions: _sessions,
                        userId: _session?.userId,
                        onSignedOut: () => setState(() => _session = null),
                      ),
      );
}

class _StartupError extends StatelessWidget {
  const _StartupError({required this.error, required this.retry});

  final Object error;
  final VoidCallback retry;

  @override
  Widget build(BuildContext context) => Scaffold(
        body: Center(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              Text('初始化失败：$error', textAlign: TextAlign.center),
              const SizedBox(height: 16),
              FilledButton(onPressed: retry, child: const Text('重试')),
            ]),
          ),
        ),
      );
}
