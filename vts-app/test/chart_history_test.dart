import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/features/markets/chart_history.dart';

void main() {
  test('requests chart rows using raw millisecond cursors and native symbol',
      () async {
    final requests = <http.Request>[];
    final api = VtsApiClient(client: MockClient((request) async {
      requests.add(request);
      return http.Response(
          jsonEncode({
            'success': true,
            'data': {
              'bars': ['1700010000000,5,7,3,6,1700006400000'],
              'buckets': [
                {
                  'start': 1700010000000,
                  'end': 1700096400000,
                  'chartTime': 1700006400000
                }
              ]
            }
          }),
          200);
    }))
      ..accessToken = 'fixture';
    addTearDown(api.close);
    final history = ChartHistory(api, 'EURUSD');
    for (final type in periods.values) {
      final data = await history.load({
        'symbol': 'OTHER',
        'klineType': type,
        'klineTime': 1700096400000,
        'first': false
      });
      final req = requests.last;
      expect(
          req.url.path, '/api/trade-market/marketApi/kline/symbol/klineList');
      expect(req.url.queryParameters, {
        'symbol': 'EURUSD',
        'klineType': type,
        'chart': 'true',
        'size': '200',
        'current': '1',
        'first': 'false',
        'klineTime': '1700096400000'
      });
      expect(req.headers['Blade-Auth'], 'Bearer fixture');
      expect(data['bars'].single, endsWith(',1700006400000'));
      expect(data['buckets'].single['start'], 1700010000000);
    }
    expect(requests.length, 9);
    await expectLater(history.load({'klineType': 'bad', 'klineTime': 1}),
        throwsFormatException);
    expect(requests.length, 9);
  });

  test(
      'rejects an incompatible history response instead of showing an empty chart',
      () async {
    final api = VtsApiClient(
        client: MockClient(
            (_) async => http.Response('{"success":true,"data":[]}', 200)));
    addTearDown(api.close);
    await expectLater(
        ChartHistory(api, 'XAUUSD')
            .load({'klineType': '15min', 'klineTime': 1700096400000}),
        throwsFormatException);
  });
}
