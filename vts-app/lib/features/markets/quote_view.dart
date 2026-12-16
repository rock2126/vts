import 'package:flutter/material.dart';
import 'quote_stream.dart';

const downColor = Color(0xffbd354d);
const upColor = Color(0xff007c65);
const ink = Color(0xff192535);
const muted = Color(0xff617082);
const prices = TextStyle(
    fontFeatures: [FontFeature.tabularFigures()], fontWeight: FontWeight.w600);

int digitsOf(Map row) =>
    (int.tryParse('${row['symbolDecimal']}') ?? 2).clamp(0, 10);

extension CustomerPrices on QuoteTick {
  // Match vts-client getCurrentQuote. Feed fields use the dealer's side.
  double get bid => buy;
  double get ask => sell;
  bool fresh(int now) {
    if (timestamp == null || timestamp! <= 0) return false;
    final age = now - timestamp!;
    return bid.isFinite &&
        ask.isFinite &&
        bid > 0 &&
        ask >= bid &&
        age >= -5000 &&
        age <= 15000;
  }

  bool get live => fresh(DateTime.now().millisecondsSinceEpoch);
  String spread(int digits) => (double.parse(ask.toStringAsFixed(digits)) -
          double.parse(bid.toStringAsFixed(digits)))
      .toStringAsFixed(digits);
}

class TwoWayPrice extends StatelessWidget {
  const TwoWayPrice(
      {required this.quote,
      required this.digits,
      required this.select,
      this.side,
      super.key});
  final QuoteTick? quote;
  final int digits;
  final String? side;
  final ValueChanged<String> select;
  @override
  Widget build(BuildContext context) {
    final q = quote;
    final live = q?.live ?? false;
    Widget action(bool isBuy) {
      final direction = isBuy ? 'BUY' : 'SELL';
      final selected = side == null || side == direction;
      final color = isBuy ? upColor : downColor;
      final value = isBuy ? q?.ask : q?.bid;
      return Expanded(
          child: FilledButton(
              style: FilledButton.styleFrom(
                  backgroundColor: selected ? color : color.withAlpha(20),
                  foregroundColor: selected ? Colors.white : color,
                  shape: RoundedRectangleBorder(
                      borderRadius: BorderRadius.circular(10)),
                  padding:
                      const EdgeInsets.symmetric(vertical: 9, horizontal: 6)),
              onPressed: live ? () => select(direction) : null,
              child: Column(mainAxisSize: MainAxisSize.min, children: [
                Text(isBuy ? '买入 · Ask' : '卖出 · Bid',
                    style: const TextStyle(fontSize: 12)),
                FittedBox(
                    child: Text(live ? value!.toStringAsFixed(digits) : '—',
                        style: prices.copyWith(fontSize: 20)))
              ])));
    }

    return Row(children: [
      action(false),
      Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12),
          child: Column(children: [
            Text(
                live
                    ? '点差'
                    : q == null
                        ? '等待报价'
                        : '报价过期',
                style: const TextStyle(color: muted, fontSize: 11)),
            Text(live ? q!.spread(digits) : '—',
                style: prices.copyWith(fontSize: 12, color: ink))
          ])),
      action(true)
    ]);
  }
}

class MarketRow extends StatelessWidget {
  const MarketRow(
      {required this.row,
      required this.quote,
      required this.starred,
      required this.toggle,
      required this.open,
      required this.details,
      super.key});
  final Map<String, dynamic> row;
  final QuoteTick? quote;
  final bool starred;
  final VoidCallback toggle, open, details;
  @override
  Widget build(BuildContext context) {
    final q = quote;
    final live = q?.live ?? false;
    final digits = digitsOf(row);
    final opening = double.tryParse('${row['symbolNewTicker']?['open']}') ?? 0;
    final change = live && opening > 0 ? (q!.bid / opening - 1) * 100 : null;
    final name = '${row['symbol']}';
    Widget price(double? value, Color color) => Expanded(
        flex: 26,
        child: Container(
            margin: const EdgeInsets.symmetric(horizontal: 3),
            alignment: Alignment.center,
            padding: const EdgeInsets.symmetric(vertical: 11, horizontal: 3),
            decoration: BoxDecoration(
                color: live ? color.withAlpha(17) : const Color(0xfff4f5f7),
                borderRadius: BorderRadius.circular(6)),
            child: FittedBox(
                fit: BoxFit.scaleDown,
                child: Text(live ? value!.toStringAsFixed(digits) : '—',
                    style: prices.copyWith(
                        fontSize: 15, color: live ? color : muted)))));
    return InkWell(
        onTap: open,
        onLongPress: details,
        child: Padding(
            padding: const EdgeInsets.fromLTRB(0, 10, 12, 10),
            child: Row(children: [
              IconButton(
                  tooltip: starred ? '移出自选' : '加入自选',
                  onPressed: toggle,
                  icon: Icon(
                      starred ? Icons.star_rounded : Icons.star_outline_rounded,
                      color: starred
                          ? const Color(0xffb78117)
                          : const Color(0xff9da8b5),
                      size: 21)),
              Expanded(
                  flex: 32,
                  child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(name,
                            style: prices.copyWith(fontSize: 15, color: ink),
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis),
                        const SizedBox(height: 3),
                        Text(
                            !live
                                ? (q == null ? '等待报价' : '报价过期')
                                : change == null
                                    ? '—'
                                    : '${change > 0 ? '+' : ''}${change.toStringAsFixed(2)}%',
                            style: prices.copyWith(
                                fontSize: 12,
                                color: change == null || change == 0
                                    ? muted
                                    : change > 0
                                        ? upColor
                                        : downColor))
                      ])),
              price(q?.bid, downColor),
              Expanded(
                  flex: 16,
                  child: FittedBox(
                      fit: BoxFit.scaleDown,
                      child: Text(live ? q!.spread(digits) : '—',
                          style: prices.copyWith(color: muted, fontSize: 11)))),
              price(q?.ask, upColor)
            ])));
  }
}
