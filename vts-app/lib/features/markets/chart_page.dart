import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

class ChartPage extends StatefulWidget {
  const ChartPage({required this.api, required this.symbol, super.key});

  final VtsApiClient api;
  final String symbol;

  @override
  State<ChartPage> createState() => _ChartPageState();
}

class _ChartPageState extends State<ChartPage> {
  var _resolution = '1';
  late Future<List<_Bar>> _future = _load();

  Future<List<_Bar>> _load() async {
    final data = await widget.api
        .getJson('/api/trade-market/marketApi/kline/symbol/klineList', query: {
      'symbol': widget.symbol,
      'resolution': _resolution,
      'size': 100,
      'end': DateTime.now().millisecondsSinceEpoch ~/ 1000
    });
    final rows = data['data'] ?? data['value'] ?? data['records'];
    if (rows is! List) return const [];
    return rows
        .whereType<Map>()
        .map(_Bar.fromJson)
        .where((bar) => bar.close > 0)
        .toList();
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: Text('${widget.symbol} K线')),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: '1', label: Text('1m')),
                ButtonSegment(value: '5', label: Text('5m')),
                ButtonSegment(value: '15', label: Text('15m')),
                ButtonSegment(value: '60', label: Text('1h')),
                ButtonSegment(value: 'D', label: Text('日'))
              ],
              selected: {
                _resolution
              },
              onSelectionChanged: (value) => setState(() {
                    _resolution = value.first;
                    _future = _load();
                  })),
          const SizedBox(height: 16),
          FutureBuilder<List<_Bar>>(
            future: _future,
            builder: (context, snapshot) {
              if (snapshot.connectionState == ConnectionState.waiting) {
                return const Center(child: CircularProgressIndicator());
              }
              if (snapshot.hasError) return Text('K线加载失败：${snapshot.error}');
              final bars = snapshot.data ?? const [];
              if (bars.isEmpty) return const Text('暂无K线数据');
              return SizedBox(
                  height: 320,
                  child: CustomPaint(
                      painter:
                          _CandlePainter(bars, Theme.of(context).colorScheme)));
            },
          ),
        ]),
      );
}

class _Bar {
  const _Bar(
      {required this.open,
      required this.high,
      required this.low,
      required this.close});

  factory _Bar.fromJson(Map<dynamic, dynamic> json) => _Bar(
      open: _number(json['open']),
      high: _number(json['high']),
      low: _number(json['low']),
      close: _number(json['close']));

  final double open;
  final double high;
  final double low;
  final double close;
}

double _number(dynamic value) =>
    value is num ? value.toDouble() : double.tryParse('$value') ?? 0;

class _CandlePainter extends CustomPainter {
  _CandlePainter(this.bars, this.colors);

  final List<_Bar> bars;
  final ColorScheme colors;

  @override
  void paint(Canvas canvas, Size size) {
    final min = bars.map((bar) => bar.low).reduce((a, b) => a < b ? a : b);
    final max = bars.map((bar) => bar.high).reduce((a, b) => a > b ? a : b);
    final double range = (max - min).abs() < 1e-12 ? 1.0 : max - min;
    final width = size.width / bars.length;
    final wick = Paint()..strokeWidth = 1;
    for (var index = 0; index < bars.length; index++) {
      final bar = bars[index];
      final x = width * index + width / 2;
      double y(value) => size.height - ((value - min) / range) * size.height;
      final rising = bar.close >= bar.open;
      final color = rising ? colors.primary : colors.error;
      wick.color = color;
      canvas.drawLine(Offset(x, y(bar.high)), Offset(x, y(bar.low)), wick);
      final body = Paint()..color = color;
      final top = y(rising ? bar.close : bar.open);
      final bottom = y(rising ? bar.open : bar.close);
      canvas.drawRect(
          Rect.fromLTRB(x - width * .32, top, x + width * .32,
              bottom.clamp(top + 1, size.height).toDouble()),
          body);
    }
  }

  @override
  bool shouldRepaint(covariant _CandlePainter oldDelegate) =>
      oldDelegate.bars != bars || oldDelegate.colors != colors;
}
