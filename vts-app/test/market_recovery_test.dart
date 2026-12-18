import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/core/notifications/push_notification_service.dart';
import 'package:vts_app/core/theme/app_theme.dart';
import 'package:vts_app/features/home/home_page.dart';
import 'package:vts_app/features/insights/insights_repository.dart';
import 'package:vts_app/features/markets/market_repository.dart';
import 'package:vts_app/features/markets/markets_page.dart';

Widget board(VtsApiClient api, {String account = '1'}) => MaterialApp(
    theme: AppTheme.light,
    home: Scaffold(
        body: MarketsPage(
            api: api,
            repository: MarketRepository(api),
            userId: 'user',
            accountId: account)));

http.Response quoteList(String symbol) => http.Response(
    jsonEncode({
      'success': true,
      'data': [
        {'accountGroupId': 'g', 'symbol': symbol, 'classify': '30'}
      ]
    }),
    200);

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  setUp(() => FlutterSecureStorage.setMockInitialValues({}));

  testWidgets('offline startup recovers account and instruments with GET only',
      (tester) async {
    int accounts = 0, lists = 0;
    final methods = <String>[];
    final api = VtsApiClient(client: MockClient((request) async {
      methods.add(request.method);
      switch (request.url.path.split('/').last) {
        case 'detail':
          if (++accounts == 1) throw http.ClientException('connection closed');
          return http.Response(
              jsonEncode({
                'success': true,
                'data': {
                  'accountList': [
                    {
                      'id': '1010',
                      'money': '10',
                      'currencyUnit': 'USD',
                      'isSimulate': true,
                      'status': 'ENABLE'
                    }
                  ]
                }
              }),
              200);
        case 'tradeSymbolList':
          return ++lists == 1
              ? http.Response('unavailable', 502)
              : quoteList('EURUSD');
        default:
          return http.Response(
              '{"success":true,"data":{"records":[],"items":[]}}', 200);
      }
    }));
    final push = PushNotificationService(api);
    addTearDown(api.close);
    addTearDown(push.dispose);
    await tester.pumpWidget(MaterialApp(
        theme: AppTheme.light,
        home: HomePage(
            api: api,
            userId: 'u',
            insights: InsightsRepository(api),
            push: push,
            onSignedOut: () async {})));
    await tester.pump();
    expect(find.text('账户连接中断，正在重试'), findsOneWidget);
    await tester.pump(const Duration(seconds: 2));
    await tester.pump();
    await tester.pump();
    expect(accounts, 2);
    expect(lists, 1);
    expect(find.text('行情连接中断，正在重试'), findsOneWidget);
    expect(find.text('行情暂不可用，点击重试'), findsNothing);
    await tester.tap(find.text('行情').last);
    await tester.pump();
    expect(find.text('行情连接中断，正在重试'), findsOneWidget);
    await tester.pump(const Duration(seconds: 2));
    await tester.pump();
    await tester.pump();
    expect(find.text('EURUSD'), findsOneWidget);
    expect(lists, 2);
    expect(methods.toSet(), {'GET'});
    await tester.pumpWidget(const SizedBox());
  });

  testWidgets('a new account cancels pending retries and ignores the old list',
      (tester) async {
    final ids = <String>[];
    final api = VtsApiClient(client: MockClient((request) async {
      if (!request.url.path.endsWith('/tradeSymbolList')) {
        return http.Response('{}', 200);
      }
      final id = request.url.queryParameters['accountId']!;
      ids.add(id);
      return id == '1' ? http.Response('', 503) : quoteList('GBPUSD');
    }));
    addTearDown(api.close);
    await tester.pumpWidget(board(api));
    await tester.pump();
    await tester.pumpWidget(board(api, account: '2'));
    await tester.pump();
    await tester.pump(const Duration(seconds: 5));
    expect(ids, ['1', '2']);
    expect(find.text('GBPUSD'), findsOneWidget);
    await tester.pumpWidget(const SizedBox());
  });

  testWidgets(
      'read retries stop at the configured cap and manual retry still works',
      (tester) async {
    int calls = 0;
    final api = VtsApiClient(client: MockClient((request) async {
      if (!request.url.path.endsWith('/tradeSymbolList')) {
        return http.Response('{}', 200);
      }
      return ++calls <= 4 ? http.Response('', 503) : quoteList('GBPUSD');
    }));
    addTearDown(api.close);
    await tester.pumpWidget(board(api));
    await tester.pump();
    for (final seconds in [2, 5, 12, 30]) {
      await tester.pump(Duration(seconds: seconds));
      await tester.pump();
    }
    expect(calls, 4);
    expect(find.text('行情加载失败，请检查连接'), findsOneWidget);
    await tester.tap(find.text('重新加载行情'));
    await tester.pump();
    await tester.pump();
    expect(calls, 5);
    expect(find.text('GBPUSD'), findsOneWidget);
    await tester.pumpWidget(const SizedBox());
  });

  testWidgets('authentication and business errors never replay requests',
      (tester) async {
    for (final code in [401, 403, 429, 200]) {
      int calls = 0;
      final api = VtsApiClient(client: MockClient((request) async {
        calls++;
        return http.Response('{"success":false}', code);
      }));
      await tester.pumpWidget(board(api));
      await tester.pump();
      await tester.pump(const Duration(minutes: 1));
      expect(calls, 1);
      expect(find.text('行情连接中断，正在重试'), findsNothing);
      await tester.pumpWidget(const SizedBox());
      api.close();
    }
  });
}
