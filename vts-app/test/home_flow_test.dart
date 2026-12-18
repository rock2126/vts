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
import 'package:vts_app/features/markets/markets_page.dart';
import 'package:vts_app/features/portfolio/portfolio_tab.dart';
import 'package:vts_app/features/home/strategies.dart';
import 'package:vts_app/features/home/assets_page.dart';
import 'package:vts_app/features/insights/insights_repository.dart';

void main() {
  testWidgets(
      'Chinese strategy filters route a signal to its matching chart and period',
      (tester) async {
    final api = VtsApiClient(
        client: MockClient((r) async => http.Response(
            jsonEncode({
              'success': true,
              'data': {
                'items': [
                  {
                    'symbol': 'EUR/USD',
                    'timeframe': '30 MIN',
                    'direction': 'neutral'
                  }
                ]
              }
            }),
            200)));
    String? selected, period;
    await tester.pumpWidget(MaterialApp(
        home: Scaffold(
            body: Strategies(
                insights: InsightsRepository(api),
                instruments: const [
                  {'symbol': 'EURUSD'}
                ],
                open: (row, {interval}) {
                  selected = row['symbol'];
                  period = interval;
                }))));
    await tester.pumpAndSettle();
    for (final label in ['外汇', '股票', '商品', '指数', '加密']) {
      expect(find.text(label), findsOneWidget);
    }
    expect(find.text('forex'), findsNothing);
    await tester.tap(find.text('EUR/USD'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('查看 EURUSD 图表'));
    await tester.pumpAndSettle();
    expect(selected, 'EURUSD');
    expect(period, '30');
    expect(signalInterval('4 HOUR'), '240');
    expect(signalInterval('unknown'), isNull);
    api.close();
  });
  test('unknown account type never authorizes funding or trading', () {
    final a = TradingAccount(
        {'id': '100', 'status': 'ENABLE', 'money': '2000000000000000.20'});
    expect(a.live, isFalse);
    expect(a.tradingAllowed, isFalse);
    expect(a.amount('money'), '2000000000000000.20');
    expect(a.amount('margin'), '—');
  });
  testWidgets(
      'five menus, account isolation, position queries and balance privacy',
      (tester) async {
    FlutterSecureStorage.setMockInitialValues({});
    tester.view.physicalSize = const Size(360, 740);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    final requests = <Uri>[];
    final api = VtsApiClient(client: MockClient((request) async {
      requests.add(request.url);
      final data = switch (request.url.path.split('/').last) {
        'detail' => {
            'accountList': [
              for (final demo in [false, true])
                {
                  'id': demo ? '1000002222' : '1000001111',
                  'money': demo ? '500' : '12',
                  'currencyUnit': 'USD',
                  'status': 'ENABLE',
                  'isSimulate': demo
                }
            ]
          },
        'tradeSymbolList' => [
            {'accountGroupId': 'g', 'symbol': 'EURUSD', 'classify': '30'}
          ],
        'klineList' => {'bars': [], 'buckets': []},
        _ => {'records': [], 'items': []}
      };
      return http.Response(jsonEncode({'success': true, 'data': data}), 200);
    }));
    final push = PushNotificationService(api);
    Future<void> tap(String name) async {
      await tester.tap(find.text(name).last);
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    }

    Widget app() => MaterialApp(
        theme: AppTheme.light,
        home: HomePage(
            api: api,
            userId: 'u',
            insights: InsightsRepository(api),
            push: push,
            onSignedOut: () async {}));
    await tester.pumpWidget(app());
    await tester.pumpAndSettle();
    expect(find.text('精选行情'), findsOneWidget);
    expect(find.text('账户净值'), findsOneWidget);
    expect(find.textContaining('全球市场'), findsNothing);
    expect(find.text('策略'), findsOneWidget);
    expect(find.text('图表'), findsOneWidget);
    await tap('行情');
    expect(find.text('EURUSD'), findsOneWidget);
    final review =
        tester.widget<MarketsPage>(find.byType(MarketsPage)).onReview!;
    review(PortfolioTab.cancelled);
    await tester.pumpAndSettle();
    expect(find.text('暂无已撤单记录'), findsOneWidget);
    expect(requests.last.queryParameters['status'], 'CANCEL');
    review(PortfolioTab.positions);
    await tester.pumpAndSettle();
    expect(find.text('暂无持仓记录'), findsOneWidget);
    expect(find.text('12.00'), findsOneWidget);
    await tap('挂单');
    expect(requests.last.queryParameters['status'], 'ENTRUST');
    final pendingBeforeResume =
        requests.where((r) => r.queryParameters['status'] == 'ENTRUST').length;
    tester.binding.handleAppLifecycleStateChanged(AppLifecycleState.paused);
    tester.binding.handleAppLifecycleStateChanged(AppLifecycleState.resumed);
    await tester.pump(const Duration(milliseconds: 250));
    await tester.pumpAndSettle();
    expect(tester.takeException(), isNull);
    expect(
        requests.where((r) => r.queryParameters['status'] == 'ENTRUST').length,
        pendingBeforeResume + 1);
    await tap('已撤单');
    expect(requests.last.queryParameters['status'], 'CANCEL');
    await tap('已平仓');
    expect(requests.last.queryParameters['status'], 'FINISH');
    expect(requests.last.path.endsWith('/bgaOrderPage'), isTrue);
    await tester.tap(find.byTooltip('隐藏金额'));
    await tester.pumpAndSettle();
    await tap('我的');
    expect(find.text('12.00'), findsNothing);
    expect(find.text('入金'), findsOneWidget);
    await tap('真实账户  ·  1111');
    await tap('模拟账户  ·  2222');
    expect(find.text('入金'), findsNothing);
    final beforeStaleReview = requests.length;
    review(PortfolioTab.pending);
    await tester.pumpAndSettle();
    expect(requests.length, beforeStaleReview);
    expect(find.text('暂无挂单记录'), findsNothing);
    await tap('交易');
    expect(
        requests.any((r) =>
            r.path.endsWith('bgaOrderPage') &&
            r.queryParameters['accountId'] == '1000002222'),
        isTrue);
    await tester.pumpWidget(const SizedBox());
    await tester.pumpWidget(app());
    await tester.pumpAndSettle();
    expect(find.byTooltip('显示金额'), findsOneWidget);
    await tap('持仓');
    expect(find.text('模拟账户  ·  2222'), findsOneWidget);
    expect(find.byTooltip('显示金额'), findsOneWidget);
    await tester.pumpWidget(const SizedBox());
    push.dispose();
    api.close();
  });
}
