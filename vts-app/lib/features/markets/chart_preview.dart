import 'dart:math' as math;

import 'package:flutter/material.dart';

import '../../core/theme/app_theme.dart';
import 'quote_view.dart';

typedef PreviewBar = ({
  int time,
  double open,
  double high,
  double low,
  double close
});

/// The backend sends newest first. Reject invalid rows instead of filling
/// holes with inferred prices. The embedded datafeed receives the raw page.
List<PreviewBar> previewBars(List rows) {
  final bars = <PreviewBar>[];
  for (final row in rows.take(80)) {
    if (row is! String) return [];
    final values = row.split(',');
    if (values.length != 6) return [];
    final time = int.tryParse(values.first);
    final chartTime = int.tryParse(values.last);
    final o = double.tryParse(values[1]),
        h = double.tryParse(values[2]),
        l = double.tryParse(values[3]),
        c = double.tryParse(values[4]);
    if (time == null ||
        time <= 0 ||
        chartTime == null ||
        chartTime <= 0 ||
        o == null ||
        h == null ||
        l == null ||
        c == null ||
        ![o, h, l, c].every((v) => v.isFinite && v > 0) ||
        h < math.max(o, c) ||
        l > math.min(o, c) ||
        (bars.isNotEmpty && time >= bars.last.time)) {
      return [];
    }
    bars.add((time: time, open: o, high: h, low: l, close: c));
  }
  return bars.reversed.toList();
}

class ChartPreview extends StatelessWidget {
  const ChartPreview(
      {required this.bars,
      required this.digits,
      required this.symbol,
      required this.period,
      super.key});
  final List<PreviewBar> bars;
  final int digits;
  final String symbol, period;
  @override
  Widget build(BuildContext context) => ColoredBox(
      color: context.panel,
      child: Stack(children: [
        if (bars.isNotEmpty)
          Positioned.fill(
              child: RepaintBoundary(
                  child: CustomPaint(
                      painter: _PreviewPainter(bars, digits, context.gain,
                          context.loss, context.muted, context.line)))),
        Positioned(
            top: 10,
            left: 12,
            child: Text('$symbol · $period',
                style: prices.copyWith(color: context.muted, fontSize: 13))),
        if (bars.isEmpty)
          Center(
              child: Text('正在获取 K 线…',
                  style: TextStyle(fontSize: 13, color: context.muted))),
        if (bars.isNotEmpty)
          Positioned(
              bottom: 9,
              left: 12,
              child: Text('历史快照 · 正在连接互动图表',
                  style: TextStyle(fontSize: 11, color: context.muted))),
        const Positioned(
            left: 0,
            right: 0,
            bottom: 0,
            child: LinearProgressIndicator(minHeight: 2))
      ]));
}

class _PreviewPainter extends CustomPainter {
  _PreviewPainter(
      this.bars, this.digits, this.gain, this.loss, this.muted, this.grid);
  final List<PreviewBar> bars;
  final int digits;
  final Color gain, loss, muted, grid;
  @override
  void paint(Canvas canvas, Size size) {
    final width = size.width - 85;
    final height = size.height - 80;
    if (width < 50 || height < 50 || bars.isEmpty) return;
    final count = math.min(bars.length, (width / 6).floor());
    final list = bars.skip(bars.length - count);
    final high = list.map((r) => r.high).reduce(math.max);
    final low = list.map((r) => r.low).reduce(math.min);
    final scale = high == low ? 0 : height / (high - low);
    double y(double price) =>
        scale == 0 ? 40 + height / 2 : 40 + (high - price) * scale;
    final pen = Paint()
      ..strokeWidth = .7
      ..color = grid;
    final levels = height < 140 ? 1 : 4;
    for (int i = 0; i <= levels; i++) {
      final level = high - (high - low) * i / levels;
      final yy = y(level);
      canvas.drawLine(Offset(0, yy), Offset(width + 12, yy), pen);
      final text = TextPainter(
          text: TextSpan(
              text: level.toStringAsFixed(digits),
              style: prices.copyWith(color: muted, fontSize: 10)),
          textDirection: TextDirection.ltr,
          maxLines: 1)
        ..layout(maxWidth: 76);
      text.paint(canvas, Offset(size.width - text.width - 4, yy - 6));
      if (low == high) break;
    }
    final step = width / count;
    for (final (i, r) in list.indexed) {
      final x = 6 + step * (i + .5);
      pen
        ..color = r.open <= r.close ? gain : loss
        ..strokeWidth = 1;
      canvas.drawLine(Offset(x, y(r.high)), Offset(x, y(r.low)), pen);
      final top = y(math.max(r.open, r.close));
      final bottom = y(math.min(r.open, r.close));
      canvas.drawRect(
          Rect.fromLTWH(
              x - step * .34, top, step * .68, math.max(1, bottom - top)),
          pen);
    }
  }

  @override
  bool shouldRepaint(_PreviewPainter old) =>
      old.bars != bars || old.digits != digits || old.grid != grid;
}
