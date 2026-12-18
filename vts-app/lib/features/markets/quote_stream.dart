import 'dart:async';
import 'dart:convert';

import 'package:web_socket_channel/web_socket_channel.dart';
import '../../core/network/vts_api_client.dart';

class QuoteTick {
  const QuoteTick(
      {required this.symbol,
      required this.group,
      required this.buy,
      required this.sell,
      this.timestamp,
      this.source});

  final String symbol;
  final String group;
  final double buy;
  final double sell;
  final String? source;
  final int? timestamp;

  factory QuoteTick.fromMessage(dynamic message) {
    final body = message is Map ? message['body'] : null;
    if (body is Map && body['priceData'] is Map) {
      final data = Map<String, dynamic>.from(body['priceData'] as Map);
      return QuoteTick(
          symbol: '${body['symbol'] ?? ''}',
          group: '${body['accountGroupId'] ?? ''}',
          buy: double.parse('${data['buy']}'),
          sell: double.parse('${data['sell']}'),
          timestamp: int.tryParse('${data['id']}'),
          source: data['source']?.toString());
    }
    final raw = body?.toString() ?? '';
    final parts = raw.split(',');
    if (parts.length < 8) throw const FormatException('invalid quote message');
    return QuoteTick(
        symbol: parts[6],
        group: parts[7],
        buy: double.parse(parts[1]),
        sell: double.parse(parts[3]),
        timestamp: int.tryParse(parts[0]),
        source: parts[5]);
  }
}

class QuoteStream {
  QuoteStream(
      {required String websocketUrl,
      required String userId,
      required String token})
      : _url = websocketUrl,
        _userId = userId,
        _token = token;

  final String _url;
  final String _userId;
  final String _token;
  WebSocketChannel? _channel;
  StreamSubscription<dynamic>? _subscription;
  Timer? _heartbeat;
  int _flow = 0;
  bool _disposed = false;
  final _ticks = StreamController<QuoteTick>.broadcast();

  Stream<QuoteTick> get ticks => _ticks.stream;

  Future<void> connect(String topic,
      {String? accountId, void Function(String)? onTrade}) async {
    await close();
    if (_disposed) return;
    final uri = Uri.parse(_url
        .replaceFirst('http://', 'ws://')
        .replaceFirst('https://', 'wss://'));
    final channel =
        WebSocketChannel.connect(uri, protocols: ['WebSocket', _token]);
    _channel = channel;
    await channel.ready.timeout(const Duration(seconds: 10));
    if (_channel != channel) return;
    _send('subscribe', {'topic': topic, 'cancel': false});
    // Separate subscription so an account permission failure cannot drop quotes.
    if (accountId != null && RegExp(r'^[0-9]+$').hasMatch(accountId)) {
      _send('subscribe', {
        'topic': '/${VtsApiClient.tenantId}/trade/$accountId',
        'cancel': false
      });
    }
    _heartbeat = Timer.periodic(
        const Duration(seconds: 15), (_) => _send('heartbeat', {}));
    _subscription = channel.stream.listen(
        (message) {
          try {
            if (_channel != channel) return;
            final decoded = jsonDecode('$message');
            if (decoded is Map && decoded['header']?['msgId'] == 'trade') {
              final header = decoded['header'] as Map;
              final body = decoded['body'];
              if (accountId != null &&
                  body is Map &&
                  '${body['accountId']}' == accountId &&
                  (header['tenantId'] == null ||
                      header['tenantId'] == VtsApiClient.tenantId) &&
                  const {'ACCOUNT', 'MARKET_ORDER', 'LIMIT_ORDER', 'TRADING'}
                      .contains(body['type'])) {
                onTrade?.call(body['type'] as String);
              }
              return;
            }
            if (decoded is Map &&
                const {'symbol', 'tick'}
                    .contains(decoded['header']?['msgId'])) {
              _ticks.add(QuoteTick.fromMessage(decoded));
            }
          } catch (_) {
            // Invalid upstream frames are ignored so one frame cannot terminate the stream.
          }
        },
        onError: _ticks.addError,
        onDone: () {
          if (_channel == channel && !_ticks.isClosed) _ticks.close();
        });
  }

  void _send(String msgId, Map<String, dynamic> body) {
    _channel?.sink.add(jsonEncode({
      'header': {
        'tenantId': VtsApiClient.tenantId,
        'userId': _userId,
        'msgId': msgId,
        'flowId': ++_flow
      },
      'body': body
    }));
  }

  Future<void> close() async {
    _heartbeat?.cancel();
    _heartbeat = null;
    final subscription = _subscription;
    final channel = _channel;
    _subscription = null;
    _channel = null;
    await subscription?.cancel();
    await channel?.sink.close();
  }

  Future<void> dispose() async {
    _disposed = true;
    await close();
    await _ticks.close();
  }
}
