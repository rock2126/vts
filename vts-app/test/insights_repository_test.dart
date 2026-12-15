import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/features/insights/insights_repository.dart';

void main() {
  test('loads typed economic calendar events with encoded filters', () async {
    Uri? requested;
    final client = _FakeClient((uri, _) async {
      requested = uri;
      return _json({
        'data': {
          'items': [_calendarJson()]
        }
      });
    });
    final api = VtsApiClient(client: client)..locale = 'en-US';

    final events =
        await InsightsRepository(api).calendar(keyword: 'CPI', impacts: '3');

    expect(events.single.name, 'CPI');
    expect(requested?.queryParameters['keyword'], 'CPI');
    expect(requested?.queryParameters['impacts'], '3');
    api.close();
  });

  test('loads signals and news page metadata', () async {
    var calls = 0;
    final client = _FakeClient((uri, _) async {
      calls++;
      if (uri.path.contains('trading-signals')) {
        return _json({
          'data': {
            'items': [_signalJson()]
          }
        });
      }
      return _json({
        'data': {
          'items': [_newsJson()],
          'hasMore': true
        }
      });
    });
    final api = VtsApiClient(client: client);
    final repository = InsightsRepository(api);

    final signals = await repository.signals(category: 'forex');
    final news = await repository.news(page: 2, tier: 'official');

    expect(signals.single.direction, 'bullish');
    expect(news.hasMore, isTrue);
    expect(news.items.single.title, 'Market update');
    expect(calls, 2);
    api.close();
  });
}

Map<String, dynamic> _calendarJson() => {
      'id': 'event-date-1',
      'eventId': 'event-1',
      'name': 'CPI',
      'timestamp': 1797000000000,
      'impact': 3,
      'countryCode': 'US',
    };

Map<String, dynamic> _signalJson() => {
      'id': 'signal-1',
      'symbol': 'EUR/USD',
      'direction': 'bullish',
      'timeframe': '1H',
      'expectedMove': '+0.4%',
      'targetPrice': '1.1200',
      'pivotPrice': '1.1100',
    };

Map<String, dynamic> _newsJson() => {
      'id': 'news-1',
      'title': 'Market update',
      'publishedTimestamp': 1797000000000,
    };

http.Response _json(Map<String, dynamic> body) =>
    http.Response(jsonEncode(body), 200);

class _FakeClient extends http.BaseClient {
  _FakeClient(this.handler);

  final Future<http.Response> Function(Uri uri, Map<String, String> headers)
      handler;

  @override
  Future<http.StreamedResponse> send(http.BaseRequest request) async {
    final response = await handler(request.url, request.headers);
    return http.StreamedResponse(
        Stream.value(response.bodyBytes), response.statusCode,
        headers: response.headers);
  }
}
