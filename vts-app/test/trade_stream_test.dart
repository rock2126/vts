import 'dart:async';
import 'dart:convert';
import 'dart:io';

import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:vts_app/features/markets/quote_stream.dart';

void main() {
  test(
      'trade subscription filters tenant, account and event without losing ticks',
      () async {
    const account = '9007199254740993';
    const tenant = VtsApiClient.tenantId;
    const symbol = '/$tenant/symbol/XAUUSD/7';
    final server = await HttpServer.bind(InternetAddress.loopbackIPv4, 0);
    addTearDown(() => server.close(force: true));
    final subscriptions = <String>[];
    final ready = Completer<WebSocket>();
    server.listen((request) async {
      final socket = await WebSocketTransformer.upgrade(request,
          protocolSelector: (_) => 'WebSocket');
      socket.listen((raw) {
        final frame = jsonDecode(raw as String);
        if (frame['header']['msgId'] == 'subscribe') {
          subscriptions.add(frame['body']['topic'] as String);
          if (subscriptions.length == 2) ready.complete(socket);
        }
      });
    });
    final stream = QuoteStream(
        websocketUrl: 'ws://127.0.0.1:${server.port}',
        userId: '1',
        token: 'fixture');
    addTearDown(stream.dispose);
    final trades = <String>[];
    final tick = stream.ticks.first;
    await stream.connect(symbol, accountId: account, onTrade: trades.add);
    final peer = await ready.future.timeout(const Duration(seconds: 5));
    expect(subscriptions, [symbol, '/$tenant/trade/$account']);
    void send(String type, {String id = account, String scope = tenant}) {
      peer.add(jsonEncode({
        'header': {'msgId': 'trade', 'tenantId': scope},
        'body': {'accountId': id, 'type': type}
      }));
    }

    peer.add('invalid');
    send('ACCOUNT', scope: 'another');
    send('TRADING', id: '9007199254740992');
    send('UNKNOWN');
    const valid = ['ACCOUNT', 'MARKET_ORDER', 'LIMIT_ORDER', 'TRADING'];
    for (final type in valid) {
      send(type);
    }
    peer.add(jsonEncode({
      'header': {'msgId': 'tick'},
      'body': '1,1.1000,0,1.1002,0,source,XAUUSD,7'
    }));
    expect((await tick.timeout(const Duration(seconds: 5))).symbol, 'XAUUSD');
    expect(trades, valid);
    await peer.close();
  });
}
