import 'dart:async';
import 'package:flutter/material.dart';
import 'market_repository.dart';
import 'order_draft.dart';
import 'quote_stream.dart';
import 'quote_view.dart';

class TradePage extends StatefulWidget {
  const TradePage(
      {required this.repository,
      required this.symbol,
      required this.accountId,
      required this.ticks,
      this.initialQuote,
      this.side = 'BUY',
      super.key});
  final MarketRepository repository;
  final Map<String, dynamic> symbol;
  final String accountId, side;
  final Stream<QuoteTick> ticks;
  final QuoteTick? initialQuote;

  @override
  State<TradePage> createState() => _TradePageState();
}

class _TradePageState extends State<TradePage> {
  late final _volume = TextEditingController(
      text: '${widget.symbol['symbolConf']?['minTrade'] ?? ''}');
  final _entry = TextEditingController(),
      _stop = TextEditingController(),
      _target = TextEditingController();
  late final StreamSubscription<QuoteTick> _sub;
  late final Timer _clock;
  late QuoteTick? _quote = widget.initialQuote;
  late String _side = widget.side;
  EntryKind _kind = EntryKind.market;
  String? _error;
  bool _busy = false;
  bool _unknown = false;

  @override
  void initState() {
    super.initState();
    _sub = widget.ticks.listen((tick) {
      if (mounted &&
          tick.symbol == widget.symbol['symbol'] &&
          tick.group == '${widget.symbol['accountGroupId']}' &&
          (tick.timestamp ?? 0) >= (_quote?.timestamp ?? 0)) {
        setState(() => _quote = tick);
      }
    });
    _clock = Timer.periodic(const Duration(seconds: 1), (_) {
      if (mounted && _quote?.live != true) setState(() {});
    });
  }

  @override
  void dispose() {
    _sub.cancel();
    _clock.cancel();
    for (final field in [_volume, _entry, _stop, _target]) {
      field.dispose();
    }
    super.dispose();
  }

  Future<void> _review() async {
    if (_busy || _unknown) return;
    FocusScope.of(context).unfocus();
    final draft = OrderDraft(
        account: widget.accountId,
        instrument: widget.symbol,
        buy: _side == 'BUY',
        kind: _kind,
        lots: _volume.text.trim(),
        entry: _entry.text.trim(),
        stop: _stop.text.trim(),
        target: _target.text.trim());
    setState(() {
      _busy = true;
      _error = null;
    });
    bool sending = false;
    try {
      draft.validate(_quote);
      final payload = draft.payload;
      final margin = await widget.repository.estimateMargin(payload);
      if (!mounted) return;
      draft.validate(_quote);
      final reference = (draft.buy ? _quote!.ask : _quote!.bid)
          .toStringAsFixed(digitsOf(widget.symbol));
      final validUntil = DateTime.now().add(const Duration(seconds: 15));
      final confirmed = await showModalBottomSheet<bool>(
          context: context,
          isScrollControlled: true,
          useSafeArea: true,
          showDragHandle: true,
          builder: (ctx) => SafeArea(
              child: SingleChildScrollView(
                  padding: const EdgeInsets.fromLTRB(20, 0, 20, 20),
                  child: Column(
                      mainAxisSize: MainAxisSize.min,
                      crossAxisAlignment: CrossAxisAlignment.stretch,
                      children: [
                        Text('${widget.symbol['symbol']}  ·  ${draft.label}',
                            style: Theme.of(context).textTheme.titleLarge),
                        const SizedBox(height: 16),
                        for (final item in {
                          '交易账户': widget.accountId.length > 4
                              ? '•••• ${widget.accountId.substring(widget.accountId.length - 4)}'
                              : widget.accountId,
                          '手数': draft.lots,
                          '参考价': reference,
                          if (_kind != EntryKind.market) '挂单价': draft.entry,
                          '止损': draft.stop.isEmpty ? '未设置' : draft.stop,
                          '止盈': draft.target.isEmpty ? '未设置' : draft.target,
                          '保证金模式': '全仓',
                          '预估保证金变化': margin,
                        }.entries)
                          Padding(
                              padding: const EdgeInsets.symmetric(vertical: 7),
                              child: Row(children: [
                                Text(item.key,
                                    style: const TextStyle(color: muted)),
                                const Spacer(),
                                Text(item.value, style: prices)
                              ])),
                        const Divider(),
                        const Text('实际成交价和保证金可能变化。杠杆会放大亏损，止损可能滑点。'),
                        const SizedBox(height: 14),
                        StreamBuilder<int>(
                            stream: Stream.periodic(
                                const Duration(seconds: 1), (i) => i),
                            builder: (_, snapshot) {
                              final allowed =
                                  DateTime.now().isBefore(validUntil) &&
                                      _quote?.live == true;
                              return FilledButton(
                                  onPressed: () => Navigator.pop(ctx, allowed),
                                  child: Text(allowed
                                      ? '确认提交${draft.label}单'
                                      : '预览已过期，返回刷新'));
                            }),
                        TextButton(
                            onPressed: () => Navigator.pop(ctx, false),
                            child: const Text('返回修改'))
                      ]))));
      if (!mounted || confirmed != true) return;
      if (!DateTime.now().isBefore(validUntil)) {
        throw const FormatException('预览已过期，请重新核对报价和保证金');
      }
      draft.validate(_quote);
      sending = true;
      final result = await widget.repository.createMarketOrder(payload);
      if (!mounted) return;
      if (result['id'] == null) throw StateError('unconfirmed');
      final msg = switch (result['status']) {
        'FINISH' => '订单已完成',
        'ENTRUST' => '已提交委托',
        'FAIL' => '订单失败',
        'CANCEL' => '订单已取消',
        _ => '订单已受理，请核对交易记录'
      };
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(msg)));
      Navigator.pop(context);
    } catch (error) {
      if (mounted) {
        setState(() {
          _unknown = sending;
          _error = sending
              ? '提交结果未确认，请先到交易记录核对，避免重复下单。'
              : error is FormatException
                  ? error.message
                  : '无法获取保证金预估，尚未提交订单。请稍后重试。';
        });
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  Widget _field(TextEditingController c, String label,
          {String? helper}) =>
      Padding(
          padding: const EdgeInsets.only(bottom: 16),
          child: TextField(
              controller: c,
              style: prices,
              decoration: InputDecoration(
                  labelText: label, helperText: helper, helperMaxLines: 2),
              keyboardType:
                  const TextInputType.numberWithOptions(decimal: true)));
  @override
  Widget build(BuildContext context) {
    final conf = widget.symbol['symbolConf'];
    return PopScope(
        canPop: !_busy,
        child: Scaffold(
            backgroundColor: Colors.white,
            appBar: AppBar(
                backgroundColor: Colors.white,
                title: Text('${widget.symbol['symbol']} · 订单')),
            body: SafeArea(
                child: AbsorbPointer(
                    absorbing: _busy || _unknown,
                    child:
                        ListView(padding: const EdgeInsets.all(16), children: [
                      TwoWayPrice(
                          quote: _quote,
                          digits: digitsOf(widget.symbol),
                          side: _side,
                          select: (side) => setState(() {
                                _side = side;
                                _error = null;
                              })),
                      const SizedBox(height: 20),
                      SegmentedButton<EntryKind>(
                          showSelectedIcon: false,
                          segments: [
                            for (final k in EntryKind.values)
                              ButtonSegment(value: k, label: Text(k.label))
                          ],
                          selected: {_kind},
                          onSelectionChanged: (v) => setState(() {
                                _kind = v.single;
                                _error = null;
                              })),
                      const SizedBox(height: 22),
                      _field(_volume, '交易手数',
                          helper:
                              '最小 ${conf?['minTrade'] ?? '—'}  ·  步长 ${conf?['tradeStep'] ?? '—'}  ·  最大 ${conf?['maxTrade'] ?? '—'}'),
                      if (_kind != EntryKind.market) _field(_entry, '挂单价'),
                      Row(children: [
                        Expanded(child: _field(_stop, '止损（可选）')),
                        const SizedBox(width: 12),
                        Expanded(child: _field(_target, '止盈（可选）'))
                      ]),
                      const Text('全仓保证金 · 预览时将查询保证金变化',
                          style: TextStyle(color: muted)),
                      const SizedBox(height: 16),
                      if (_error != null)
                        Padding(
                            padding: const EdgeInsets.only(bottom: 12),
                            child: Text(_error!,
                                style: const TextStyle(color: downColor))),
                      FilledButton(
                          style: FilledButton.styleFrom(
                              backgroundColor:
                                  _side == 'BUY' ? upColor : downColor,
                              minimumSize: const Size.fromHeight(50)),
                          onPressed: _busy || _unknown || _quote?.live != true
                              ? null
                              : _review,
                          child: Text(_busy
                              ? '处理中…'
                              : '预览${_kind.label}${_side == 'BUY' ? '买入' : '卖出'}单'))
                    ])))));
  }
}
