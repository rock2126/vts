import 'dart:async';
import 'dart:convert';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/core/notifications/push_notification_service.dart';

class _Messaging implements PushMessaging {
  String? token = 'initial-token';
  final changes = StreamController<String>.broadcast(sync: true);
  bool deleted = false;
  @override
  Future<String?> requestToken() async => token;
  @override
  Stream<String> get tokenChanges => changes.stream;
  @override
  Future<void> deleteToken() async {
    deleted = true;
  }
}

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  late _Messaging messaging;
  late PushNotificationService push;
  late VtsApiClient api;
  late List<http.Request> requests;
  var failUnregister = false;
  setUp(() {
    FlutterSecureStorage.setMockInitialValues({});
    messaging = _Messaging();
    requests = [];
    failUnregister = false;
    api = VtsApiClient(client: MockClient((request) async {
      requests.add(request);
      return http.Response(
          jsonEncode({
            'success':
                !(failUnregister && request.url.path.endsWith('/unregister')),
            'data': true,
          }),
          200);
    }))
      ..accessToken = 'session-token';
    push =
        PushNotificationService(api, messaging: messaging, platform: 'android');
  });
  tearDown(() async {
    push.dispose();
    await messaging.changes.close();
    api.close();
  });

  test(
      'registers authenticated device, rotates token, and unbinds before deleting token',
      () async {
    await push.start('user-1');
    expect(push.state.value, PushState.registered);
    final first = jsonDecode(requests.single.body) as Map;
    expect(first['userId'], isNull);
    expect(first['installationId'], matches(RegExp(r'^[a-f0-9]{64}$')));
    expect(requests.single.headers['Blade-Auth'], 'Bearer session-token');
    messaging.changes.add('rotated-token');
    await push.stop(); // serialization waits for the refresh request
    expect(requests.map((r) => r.url.path).toList(), [
      '/api/blade-message/push/devices/register',
      '/api/blade-message/push/devices/register',
      '/api/blade-message/push/devices/unregister',
    ]);
    expect(jsonDecode(requests.last.body)['token'], 'rotated-token');
    expect(messaging.deleted, isTrue);
    expect(push.state.value, PushState.idle);
    messaging.changes.add('late-refresh');
    await Future<void>.delayed(Duration.zero);
    expect(requests.length, 3);
  });

  test('permission denial does not register and removes a previous binding',
      () async {
    await push.start('user-1');
    messaging.token = null;
    await push.start('user-1');
    expect(push.state.value, PushState.denied);
    expect(requests.last.url.path, endsWith('/unregister'));
  });

  test(
      'failed logout cleanup is visible and can be retried without losing binding',
      () async {
    await push.start('user-1');
    failUnregister = true;
    await expectLater(push.stop(), throwsA(isA<VtsApiException>()));
    expect(push.state.value, PushState.failed);
    expect(messaging.deleted, isTrue);
    failUnregister = false;
    await push.stop();
    expect(push.state.value, PushState.idle);
    expect(messaging.deleted, isTrue);
  });

  test('account switching preserves installation identity while rebinding',
      () async {
    await push.start('user-1');
    await push.stop();
    api.accessToken = 'second-session';
    await push.start('user-2');
    expect(jsonDecode(requests.first.body)['installationId'],
        jsonDecode(requests.last.body)['installationId']);
    expect(requests.last.headers['Blade-Auth'], 'Bearer second-session');
  });
}
