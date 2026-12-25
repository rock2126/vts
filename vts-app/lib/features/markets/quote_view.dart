import 'package:flutter/material.dart';

import '../../core/theme/app_theme.dart';
import 'instrument_icon.dart';
import 'market_book.dart';
import 'market_session.dart';
import 'quote_stream.dart';

export 'market_book.dart' show CustomerPrices, digitsOf;

const downColor = Color(0xffc53140);
const upColor = AppTheme.blue;
const prices = AppTheme.figures;

String percentText(double? value) =>
    value == null ? '—' : "${value > 0 ? '+' : ''}${value.toStringAsFixed(2)}%";
Color changeColor(BuildContext context, double? value) =>
    value == null || value == 0
        ? context.muted
        : value > 0
            ? context.gain
            : context.loss;

/// Indexed tabs keep scroll and search state. Do not repaint their rows
/// while a different tab, ticket or chart covers the quotes.
class QuoteFrame extends StatelessWidget {
  const QuoteFrame(
      {required this.listenable, required this.builder, super.key});
  final Listenable listenable;
  final TransitionBuilder builder;

  static final _idle = Listenable.merge(const []);
  @override
  Widget build(BuildContext context) {
    final visible = TickerMode.valuesOf(context).enabled &&
        ModalRoute.isCurrentOf(context) != false;
    return ListenableBuilder(
        listenable: visible ? listenable : _idle, builder: builder);
  }
}

class TwoWayPrice extends StatelessWidget {
  const TwoWayPrice(
      {required this.quote,
      required this.digits,
      required this.select,
      this.side,
      this.disabledLabel,
      this.canBuy = true,
      this.canSell = true,
      this.last,
      super.key});
  final QuoteTick? quote;
  final ClosingPair? last;
  final int digits;
  final String? side, disabledLabel;
  final bool canBuy, canSell;
  final ValueChanged<String> select;
  @override
  Widget build(BuildContext context) {
    final q = quote;
    final live = last == null && q?.live == true && disabledLabel == null;
    Widget action(bool isBuy) {
      final direction = isBuy ? 'BUY' : 'SELL';
      final selected = side == null || side == direction;
      final permitted = isBuy ? canBuy : canSell;
      final color = isBuy ? upColor : downColor;
      final value =
          live ? (isBuy ? q!.ask : q!.bid) : (isBuy ? last?.ask : last?.bid);
      return Expanded(
          child: FilledButton(
              style: FilledButton.styleFrom(
                  animationDuration: Duration.zero,
                  backgroundColor: selected ? color : color.withAlpha(24),
                  disabledForegroundColor: context.muted,
                  disabledBackgroundColor: context.strip,
                  foregroundColor: selected
                      ? Colors.white
                      : isBuy
                          ? context.gain
                          : context.loss,
                  padding:
                      const EdgeInsets.symmetric(vertical: 8, horizontal: 6)),
              onPressed: live && permitted ? () => select(direction) : null,
              child: Column(mainAxisSize: MainAxisSize.min, children: [
                FittedBox(
                    fit: BoxFit.scaleDown,
                    child: Text(isBuy ? '买入 · Ask' : '卖出 · Bid',
                        style: const TextStyle(fontSize: 12))),
                FittedBox(
                    fit: BoxFit.scaleDown,
                    child: Text(value?.toStringAsFixed(digits) ?? '—',
                        style: prices.copyWith(fontSize: 21)))
              ])));
    }

    return Row(children: [
      action(false),
      Flexible(
          flex: 0,
          child: Container(
              constraints: BoxConstraints(
                  maxWidth: MediaQuery.sizeOf(context).width * .28),
              padding: const EdgeInsets.symmetric(horizontal: 10),
              child: Column(children: [
                FittedBox(
                    fit: BoxFit.scaleDown,
                    child: Text(
                        live
                            ? '点差'
                            : disabledLabel ?? (q == null ? '等待报价' : '报价过期'),
                        style: TextStyle(color: context.muted, fontSize: 12))),
                FittedBox(
                    fit: BoxFit.scaleDown,
                    child: Text(
                        live
                            ? q!.spread(digits)
                            : last == null
                                ? '—'
                                : clockText(DateTime.fromMillisecondsSinceEpoch(
                                    last!.time)),
                        style:
                            prices.copyWith(fontSize: 13, color: context.ink)))
              ]))),
      action(true)
    ]);
  }
}

class QuoteColumns extends StatelessWidget {
  const QuoteColumns({super.key});
  @override
  Widget build(BuildContext context) => ColoredBox(
      color: context.strip,
      child: Padding(
          padding: const EdgeInsets.fromLTRB(42, 7, 12, 7),
          child: DefaultTextStyle(
              style: TextStyle(fontSize: 12, color: context.muted),
              child: const Row(children: [
                Expanded(flex: 36, child: Text('品种')),
                Expanded(
                    flex: 32,
                    child: Text('卖出 Bid', textAlign: TextAlign.right)),
                Expanded(
                    flex: 32, child: Text('买入 Ask', textAlign: TextAlign.right))
              ]))));
}

class MarketRow extends StatelessWidget {
  const MarketRow(
      {required this.price,
      required this.starred,
      required this.toggle,
      required this.open,
      required this.details,
      required this.order,
      required this.detailed,
      super.key});
  final MarketPrice price;
  final bool starred, detailed;
  final VoidCallback toggle, open, details;
  final ValueChanged<String> order;

  @override
  Widget build(BuildContext context) {
    final row = price.row;
    final digits = digitsOf(row);
    final name = '${row['symbol']}';
    final reference = price.reference;
    final time = price.time ?? reference?.time;
    final change = price.change;
    final state = price.session;
    final active = price.executable;
    final caption = TextStyle(
        fontSize: 11.5,
        color: context.muted,
        fontFeatures: prices.fontFeatures);
    Widget value(bool buy) {
      final amount =
          buy ? price.ask ?? reference?.ask : price.bid ?? reference?.bid;
      final extreme = price.daily(buy ? 'high' : 'low');
      final text = amount?.toStringAsFixed(digits) ?? '—';
      final side = buy ? 'BUY' : 'SELL';
      final action = price.canOrder(side) ? () => order(side) : null;
      return Expanded(
          flex: 32,
          child: Semantics(
              button: action != null,
              hint: action != null ? '${buy ? "买入" : "卖出"} $name，填写订单' : null,
              child: InkWell(
                  onTap: action,
                  onLongPress: details,
                  child: Container(
                      constraints: const BoxConstraints(minHeight: 48),
                      alignment: Alignment.centerRight,
                      padding: const EdgeInsets.only(left: 6),
                      child: Column(
                          mainAxisSize: MainAxisSize.min,
                          crossAxisAlignment: CrossAxisAlignment.end,
                          children: [
                            FittedBox(
                                fit: BoxFit.scaleDown,
                                child: Text(text,
                                    style: prices.copyWith(
                                        fontSize: 20,
                                        fontWeight: FontWeight.w500,
                                        color: action == null
                                            ? context.muted
                                            : buy
                                                ? context.gain
                                                : context.loss))),
                            if (detailed) ...[
                              const SizedBox(height: 3),
                              FittedBox(
                                  fit: BoxFit.scaleDown,
                                  child: Text(
                                      "${buy ? '高' : '低'}  ${extreme?.toStringAsFixed(digits) ?? '—'}",
                                      style: caption)),
                            ]
                          ])))));
    }

    final detailsLine = [
      if (time != null)
        state.closed || reference != null
            ? localStamp(DateTime.fromMillisecondsSinceEpoch(time))
            : clockText(DateTime.fromMillisecondsSinceEpoch(time),
                seconds: true),
      if (price.bid != null) '点差 ${price.spread}',
      if (reference != null) '仅供参考',
      if (time == null && !state.closed) '点差 —'
    ].join('  ·  ');
    return InkWell(
        onTap: open,
        onLongPress: details,
        child: Padding(
            padding:
                EdgeInsets.fromLTRB(0, detailed ? 5 : 3, 12, detailed ? 6 : 3),
            child: Column(children: [
              Row(children: [
                SizedBox(
                    width: 42,
                    child: IconButton(
                        tooltip: starred ? '移出自选' : '加入自选',
                        onPressed: toggle,
                        padding: EdgeInsets.zero,
                        icon: Icon(
                            starred
                                ? Icons.star_rounded
                                : Icons.star_outline_rounded,
                            color: starred
                                ? const Color(0xffdc9b18)
                                : context.muted.withAlpha(165),
                            size: 21))),
                Expanded(
                    flex: 36,
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          FittedBox(
                              fit: BoxFit.scaleDown,
                              child: Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    InstrumentIcon(name, size: 19),
                                    const SizedBox(width: 5),
                                    Text(name,
                                        style: prices.copyWith(
                                            fontSize: 16, color: context.ink))
                                  ])),
                          const SizedBox(height: 3),
                          FittedBox(
                              fit: BoxFit.scaleDown,
                              child: Row(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                                    if (state.closed) ...[
                                      Icon(Icons.schedule,
                                          size: 13, color: context.muted),
                                      const SizedBox(width: 3)
                                    ],
                                    Text(
                                        active
                                            ? percentText(change)
                                            : price.label,
                                        style: caption.copyWith(
                                            fontSize: 12,
                                            color: active
                                                ? changeColor(context, change)
                                                : context.muted)),
                                    if (state.closed && change != null) ...[
                                      const SizedBox(width: 5),
                                      Text(percentText(change),
                                          style: caption.copyWith(
                                              color:
                                                  changeColor(context, change)))
                                    ]
                                  ]))
                        ])),
                value(false),
                value(true)
              ]),
              if (detailed)
                Padding(
                    padding: const EdgeInsets.only(left: 42, top: 3),
                    child: Row(children: [
                      Expanded(
                          child: Align(
                              alignment: Alignment.centerLeft,
                              child: FittedBox(
                                  fit: BoxFit.scaleDown,
                                  child: Text(
                                      detailsLine.isEmpty
                                          ? price.close == null
                                              ? '暂无收盘报价'
                                              : '收盘 ${price.close!.toStringAsFixed(digits)}'
                                          : state.closed || reference != null
                                              ? '末笔 $detailsLine'
                                              : detailsLine,
                                      style: caption)))),
                      if (state.closed &&
                          price.close != null &&
                          price.last != null)
                        Text('收盘 ${price.close!.toStringAsFixed(digits)}',
                            style: caption)
                    ]))
            ])));
  }
}
