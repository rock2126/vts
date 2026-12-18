import 'dart:async';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/features/markets/market_repository.dart';
import 'package:vts_app/features/home/assets_page.dart';
import 'package:vts_app/features/markets/order_draft.dart';
import 'package:vts_app/features/markets/quote_stream.dart';
import 'package:vts_app/features/markets/quote_view.dart';
import 'package:vts_app/features/markets/markets_page.dart';
import 'package:vts_app/features/markets/trade_page.dart';
import 'package:vts_app/features/portfolio/portfolio_page.dart';
import 'package:vts_app/features/portfolio/portfolio_tab.dart';

const row = <String, dynamic>{
  'symbol': 'EURUSD',
  'accountGroupId': 'g1',
  'symbolDecimal': 5,
  'symbolConf': {
    'minTrade': '0.01',
    'tradeStep': '0.01',
    'maxTrade': '10',
    'tradeLicense': 'ENABLE',
    'limitStopLevel': 1,
    'orderType': '10,20,30,40,50,80,90'
  }
};
QuoteTick tick({String group = 'g1', int age = 0}) => QuoteTick(
    symbol: 'EURUSD',
    group: group,
    buy: 1.10,
    sell: 1.10025,
    timestamp: DateTime.now().millisecondsSinceEpoch - age);
OrderDraft draft(
        {bool buy = true,
        EntryKind kind = EntryKind.market,
        String lots = '0.03',
        String entry = '',
        String stop = '',
        String target = ''}) =>
    OrderDraft(
        account: '1234567890123456789',
        instrument: row,
        kind: kind,
        buy: buy,
        lots: lots,
        entry: entry,
        stop: stop,
        target: target);
void main() {
  testWidgets(
      'market and limit tickets reconcile close and cancel via the portfolio',
      (tester) async {
    const id = '9007199254740993';
    final account =
        TradingAccount({'id': id, 'isSimulate': true, 'status': 'ENABLE'});
    final writes = <String>[];
    final reviews = <PortfolioTab>[];
    final positions = <Map<String, dynamic>>[];
    final pending = <Map<String, dynamic>>[];
    final api = VtsApiClient(client: MockClient((r) async {
      final action = r.url.pathSegments.last;
      http.Response ok(dynamic data) =>
          http.Response(jsonEncode({'success': true, 'data': data}), 200);
      if (action == 'newOrderMargin') return ok('1.83');
      if (r.method == 'GET') {
        expect(r.url.queryParameters['accountId'], id);
        return ok({
          'records':
              r.url.queryParameters['status'] == 'BAG' ? positions : pending
        });
      }
      final body = jsonDecode(r.body) as Map<String, dynamic>;
      if (action == 'orderCancel') {
        expect(r.url.queryParameters['id'], pending.single['id']);
        pending.clear();
        writes.add('cancel');
        return ok(null);
      }
      expect(action, 'createOrder');
      expect(body['tradeAccountId'], id);
      expect(body['orderVolume'], '0.01');
      if (body['executeOrderId'] != null) {
        expect(body['executeOrderId'], positions.single['id']);
        expect(body['buySell'], 'SELL');
        positions.clear();
        writes.add('close');
        return ok({'id': '3', 'status': 'FINISH'});
      }
      final limit = body['type'] == 'LIMIT_BUY_ORDER';
      final order = {...body, 'id': limit ? '2' : '1'};
      (limit ? pending : positions).add(order);
      writes.add(body['type'] as String);
      return ok({'id': order['id'], 'status': limit ? 'ENTRUST' : 'FINISH'});
    }));
    addTearDown(api.close);
    final repository = MarketRepository(api);
    Future<void> refresh() async {
      account.positions(repository.positions(id));
    }

    final nav = GlobalKey<NavigatorState>();
    await refresh();
    expect(await account.snapshot.value, isEmpty);
    await tester.pumpWidget(MaterialApp(
        navigatorKey: nav,
        home: Scaffold(
            body: PortfolioPage(
                api: api,
                account: account,
                hidden: false,
                summary: const SizedBox(),
                refresh: refresh,
                onNew: () async {
                  await nav.currentState!.push(MaterialPageRoute<void>(
                      builder: (_) => TradePage(
                          repository: repository,
                          onReview: reviews.add,
                          symbol: row,
                          accountId: id,
                          initialQuote: tick(),
                          ticks: const Stream.empty())));
                  await refresh();
                }))));
    await tester.pumpAndSettle();
    Future<void> tap(String label) async {
      final button = find.text(label);
      expect(button, findsOneWidget);
      await tester.ensureVisible(button);
      await tester.tap(button);
      await tester.pumpAndSettle();
      expect(tester.takeException(), isNull);
    }

    await tap('前往交易');
    await tap('预览市价买入单');
    await tap('确认提交市价买入单');
    expect(find.text('订单已完成'), findsOneWidget);
    await tap('查看持仓');
    expect(reviews, [PortfolioTab.positions]);
    await tester.pump(const Duration(seconds: 5));
    await tester.pumpAndSettle();
    await tap('EURUSD');
    await tap('平仓');
    await tap('确认平仓');
    expect(find.text('暂无持仓记录'), findsOneWidget);
    await tap('前往交易');
    await tap('限价');
    final entry = find.widgetWithText(TextField, '挂单价');
    final preview = find.widgetWithText(FilledButton, '预览限价买入单');
    expect(tester.widget<FilledButton>(preview).onPressed, isNull);
    await tester.enterText(entry, '1.2');
    await tester.pumpAndSettle();
    expect(find.text('挂单价须不高于 1.10024'), findsOneWidget);
    expect(tester.widget<FilledButton>(preview).onPressed, isNull);
    await tester.enterText(entry, '1.09');
    await tester.pumpAndSettle();
    expect(tester.widget<FilledButton>(preview).onPressed, isNotNull);
    await tester.tap(find.byTooltip('增加挂单价'));
    await tester.pumpAndSettle();
    expect(tester.widget<TextField>(entry).controller!.text, '1.09001');
    await tester.tap(find.byTooltip('减少挂单价'));
    await tester.pumpAndSettle();
    expect(tester.widget<TextField>(entry).controller!.text, '1.09000');
    await tester.enterText(entry, '1.09');
    await tester.pumpAndSettle();
    await tap('预览限价买入单');
    await tap('确认提交限价买入单');
    expect(find.text('已提交委托'), findsOneWidget);
    await tap('查看挂单');
    expect(reviews, [PortfolioTab.positions, PortfolioTab.pending]);
    await tester.pump(const Duration(seconds: 5));
    await tester.pumpAndSettle();
    await tap('挂单');
    await tap('EURUSD');
    await tap('撤单');
    await tap('确认撤单');
    expect(find.text('暂无挂单记录'), findsOneWidget);
    expect(writes, ['MARKET_ORDER', 'close', 'LIMIT_BUY_ORDER', 'cancel']);
  });

  test('quotes map dealer buy to customer bid and preserve the ask spread', () {
    final q = tick();
    expect(q.bid, 1.1);
    expect(q.ask, 1.10025);
    expect(q.spread(5), '0.00025');
    expect(q.fresh(q.timestamp! + 15001), isFalse);
    expect(q.fresh(q.timestamp! - 5001), isFalse);
  });
  test('reject stale, mismatched and invalid volumes, preserve IDs as strings',
      () {
    for (final q in [null, tick(group: 'other'), tick(age: 16000)]) {
      expect(() => draft().validate(q), throwsFormatException);
    }
    for (final lots in [
      '0',
      '0.009',
      '0.011',
      'NaN',
      'Infinity',
      '11',
      '1e1'
    ]) {
      expect(() => draft(lots: lots).validate(tick()), throwsFormatException);
    }
    final d = draft(entry: '123');
    d.validate(tick());
    expect(d.payload['tradeAccountId'], '1234567890123456789');
    expect(d.payload.containsKey('limitPrice'), isFalse);
    expect(d.payload['marginType'], 'CROSS_MARGIN');
  });
  test('limit, stop and protection prices use the side and price precision',
      () {
    draft(
            buy: false,
            kind: EntryKind.limit,
            entry: '1.11',
            stop: '1.12',
            target: '1.10')
        .validate(tick());
    draft(kind: EntryKind.stop, entry: '1.12').validate(tick());
    expect(draft(kind: EntryKind.stop, buy: false).type,
        'STOP_LOSS_MARKET_SELL_ORDER');
    for (final invalid in [
      draft(kind: EntryKind.limit, entry: '1.11'),
      draft(buy: false, kind: EntryKind.stop, entry: '1.11'),
      draft(stop: '1.1001'),
      draft(target: '1.100251')
    ]) {
      expect(() => invalid.validate(tick()), throwsFormatException);
    }
  });
  test(
      'permissions, order codes, protections and delayed quotes fail before submission',
      () {
    OrderDraft order(Map overrides,
            {bool buy = true,
            EntryKind kind = EntryKind.market,
            String entry = '',
            String stop = '',
            String target = ''}) =>
        OrderDraft(
            account: 'a',
            instrument: {
              ...row,
              'symbolConf': {...row['symbolConf'] as Map, ...overrides}
            },
            kind: kind,
            buy: buy,
            lots: '0.01',
            entry: entry,
            stop: stop,
            target: target);
    for (final access in ['ONLY_CLOSE', 'DISABLED', 'invalid', null]) {
      expect(() => order({'tradeLicense': access}).validate(tick()),
          throwsFormatException);
    }
    order({'tradeLicense': 'ONLY_BUY'}).validate(tick());
    order({'tradeLicense': 'ONLY_SELL'}, buy: false).validate(tick());
    for (final denied in [
      order({'tradeLicense': 'ONLY_SELL'}),
      order({'tradeLicense': 'ONLY_BUY'}, buy: false),
      order({'orderType': '20,30'}),
      order({'orderType': '10'}, stop: '1.09'),
      order({'orderType': '10'}, target: '1.12'),
      order({'orderType': '10,50'}, kind: EntryKind.limit, entry: '1.09'),
      order({'limitStopLevel': null}),
      order({'limitStopLevel': -1}),
      order({'quotationDelay': 0}),
    ]) {
      expect(() => denied.validate(tick()), throwsFormatException);
    }
    expect(() => order({'quotationDelay': 2}).validate(tick(age: 2000)),
        throwsFormatException);
    expect(() => order({'quotationDelay': 60}).validate(tick(age: 15000)),
        throwsFormatException);
    const rules = {'limitStopLevel': 5};
    order(rules, stop: '1.09995', target: '1.10005').validate(tick());
    order(rules, buy: false, stop: '1.10030', target: '1.10020')
        .validate(tick());
    order(rules,
            kind: EntryKind.limit,
            entry: '1.10020',
            target: '1.10025',
            stop: '1.10015')
        .validate(tick());
    order(rules, kind: EntryKind.stop, entry: '1.10030').validate(tick());
    for (final denied in [
      order(rules, stop: '1.09996'),
      order(rules, buy: false, target: '1.10021'),
      order(rules, kind: EntryKind.limit, entry: '1.10021'),
      order(rules, kind: EntryKind.stop, entry: '1.10029'),
      order(rules, kind: EntryKind.limit, entry: '1.10020', stop: '1.10016'),
    ]) {
      expect(() => denied.validate(tick()), throwsFormatException);
    }
  });
  testWidgets(
      'preview uses the back end, cancel sends no order, stale tick disables preview',
      (tester) async {
    final requests = <String>[];
    final api = VtsApiClient(client: MockClient((r) async {
      requests.add(r.url.path);
      return http.Response('{"success":true,"data":"1.83"}', 200);
    }));
    final stream = StreamController<QuoteTick>.broadcast();
    await tester.pumpWidget(MaterialApp(
        home: TradePage(
            repository: MarketRepository(api),
            symbol: row,
            accountId: '12345',
            initialQuote: tick(),
            ticks: stream.stream)));
    await tester.ensureVisible(find.text('预览市价买入单'));
    await tester.tap(find.text('预览市价买入单'));
    await tester.pumpAndSettle();
    expect(find.text('1.83'), findsOneWidget);
    expect(find.text('1.10025'), findsWidgets);
    await tester.tap(find.text('返回修改'));
    await tester.pumpAndSettle();
    expect(requests, ['/api/trade-core/coreApi/orders/newOrderMargin']);
    await tester.pumpWidget(const SizedBox());
    await tester.pumpWidget(MaterialApp(
        home: TradePage(
            repository: MarketRepository(api),
            symbol: row,
            accountId: '12345',
            initialQuote: tick(age: 16000),
            ticks: stream.stream)));
    expect(
        tester
            .widget<FilledButton>(find.widgetWithText(FilledButton, '预览市价买入单'))
            .onPressed,
        isNull);
    await tester.pumpWidget(const SizedBox());
    await stream.close();
    api.close();
  });
  testWidgets(
      'unknown limit response offers a read-only link to pending orders',
      (tester) async {
    final requests = <String>[];
    final reviews = <PortfolioTab>[];
    final api = VtsApiClient(client: MockClient((r) async {
      requests.add(r.url.pathSegments.last);
      return http.Response(
          jsonEncode({
            'success': true,
            'data': requests.last == 'createOrder'
                ? {'id': '4', 'status': 'UNKNOWN'}
                : '1.83'
          }),
          200);
    }));
    addTearDown(api.close);
    final nav = GlobalKey<NavigatorState>();
    await tester.pumpWidget(
        MaterialApp(navigatorKey: nav, home: const Scaffold(body: Text('列表'))));
    unawaited(nav.currentState!.push(MaterialPageRoute<void>(
        builder: (_) => TradePage(
            repository: MarketRepository(api),
            symbol: row,
            accountId: '123456789',
            initialQuote: tick(),
            ticks: const Stream.empty(),
            onReview: reviews.add))));
    await tester.pumpAndSettle();
    await tester.tap(find.text('限价'));
    await tester.pumpAndSettle();
    await tester.enterText(find.widgetWithText(TextField, '挂单价'), '1.09');
    await tester.pumpAndSettle();
    await tester.tap(find.text('预览限价买入单'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('确认提交限价买入单'));
    await tester.pumpAndSettle();
    expect(find.textContaining('提交结果未确认'), findsOneWidget);
    expect(find.text('预览限价买入单'), findsNothing);
    await tester.pump(const Duration(seconds: 30));
    await tester.tap(find.text('前往挂单核对'));
    await tester.pumpAndSettle();
    expect(reviews, [PortfolioTab.pending]);
    expect(requests, ['newOrderMargin', 'createOrder']);
    expect(find.text('列表'), findsOneWidget);
  });

  testWidgets('ambiguous submission locks the ticket and never retries',
      (tester) async {
    final requests = <String>[];
    final api = VtsApiClient(client: MockClient((r) async {
      requests.add(r.url.path.split('/').last);
      if (requests.last == 'createOrder') throw TimeoutException('no response');
      return http.Response('{"success":true,"data":"1.83"}', 200);
    }));
    await tester.pumpWidget(MaterialApp(
        home: TradePage(
            repository: MarketRepository(api),
            symbol: row,
            accountId: '123456789',
            initialQuote: tick(),
            ticks: const Stream.empty())));
    await tester.ensureVisible(find.text('预览市价买入单'));
    await tester.tap(find.text('预览市价买入单'));
    await tester.pumpAndSettle();
    expect(find.text('•••• 6789'), findsOneWidget);
    await tester.tap(find.text('确认提交市价买入单'));
    await tester.pumpAndSettle();
    expect(find.textContaining('提交结果未确认'), findsOneWidget);
    expect(
        tester
            .widget<FilledButton>(find.widgetWithText(FilledButton, '预览市价买入单'))
            .onPressed,
        isNull);
    await tester.pump(const Duration(seconds: 30));
    expect(requests, ['newOrderMargin', 'createOrder']);
    await tester.pumpWidget(const SizedBox());
    api.close();
  });

  testWidgets(
      'one-lot cost is independent of the ticket size and does not submit',
      (tester) async {
    final requests = <String>[];
    final api = VtsApiClient(client: MockClient((r) async {
      expect(r.url.path.endsWith('newOrderMargin'), isTrue);
      final lots = jsonDecode(r.body)['orderVolume'] as String;
      requests.add(lots);
      return http.Response(
          jsonEncode(
              {'success': true, 'data': lots == '1' ? '100.99' : '1.0099'}),
          200);
    }));
    final a = TradingAccount({
      'id': '42',
      'status': 'ENABLE',
      'currencyUnit': 'USD',
      'isSimulate': true,
      'money': '500',
      'margin': '0',
      'isolatedMargin': '0'
    });
    a.positions(Future.value([]));
    await tester.pumpWidget(MaterialApp(
        home: TradePage(
            repository: MarketRepository(api, account: a),
            symbol: row,
            accountId: '42',
            initialQuote: tick(),
            ticks: const Stream.empty())));
    await tester.pump(const Duration(seconds: 1));
    await tester.pumpAndSettle();
    expect(requests, ['0.01', '1']);
    expect(find.text('500.00 USD'), findsOneWidget);
    expect(find.text('1.00 USD'), findsOneWidget);
    expect(find.text('4.95 手'), findsOneWidget);
    await tester.tap(find.byTooltip('增加手数'));
    await tester.pump();
    expect(find.text('4.95 手'), findsNothing);
    await tester.pump(const Duration(seconds: 1));
    await tester.pumpAndSettle();
    expect(requests, ['0.01', '1', '0.02', '1']);
    await tester.pumpWidget(const SizedBox());
    api.close();
  });
  testWidgets('rapid favorites persist separately per account', (tester) async {
    FlutterSecureStorage.setMockInitialValues({});
    final api = VtsApiClient(
        client: MockClient((r) async => http.Response(
            jsonEncode({
              'success': true,
              'data': [
                row,
                {...row, 'symbol': 'GBPUSD'}
              ]
            }),
            200)));
    Future<void> open(String account) async {
      await tester.pumpWidget(MaterialApp(
          home: Scaffold(
              body: MarketsPage(
                  repository: MarketRepository(api),
                  api: api,
                  accountId: account,
                  userId: 'u'))));
      await tester.pumpAndSettle();
    }

    await open('A');
    await tester.tap(find.byTooltip('加入自选').first);
    await tester.tap(find.byTooltip('加入自选').last);
    await tester.pumpAndSettle();
    expect(find.byTooltip('移出自选'), findsNWidgets(2));
    await open('B');
    expect(find.byTooltip('移出自选'), findsNothing);
    await open('A');
    expect(find.byTooltip('移出自选'), findsNWidgets(2));
    await tester.pumpWidget(const SizedBox());
    api.close();
  });
}
