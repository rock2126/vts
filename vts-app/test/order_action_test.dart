import 'dart:async';
import 'dart:convert';
import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/features/portfolio/order_action_page.dart';

void main() {
  const orderId = '9007199254740993';
  const accountId = '9007199254740995';
  late List<http.Request> requests;

  Future<void> show(WidgetTester tester,
      {String kind = '挂单', String owner = accountId, String? response}) async {
    requests = [];
    final api = VtsApiClient(client: MockClient((request) async {
      requests.add(request);
      if (response == null) throw TimeoutException('timeout');
      return http.Response(response, 200);
    }));
    addTearDown(api.close);
    await tester.pumpWidget(MaterialApp(
        home:
            OrderActionPage(api: api, accountId: accountId, kind: kind, order: {
      'id': orderId,
      'tradeAccountId': owner,
      'symbol': 'XAUUSD',
      'buySell': 'BUY',
      'orderVolume': '0.01',
    })));
  }

  testWidgets('cancel sends the exact query id once and locks on timeout',
      (tester) async {
    await show(tester);
    await tester.tap(find.text('确认撤单'));
    await tester.pumpAndSettle();
    final request = requests.single;
    expect(request.method, 'POST');
    expect(request.url.path, '/api/trade-core/coreApi/orders/orderCancel');
    expect(request.url.queryParameters, {'id': orderId});
    expect(jsonDecode(request.body), isEmpty);
    expect(find.textContaining('操作结果未确认'), findsOneWidget);
    expect(tester.widget<FilledButton>(find.byType(FilledButton)).onPressed,
        isNull);
  });

  testWidgets('rejects a foreign order without sending a request',
      (tester) async {
    await show(tester, owner: '9007199254740994');
    await tester.tap(find.text('确认撤单'));
    await tester.pump();
    expect(find.textContaining('不匹配'), findsOneWidget);
    expect(requests, isEmpty);
  });

  testWidgets('close validates decimal lots and requires a finished response',
      (tester) async {
    await show(tester,
        kind: '持仓',
        response: '{"success":true,"data":{"id":"3","status":"ENTRUST"}}');
    for (final invalid in ['NaN', '0', '0.0100000001', '-0.01']) {
      await tester.enterText(find.byType(TextField), invalid);
      await tester.tap(find.text('确认平仓'));
      await tester.pump();
      expect(requests, isEmpty);
    }
    await tester.enterText(find.byType(TextField), '0.01');
    await tester.tap(find.text('确认平仓'));
    await tester.pumpAndSettle();
    expect(jsonDecode(requests.single.body), {
      'executeOrderId': orderId,
      'tradeAccountId': accountId,
      'symbol': 'XAUUSD',
      'buySell': 'SELL',
      'type': 'MARKET_ORDER',
      'orderVolume': '0.01'
    });
    expect(find.textContaining('操作结果未确认'), findsOneWidget);
  });
}
