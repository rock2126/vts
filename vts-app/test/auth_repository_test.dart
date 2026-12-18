import 'dart:convert';

import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:vts_app/core/auth/session_store.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/features/auth/auth_repository.dart';

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  test('signed-out launch reaches login without depending on the network',
      () async {
    FlutterSecureStorage.setMockInitialValues({});
    final api = VtsApiClient(
        client: MockClient((_) async => fail('unexpected network request')));
    addTearDown(api.close);
    expect(await AuthRepository(api, SessionStore()).restore(), isNull);
  });
  test('login and refresh use a single tenant-scoped OAuth form', () async {
    FlutterSecureStorage.setMockInitialValues({});
    final requests = <http.Request>[];
    final api = VtsApiClient(client: MockClient((request) async {
      if (request.url.path == '/platform/config.json') {
        return http.Response(
            jsonEncode({'CLIENT_ID_H5': 'id', 'CLIENT_SECRET_H5': 'secret'}),
            200);
      }
      requests.add(request);
      return http.Response(
          jsonEncode({
            'user_id': '101',
            'access_token': 'access-${requests.length}',
            'refresh_token': 'refresh',
            'expires_in': 1,
          }),
          200);
    }));
    addTearDown(api.close);
    final repo = AuthRepository(api, SessionStore());
    await repo.signIn(username: 'test@example.com', password: 'example');
    final session = await repo.restore();
    expect(session?.accessToken, 'access-2');
    expect(requests.map((r) => r.bodyFields['grant_type']),
        ['password', 'refresh_token']);
    for (final request in requests) {
      expect(request.url.path, '/api/blade-auth/oauth/token');
      expect(request.url.hasQuery, isFalse);
      expect(request.headers['Tenant-Id'], VtsApiClient.tenantId);
      expect(request.headers['Authorization'], startsWith('Basic '));
    }
    expect(requests.last.bodyFields['refresh_token'], 'refresh');
  });
}
