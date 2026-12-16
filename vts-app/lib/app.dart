import 'dart:async';

import 'package:flutter/material.dart';

import 'core/auth/session_store.dart';
import 'core/network/vts_api_client.dart';
import 'core/notifications/push_notification_service.dart';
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
  final _messenger = GlobalKey<ScaffoldMessengerState>();
  final _api = VtsApiClient();
  late final _sessions = SessionStore();
  late final _push = PushNotificationService(_api);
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
    if (!_loading) {
      setState(() {
        _loading = true;
        _startupError = null;
      });
    }
    try {
      final session = await _auth.restore();
      if (mounted) {
        setState(() => _session = session);
        if (session?.userId != null) unawaited(_push.start(session!.userId!));
      }
    } catch (error) {
      if (mounted) setState(() => _startupError = error);
    } finally {
      if (mounted) setState(() => _loading = false);
    }
  }

  @override
  void dispose() {
    _push.dispose();
    _api.close();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => MaterialApp(
        scaffoldMessengerKey: _messenger,
        title: 'BayGold',
        debugShowCheckedModeBanner: false,
        theme: AppTheme.light,
        home: _loading
            ? const Scaffold(
                backgroundColor: Colors.white,
                body: Center(
                    child: Column(mainAxisSize: MainAxisSize.min, children: [
                  Brand(),
                  SizedBox(height: 30),
                  SizedBox(
                      width: 130, child: LinearProgressIndicator(minHeight: 2))
                ])))
            : _startupError != null
                ? _StartupError(retry: _restoreSession)
                : _session == null
                    ? LoginPage(
                        repository: _auth,
                        onAuthenticated: (session) {
                          setState(() => _session = session);
                          if (session.userId != null) {
                            unawaited(_push.start(session.userId!));
                          }
                        })
                    : HomePage(
                        insights: _insights,
                        api: _api,
                        userId: _session?.userId,
                        push: _push,
                        onSignedOut: () async {
                          try {
                            await _push.stop();
                          } catch (_) {
                            _messenger.currentState
                                ?.showSnackBar(const SnackBar(
                              content: Text('无法确认推送解绑，请在联网后重新登录并退出。'),
                            ));
                          }
                          await _auth.signOut();
                          if (mounted) setState(() => _session = null);
                        },
                      ),
      );
}

class _StartupError extends StatelessWidget {
  const _StartupError({required this.retry});

  final VoidCallback retry;

  @override
  Widget build(BuildContext context) => Scaffold(
        body: Center(
          child: Padding(
            padding: const EdgeInsets.all(24),
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              const Brand(),
              const SizedBox(height: 24),
              const Text('暂时无法连接平台，请检查网络后重试', textAlign: TextAlign.center),
              const SizedBox(height: 16),
              FilledButton(onPressed: retry, child: const Text('重试')),
            ]),
          ),
        ),
      );
}
