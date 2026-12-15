import 'dart:async';
import 'dart:convert';
import 'dart:math';

import 'package:firebase_core/firebase_core.dart';
import 'package:firebase_messaging/firebase_messaging.dart';
import 'package:flutter/foundation.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';

import '../network/vts_api_client.dart';

enum PushState { idle, registering, registered, denied, failed }

abstract class PushMessaging {
  Future<String?> requestToken();
  Stream<String> get tokenChanges;
  Future<void> deleteToken();
}

class FirebasePushMessaging implements PushMessaging {
  @override
  Future<String?> requestToken() async {
    await Firebase.initializeApp();
    final settings = await FirebaseMessaging.instance.requestPermission(
      alert: true,
      badge: true,
      sound: true,
    );
    if (settings.authorizationStatus == AuthorizationStatus.denied) return null;
    final token = await FirebaseMessaging.instance.getToken();
    if (token == null || token.isEmpty) {
      throw StateError('FCM token unavailable');
    }
    return token;
  }

  @override
  Stream<String> get tokenChanges => FirebaseMessaging.instance.onTokenRefresh;
  @override
  Future<void> deleteToken() => FirebaseMessaging.instance.deleteToken();
}

class PushNotificationService {
  PushNotificationService(
    this._api, {
    PushMessaging? messaging,
    FlutterSecureStorage? storage,
    String? platform,
  })  : _messaging = messaging ?? FirebasePushMessaging(),
        _storage = storage ?? const FlutterSecureStorage(),
        _platform = platform ??
            (defaultTargetPlatform == TargetPlatform.iOS ? 'ios' : 'android');

  final VtsApiClient _api;
  final PushMessaging _messaging;
  final FlutterSecureStorage _storage;
  final String _platform;
  final state = ValueNotifier(PushState.idle);
  static const _installationKey = 'vts.push.installation.v1';
  static const _bindingKey = 'vts.push.binding.v1';
  StreamSubscription<String>? _refresh;
  Future<void> _queue = Future.value();
  bool _active = false;
  bool _disposed = false;
  String? _userId;

  Future<void> _serialize(Future<void> Function() action) {
    final next = _queue.then((_) => action());
    _queue = next.catchError((Object _) {});
    return next;
  }

  void _set(PushState value) {
    if (!_disposed) state.value = value;
  }

  Future<String> _installation() async {
    final existing = await _storage.read(key: _installationKey);
    if (existing != null) return existing;
    final random = Random.secure();
    final id = List.generate(
            32, (_) => random.nextInt(256).toRadixString(16).padLeft(2, '0'))
        .join();
    await _storage.write(key: _installationKey, value: id);
    return id;
  }

  Map<String, dynamic> _body(String installation, String token) => {
        'installationId': installation,
        'token': token,
        'platform': _platform,
      };

  Future<void> _register(String token) async {
    if (!_active || _disposed) return;
    _set(PushState.registering);
    final installation = await _installation();
    final response = await _api.postJson(
        '/api/blade-message/push/devices/register', _body(installation, token));
    if (response['value'] != true) {
      throw StateError('Registration not confirmed');
    }
    await _storage.write(
        key: _bindingKey,
        value: jsonEncode({
          ..._body(installation, token),
          'userId': _userId,
        }));
    _set(PushState.registered);
  }

  Future<void> start(String userId) => _serialize(() async {
        _active = true;
        _userId = userId;
        _set(PushState.registering);
        await _refresh?.cancel();
        _refresh = null;
        try {
          final token = await _messaging
              .requestToken()
              .timeout(const Duration(seconds: 45));
          if (_disposed) return;
          if (token == null) {
            await _removeBinding();
            _set(PushState.denied);
            return;
          }
          // Subscribe before registration so a concurrent refresh is queued after it.
          _refresh = _messaging.tokenChanges.listen((token) {
            unawaited(_serialize(() async {
              try {
                await _register(token);
              } catch (_) {
                _set(PushState.failed);
              }
            }));
          }, onError: (Object _) => _set(PushState.failed));
          await _register(token);
        } catch (_) {
          _set(PushState.failed);
        }
      });

  Future<void> _removeBinding() async {
    final raw = await _storage.read(key: _bindingKey);
    if (raw == null) return;
    final binding = jsonDecode(raw) as Map<String, dynamic>;
    final response =
        await _api.postJson('/api/blade-message/push/devices/unregister', {
      'installationId': binding['installationId'],
      'token': binding['token'],
      'platform': binding['platform'],
    });
    if (response['value'] != true) throw StateError('Removal not confirmed');
    await _storage.delete(key: _bindingKey);
  }

  Future<void> stop() => _serialize(() async {
        _active = false;
        await _refresh?.cancel();
        _refresh = null;
        try {
          // Keep the authenticated session until server-side removal succeeds.
          await _removeBinding();
          _set(PushState.idle);
        } catch (_) {
          _set(PushState.failed);
          rethrow;
        } finally {
          // Attempt to invalidate the device token even when the API is offline.
          try {
            await _messaging.deleteToken().timeout(const Duration(seconds: 5));
          } catch (_) {
            // Firebase may not be initialized or reachable during sign-out.
          }
        }
      });

  void dispose() {
    _active = false;
    _disposed = true;
    unawaited(_refresh?.cancel());
    state.dispose();
  }
}
