import 'dart:async';
import 'package:flutter/material.dart';
import '../../core/models/order_identity.dart';
import '../../core/theme/app_theme.dart';
import '../portfolio/portfolio_tab.dart';
import 'market_book.dart';
import 'account_metrics.dart';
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
      this.onReview,
      this.book,
      this.side = 'BUY',
      super.key});
  final MarketRepository repository;
  final MarketBook? book;
  final Map<String, dynamic> symbol;
  final String accountId, side;
  final Stream<QuoteTick> ticks;
  final QuoteTick? initialQuote;
  final ValueChanged<PortfolioTab>? onReview;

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
  Instrument get _instrument =>
      widget.book?.current(widget.symbol) ?? widget.symbol;
  OrderRules get _rules =>
      widget.book?.rules(widget.symbol) ?? OrderRules.from(widget.symbol);
  bool get _buy => _side == 'BUY';
  bool get _fresh =>
      _quote?.fresh(DateTime.now().millisecondsSinceEpoch,
          lifetime: _rules.lifetime) ==
      true;
  void _selectKind() {
    if (!_rules.allows(_buy, _kind)) {
      _kind = EntryKind.values
              .where((kind) => _rules.allows(_buy, kind))
              .firstOrNull ??
          _kind;
    }
  }

  String? _error;
  bool _busy = false;
  bool _unknown = false;
  bool _useStop = false, _useTarget = false;
  void _adjust(int direction) {
    try {
      final conf = _instrument['symbolConf'];
      final step = OrderDraft.units('${conf?['tradeStep']}');
      final min = OrderDraft.units('${conf?['minTrade']}');
      final next =
          OrderDraft.units(_volume.text.trim()) + step * BigInt.from(direction);
      if (next < min ||
          (conf?['maxTrade'] != null &&
              next > OrderDraft.units('${conf?['maxTrade']}'))) {
        throw const FormatException('已达到该品种的交易手数限制');
      }
      final text = next.toString().padLeft(11, '0');
      final integer = text.substring(0, text.length - 10);
      final fraction =
          text.substring(text.length - 10).replaceFirst(RegExp(r'0+$'), '');
      _volume.text = fraction.isEmpty ? integer : '$integer.$fraction';
      setState(() => _error = null);
    } on FormatException catch (e) {
      setState(() => _error = e.message);
    }
  }

  Timer? _estimateDelay;
  int _estimateVersion = 0;
  String? _cost, _perLot;
  DateTime? _estimatedAt;
  bool _renewing = false;
  void _schedule({bool refresh = false}) {
    if (widget.repository.account == null || !mounted) return;
    _estimateDelay?.cancel();
    final version = ++_estimateVersion;
    _renewing = refresh;
    if (!refresh) {
      _cost = null;
      _perLot = null;
      _estimatedAt = null;
    }
    _estimateDelay = Timer(
        refresh ? Duration.zero : const Duration(milliseconds: 450),
        () => _estimate(version));
  }

  Future<void> _estimate(int version) async {
    if (!mounted || _busy || _unknown || !_canTrade) {
      return;
    }
    try {
      final draft = OrderDraft(
          account: widget.accountId,
          instrument: _instrument,
          buy: _side == 'BUY',
          kind: _kind,
          lots: _volume.text.trim(),
          entry: _entry.text.trim());
      draft.validate(_quote);
      final payload = draft.payload;
      final cost = widget.repository.estimateMargin(payload);
      // The desktop order widget quotes one whole lot separately. Dividing
      // by the displayed cost of the current (possibly tiny) size loses precision.
      final perLot = OrderDraft.units(draft.lots) == OrderDraft.units('1')
          ? cost
          : widget.repository.estimateMargin({...payload, 'orderVolume': '1'});
      final results = await Future.wait([cost, perLot.catchError((_) => '')]);
      if (!mounted ||
          version != _estimateVersion ||
          _busy ||
          _unknown ||
          !_canTrade) {
        return;
      }
      draft.validate(_quote);
      setState(() {
        _estimatedAt = DateTime.now();
        _renewing = false;
        _cost = results.first;
        _perLot = results.last;
      });
    } catch (_) {
      // Preview will make a separate, mandatory estimate before submission.
    }
  }

  void _marketChanged() {
    if (!mounted || _unknown) return;
    final before = _quote;
    _quote = widget.book?.latest(widget.symbol);
    if (!_canTrade || before == null || _cost == null) _schedule();
    setState(() {});
  }

  void _protectionEdited() {
    if (mounted && !_unknown) setState(() => _error = null);
  }

  void _edited() {
    _schedule();
    if (mounted && !_unknown) setState(() => _error = null);
  }

  @override
  void initState() {
    super.initState();
    _selectKind();
    widget.book?.addListener(_marketChanged);
    _volume.addListener(_edited);
    _entry.addListener(_edited);
    _stop.addListener(_protectionEdited);
    _target.addListener(_protectionEdited);
    widget.repository.refreshAccount?.call();
    _schedule();
    _sub = widget.ticks.listen((tick) {
      if (mounted &&
          !_unknown &&
          tick.symbol == widget.symbol['symbol'] &&
          tick.group == '${widget.symbol['accountGroupId']}' &&
          (tick.timestamp ?? 0) >= (_quote?.timestamp ?? 0)) {
        if (!_fresh) _schedule();
        setState(() => _quote = tick);
      }
    });
    _clock = Timer.periodic(const Duration(seconds: 1), (_) {
      if (!mounted) return;
      final age = _estimatedAt == null
          ? 0
          : DateTime.now().difference(_estimatedAt!).inSeconds;
      if (age >= 15) {
        _schedule();
      } else if (age >= 12 && !_renewing && _canTrade && !_busy) {
        // Refresh before expiry. Never display an expired estimate, even
        // when the server fails to return the replacement in time.
        _schedule(refresh: true);
      }
      if (age >= 15 || !_fresh) setState(() {});
    });
  }

  @override
  void dispose() {
    _estimateDelay?.cancel();
    widget.book?.removeListener(_marketChanged);
    _sub.cancel();
    _clock.cancel();
    for (final field in [_volume, _entry, _stop, _target]) {
      field.dispose();
    }
    super.dispose();
  }

  bool get _canTrade {
    final account = widget.repository.account;
    final book = widget.book;
    if (!_fresh || !_rules.allows(_buy, _kind)) return false;
    if (book != null && !book.price(widget.symbol).canOrder(_side)) {
      return false;
    }
    return account == null ||
        (account.id == widget.accountId && account.tradingAllowed);
  }

  OrderDraft get _draft => OrderDraft(
      account: widget.accountId,
      instrument: _instrument,
      buy: _buy,
      kind: _kind,
      lots: _volume.text.trim(),
      entry: _entry.text.trim(),
      stop: _useStop ? _stop.text.trim() : '',
      target: _useTarget ? _target.text.trim() : '');

  String? _validation() {
    final draft = _draft;
    if (draft.lots.isEmpty) return '请输入交易手数';
    if (_kind != EntryKind.market && draft.entry.isEmpty) return '请输入挂单价';
    if (_useStop && draft.stop.isEmpty) return '请输入止损价';
    if (_useTarget && draft.target.isEmpty) return '请输入止盈价';
    try {
      draft.validate(_quote);
      return null;
    } on FormatException catch (e) {
      return e.message;
    }
  }

  Future<void> _review() async {
    if (_busy || _unknown || !_canTrade || _validation() != null) return;
    FocusScope.of(context).unfocus();
    final draft = _draft;
    setState(() {
      _busy = true;
      _error = null;
    });
    bool sending = false;
    try {
      final payload = draft.payload;
      final margin = await widget.repository.estimateMargin(payload);
      if (!mounted) return;
      draft.validate(_quote);
      if (!_canTrade || !identical(draft.instrument, _instrument)) {
        throw const FormatException('市场或账户状态已变化，请返回核对');
      }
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
                          if (widget.repository.account != null)
                            '账户类型': widget.repository.account!.label,
                          '交易账户': widget.accountId.length > 4
                              ? '•••• ${widget.accountId.substring(widget.accountId.length - 4)}'
                              : widget.accountId,
                          '手数': draft.lots,
                          '参考价': reference,
                          if (_kind != EntryKind.market) '挂单价': draft.entry,
                          '止损': draft.stop.isEmpty ? '未设置' : draft.stop,
                          '止盈': draft.target.isEmpty ? '未设置' : draft.target,
                          '保证金模式': '全仓',
                          if (widget
                                  .repository.account?.metrics.value?.available
                              case final free?)
                            '可用保证金':
                                '$free ${widget.repository.account!.currency}',
                          '预估保证金变化':
                              '$margin ${widget.repository.account?.currency ?? ''}'
                                  .trim(),
                        }.entries)
                          Padding(
                              padding: const EdgeInsets.symmetric(vertical: 7),
                              child: Row(children: [
                                Text(item.key,
                                    style: TextStyle(color: context.muted)),
                                const SizedBox(width: 12),
                                Expanded(
                                    child: Text(item.value,
                                        style: prices,
                                        textAlign: TextAlign.right))
                              ])),
                        const Divider(),
                        const Text('实际成交价和保证金可能变化。杠杆会放大亏损，止损可能滑点。'),
                        const SizedBox(height: 14),
                        StreamBuilder<int>(
                            stream: Stream.periodic(
                                const Duration(seconds: 1), (i) => i),
                            builder: (_, snapshot) {
                              final remaining = validUntil
                                  .difference(DateTime.now())
                                  .inMilliseconds;
                              final allowed = remaining > 0 &&
                                  identical(draft.instrument, _instrument) &&
                                  _canTrade;
                              return Column(
                                  crossAxisAlignment:
                                      CrossAxisAlignment.stretch,
                                  children: [
                                    if (allowed)
                                      Padding(
                                          padding:
                                              const EdgeInsets.only(bottom: 8),
                                          child: Text(
                                              '本次预览还剩 ${(remaining / 1000).ceil()} 秒',
                                              style: TextStyle(
                                                  color: context.muted,
                                                  fontSize: 12),
                                              textAlign: TextAlign.center)),
                                    FilledButton(
                                        style: allowed
                                            ? FilledButton.styleFrom(
                                                backgroundColor: draft.buy
                                                    ? upColor
                                                    : downColor,
                                                foregroundColor: Colors.white)
                                            : null,
                                        onPressed: () =>
                                            Navigator.pop(ctx, allowed),
                                        child: Text(allowed
                                            ? '确认提交${draft.label}单'
                                            : '预览已过期，返回刷新'))
                                  ]);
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
      if (!_canTrade || !identical(draft.instrument, _instrument)) {
        throw const FormatException('账户状态已变化，请重新核对');
      }
      sending = true;
      final result = await widget.repository.createMarketOrder(payload);
      if (!mounted) return;
      if (!validOrderReceipt(result, draft.account)) {
        throw StateError('unconfirmed');
      }
      final (msg, tab) = switch (result['status']) {
        'FINISH' => ('订单已完成', PortfolioTab.positions),
        'ENTRUST' => ('已提交委托', PortfolioTab.pending),
        'FAIL' => ('订单失败', null),
        'CANCEL' => ('订单已取消', PortfolioTab.cancelled),
        _ => throw StateError('unconfirmed')
      };
      unawaited(widget.repository.refreshAccount?.call());
      final review = widget.onReview;
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(
          content: Text(msg),
          action: review == null || tab == null
              ? null
              : SnackBarAction(
                  label: '查看${tab.label}', onPressed: () => review(tab))));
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
      if (mounted) {
        setState(() => _busy = false);
        if (!_unknown) _schedule();
      }
    }
  }

  // A blank price never receives an implicit trading level. The first
  // edit is explicit. After that each tap moves exactly one contract point.
  void _step(TextEditingController c, int direction) {
    if (c == _volume) return _adjust(direction);
    final digits = digitsOf(_instrument);
    try {
      final price = OrderDraft.units(c.text.trim(), decimals: digits) +
          BigInt.from(direction);
      if (price <= BigInt.zero) return;
      final value = OrderDraft.priceText(price, digits);
      c.value = TextEditingValue(
          text: value,
          selection: TextSelection.collapsed(offset: value.length));
    } on FormatException catch (e) {
      setState(() => _error = e.message);
    }
  }

  Widget _field(TextEditingController c, String label, {String? helper}) {
    final ready = c == _volume || c.text.trim().isNotEmpty;
    return Padding(
        padding: const EdgeInsets.only(bottom: 16),
        child: TextField(
            controller: c,
            style: prices,
            autocorrect: false,
            enableSuggestions: false,
            onTapOutside: (_) => FocusScope.of(context).unfocus(),
            decoration: InputDecoration(
                suffixIcon: Row(mainAxisSize: MainAxisSize.min, children: [
                  for (final d in [-1, 1])
                    IconButton(
                        tooltip:
                            '${d < 0 ? "减少" : "增加"}${c == _volume ? "手数" : label}',
                        onPressed: ready ? () => _step(c, d) : null,
                        icon: Icon(d < 0 ? Icons.remove : Icons.add))
                ]),
                labelText: label,
                helperText: helper,
                helperMaxLines: 2),
            keyboardType:
                const TextInputType.numberWithOptions(decimal: true)));
  }

  @override
  Widget build(BuildContext context) {
    final conf = _instrument['symbolConf'];
    final price = widget.book?.price(widget.symbol);
    final halted = price != null && !price.executable;
    final invalid = _canTrade && !_busy && !_unknown ? _validation() : null;
    final message = invalid ?? _error;
    final review = widget.onReview;
    final check = _kind == EntryKind.market
        ? PortfolioTab.positions
        : PortfolioTab.pending;
    final reason = halted
        ? (price.session.closed ? price.session.description : price.label)
        : !_fresh
            ? '报价已过期'
            : _rules.restriction(_buy, _kind);
    return PopScope(
        canPop: !_busy,
        child: Scaffold(
            backgroundColor: context.panel,
            appBar: AppBar(
                backgroundColor: context.panel,
                title: Text('${widget.symbol['symbol']} · 订单')),
            bottomNavigationBar: !_unknown || review == null
                ? null
                : SafeArea(
                    minimum: const EdgeInsets.fromLTRB(16, 0, 16, 12),
                    child: FilledButton(
                        onPressed: () {
                          Navigator.pop(context);
                          review(check);
                        },
                        child: Text('前往${check.label}核对'))),
            body: SafeArea(
                child: AbsorbPointer(
                    absorbing: _busy || _unknown,
                    child: Column(children: [
                      Expanded(
                          child: ListView(
                              padding: const EdgeInsets.all(16),
                              children: [
                            if (widget.repository.account != null)
                              Padding(
                                  padding: const EdgeInsets.only(bottom: 12),
                                  child: Text(widget.repository.account!.badge,
                                      style: const TextStyle(
                                          fontWeight: FontWeight.w600))),
                            if (!_canTrade)
                              Padding(
                                  padding: const EdgeInsets.only(bottom: 10),
                                  child: Text(reason ?? '当前账户暂不可交易',
                                      style: TextStyle(color: context.loss))),
                            TwoWayPrice(
                                quote: _quote,
                                canBuy: _rules.allows(true),
                                canSell: _rules.allows(false),
                                last: price?.last,
                                disabledLabel: halted ? price.label : null,
                                digits: digitsOf(widget.symbol),
                                side: _side,
                                select: (side) => setState(() {
                                      _side = side;
                                      _selectKind();
                                      _schedule();
                                      _error = null;
                                    })),
                            const SizedBox(height: 20),
                            SegmentedButton<EntryKind>(
                                showSelectedIcon: false,
                                segments: [
                                  for (final k in EntryKind.values)
                                    ButtonSegment(
                                        enabled: _rules.allows(_buy, k),
                                        value: k,
                                        label: Text(k.label))
                                ],
                                selected: {_kind},
                                onSelectionChanged: (v) => setState(() {
                                      _kind = v.single;
                                      _schedule();
                                      _error = null;
                                    })),
                            const SizedBox(height: 22),
                            _field(_volume, '交易手数',
                                helper:
                                    '最小 ${conf?['minTrade'] ?? '—'}  ·  步长 ${conf?['tradeStep'] ?? '—'}  ·  最大 ${conf?['maxTrade'] ?? '—'}'),
                            if (_kind != EntryKind.market)
                              _field(_entry, '挂单价',
                                  helper:
                                      '须${(_kind == EntryKind.limit) == (_side == "BUY") ? "低于" : "高于"}当前${_side == "BUY" ? "买入" : "卖出"}价'),
                            SwitchListTile(
                                contentPadding: EdgeInsets.zero,
                                title: const Text('止盈'),
                                value: _useTarget,
                                onChanged: !_rules.takeProfit && !_useTarget
                                    ? null
                                    : (v) => setState(() {
                                          _useTarget = v;
                                          if (!v) _target.clear();
                                        })),
                            if (_useTarget) _field(_target, '止盈价'),
                            const Divider(),
                            SwitchListTile(
                                contentPadding: EdgeInsets.zero,
                                title: const Text('止损'),
                                value: _useStop,
                                onChanged: !_rules.stopLoss && !_useStop
                                    ? null
                                    : (v) => setState(() {
                                          _useStop = v;
                                          if (!v) _stop.clear();
                                        })),
                            if (_useStop) _field(_stop, '止损价'),
                            const SizedBox(height: 10),
                            if (widget.repository.account case final account?)
                              ValueListenableBuilder<AccountMetrics?>(
                                  valueListenable: account.metrics,
                                  builder: (ctx, metrics, _) {
                                    final available = metrics?.available;
                                    final estimate = _canTrade
                                        ? AccountMetrics.estimated(
                                            _cost, account.digits)
                                        : null;
                                    final max = estimate == null
                                        ? null
                                        : AccountMetrics.capacity(
                                            available, _perLot, account.digits);
                                    return Column(children: [
                                      for (final entry in {
                                        '可用保证金': available,
                                        '预估保证金': estimate,
                                        '可开（估算）': max
                                      }.entries)
                                        Padding(
                                            padding: const EdgeInsets.symmetric(
                                                vertical: 4),
                                            child: Row(children: [
                                              Text(entry.key,
                                                  style: TextStyle(
                                                      color: context.muted)),
                                              const SizedBox(width: 12),
                                              Expanded(
                                                  child: Text(
                                                      entry.value == null
                                                          ? '—'
                                                          : '${entry.value} ${entry.key.startsWith('可开') ? '手' : account.currency}',
                                                      textAlign: TextAlign.end,
                                                      style: prices))
                                            ])),
                                      Align(
                                          alignment: Alignment.centerLeft,
                                          child: Text(
                                              '全仓 · 可开按 1 手保证金估算，仍受交易规格限制',
                                              style: TextStyle(
                                                  color: context.muted,
                                                  fontSize: 11)))
                                    ]);
                                  })
                            else
                              Text('全仓保证金 · 预览时将查询保证金变化',
                                  style: TextStyle(color: context.muted)),
                          ])),
                      Padding(
                          padding: const EdgeInsets.fromLTRB(16, 8, 16, 12),
                          child:
                              Column(mainAxisSize: MainAxisSize.min, children: [
                            if (message != null)
                              Padding(
                                  padding: const EdgeInsets.only(bottom: 12),
                                  child: Text(message,
                                      style: TextStyle(color: context.loss))),
                            if (!_unknown || review == null)
                              FilledButton(
                                  style: FilledButton.styleFrom(
                                      foregroundColor: Colors.white,
                                      backgroundColor:
                                          _side == 'BUY' ? upColor : downColor,
                                      minimumSize: const Size.fromHeight(50)),
                                  onPressed: !_canTrade ||
                                          _busy ||
                                          _unknown ||
                                          invalid != null
                                      ? null
                                      : _review,
                                  child: Text(_busy
                                      ? '处理中…'
                                      : '预览${_kind.label}${_side == 'BUY' ? '买入' : '卖出'}单'))
                          ]))
                    ])))));
  }
}
