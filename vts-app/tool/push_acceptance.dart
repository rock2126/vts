// Run on a disposable Android emulator against the loopback-only test fixture.
import 'dart:async';
import 'dart:convert';
import 'dart:io';
import 'package:vts_app/core/auth/session_store.dart';
import 'package:vts_app/features/auth/auth_repository.dart';
import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter/widgets.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/core/notifications/push_notification_service.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  if (!kDebugMode) throw StateError('Debug only');
  const local = bool.fromEnvironment('VTS_LOCAL_LOGIN');
  final api = VtsApiClient(timeout: const Duration(seconds: 60))
    ..origin = local ? 'http://127.0.0.1:18080' : 'http://127.0.0.1:18761';
  final auth = AuthRepository(api, SessionStore());
  var user = '101';
  final push = PushNotificationService(api);
  final real = FirebasePushMessaging();
  try {
    if (local) {
      final file = File('/data/data/com.vts.vts_app/cache/push-fixture.json');
      final credentials = jsonDecode(await file.readAsString());
      await file.delete();
      final session = await auth.signIn(
          username: credentials['email'], password: credentials['password']);
      user = session.userId!;
      debugPrint('VTS_CHECK signed in');
    } else {
      api.accessToken = 'emulator-fixture';
    }
    final initial =
        await real.requestToken().timeout(const Duration(seconds: 40));
    if (initial == null) throw StateError('notifications denied');
    debugPrint('VTS_CHECK FCM acquired');
    await push.start(user);
    if (push.state.value != PushState.registered) {
      throw StateError('registration failed');
    }
    debugPrint('VTS_CHECK registered');
    if (local) await Future<void>.delayed(const Duration(seconds: 8));
    final refreshed = Completer<void>();
    void observeRefresh() {
      if (!refreshed.isCompleted && push.state.value == PushState.registered) {
        refreshed.complete();
      }
    }

    push.state.addListener(observeRefresh);
    await real.deleteToken();
    final rotated = await FirebaseMessaging.instance
        .getToken()
        .timeout(const Duration(seconds: 40));
    if (rotated == null || rotated == initial) throw StateError('no rotation');
    await refreshed.future.timeout(const Duration(seconds: 20));
    push.state.removeListener(observeRefresh);
    debugPrint('VTS_CHECK rotated');
    if (local) await Future<void>.delayed(const Duration(seconds: 8));
    await push.stop();
    if (local) await auth.signOut();
    debugPrint('VTS_CHECK unregistered');
  } catch (error) {
    debugPrint(
        'VTS_CHECK failed ${error.runtimeType} ${error is StateError ? error.message : error is FirebaseException ? error.code : error is VtsApiException ? error.statusCode : ""}');
  } finally {
    push.dispose();
    api.close();
  }
}
