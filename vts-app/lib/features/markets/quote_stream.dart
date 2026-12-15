import 'dart:async';
import 'dart:convert';

import 'package:web_socket_channel/web_socket_channel.dart';

class QuoteTick {
  const QuoteTick(
      {required this.symbol,
      required this.group,
      required this.buy,
      required this.sell,
      this.source});

  final String symbol;
  final String group;
  final double buy;
  final double sell;
  final String? source;

  factory QuoteTick.fromMessage(dynamic message) {
    final body = message is Map ? message['body'] : null;
    if (body is Map && body['priceData'] is Map) {
      final data = Map<String, dynamic>.from(body['priceData'] as Map);
      return QuoteTick(
          symbol: '${body['symbol'] ?? ''}',
          group: '${body['accountGroupId'] ?? ''}',
          buy: double.parse('${data['buy']}'),
          sell: double.parse('${data['sell']}'),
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
  final _ticks = StreamController<QuoteTick>.broadcast();

  Stream<QuoteTick> get ticks => _ticks.stream;

  Future<void> connect(String topic) async {
    await close();
    final uri = Uri.parse(_url
        .replaceFirst('http://', 'ws://')
        .replaceFirst('https://', 'wss://'));
    final channel =
        WebSocketChannel.connect(uri, protocols: ['WebSocket', _token]);
    _channel = channel;
    await channel.ready;
    _send('subscribe', {'topic': topic, 'cancel': false});
    _heartbeat = Timer.periodic(
        const Duration(seconds: 15), (_) => _send('heartbeat', {}));
    _subscription = channel.stream.listen((message) {
      try {
        final decoded = jsonDecode('$message');
        if (decoded is Map && decoded['header']?['msgId'] == 'tick') {
          _ticks.add(QuoteTick.fromMessage(decoded));
        }
      } catch (_) {
        // Invalid upstream frames are ignored so one frame cannot terminate the stream.
      }
    }, onError: _ticks.addError);
  }

  void _send(String msgId, Map<String, dynamic> body) {
    _channel?.sink.add(jsonEncode({
      'header': {
        'tenantId': '000000',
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
    await _subscription?.cancel();
    _subscription = null;
    await _channel?.sink.close();
    _channel = null;
  }

  Future<void> dispose() async {
    await close();
    await _ticks.close();
  }
}
