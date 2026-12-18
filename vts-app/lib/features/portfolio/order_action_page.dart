import 'package:flutter/material.dart';

import '../../core/models/order_identity.dart';
import '../../core/network/vts_api_client.dart';
import '../home/assets_page.dart';
import '../markets/order_draft.dart';

class OrderActionPage extends StatefulWidget {
  const OrderActionPage(
      {required this.api,
      required this.accountId,
      required this.order,
      this.account,
      required this.kind,
      super.key});

  final VtsApiClient api;
  final String accountId;
  final TradingAccount? account;
  final Map<String, dynamic> order;
  final String kind;

  @override
  State<OrderActionPage> createState() => _OrderActionPageState();
}

class _OrderActionPageState extends State<OrderActionPage> {
  late final _volume =
      TextEditingController(text: '${widget.order['orderVolume'] ?? ''}');
  var _busy = false;
  bool _unknown = false;
  String? _message;

  Future<void> _submit() async {
    if (_busy || _unknown) return;
    final id = widget.order['id'];
    if (!const ['持仓', '挂单'].contains(widget.kind) ||
        !RegExp(r'^[1-9][0-9]*$').hasMatch('$id') ||
        widget.account?.isCurrent == false ||
        (widget.account != null && widget.account!.id != widget.accountId) ||
        !orderBelongsTo(widget.order, widget.accountId)) {
      setState(() => _message = '账户或订单信息不匹配，请返回刷新');
      return;
    }
    if (widget.kind == '持仓') {
      try {
        if (!const ['BUY', 'SELL'].contains(widget.order['buySell']) ||
            OrderDraft.units(_volume.text.trim()) >
                OrderDraft.units('${widget.order['orderVolume']}')) {
          throw const FormatException();
        }
      } on FormatException {
        setState(() => _message = '平仓手数或方向无效');
        return;
      }
    }
    FocusManager.instance.primaryFocus?.unfocus();
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      if (widget.kind == '挂单') {
        await widget.api.postJson(
            '/api/trade-core/coreApi/orders/orderCancel', const {},
            query: {'id': '$id'}, requireSuccess: true);
      } else {
        final result = await widget.api
            .postJson('/api/trade-core/coreApi/orders/createOrder', {
          'executeOrderId': id,
          'tradeAccountId': widget.accountId,
          'symbol': widget.order['symbol'],
          'buySell': widget.order['buySell'] == 'BUY' ? 'SELL' : 'BUY',
          'type': 'MARKET_ORDER',
          'orderVolume': _volume.text.trim()
        });
        if (!validOrderReceipt(result, widget.accountId) ||
            result['status'] != 'FINISH') {
          throw StateError('unconfirmed');
        }
      }
      if (mounted) Navigator.pop(context, true);
    } catch (_) {
      if (mounted) {
        setState(() {
          _unknown = true;
          _message = '操作结果未确认，请先返回交易页核对记录，避免重复操作。';
        });
      }
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  void dispose() {
    _volume.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => PopScope(
      canPop: !_busy,
      child: Scaffold(
        appBar: AppBar(title: Text(widget.kind == '挂单' ? '撤销挂单' : '平仓')),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          if (widget.account != null)
            Text(widget.account!.badge,
                style: Theme.of(context).textTheme.labelLarge),
          const SizedBox(height: 8),
          Card(
              child: ListTile(
                  title: Text('${widget.order['symbol'] ?? '订单'}'),
                  subtitle: Text(
                      '订单号 ${widget.order['id']}\n${switch (widget.order['buySell']) {
                    'BUY' => '买入',
                    'SELL' => '卖出',
                    _ => '方向待确认'
                  }}  ·  ${widget.order['orderVolume'] ?? '—'} 手'))),
          if (widget.kind != '挂单')
            TextField(
                enabled: !_busy && !_unknown,
                controller: _volume,
                decoration: const InputDecoration(labelText: '平仓手数'),
                keyboardType:
                    const TextInputType.numberWithOptions(decimal: true)),
          if (_message != null)
            Padding(
                padding: const EdgeInsets.only(top: 12),
                child: Text(_message!)),
          const SizedBox(height: 16),
          FilledButton(
              onPressed: _busy || _unknown ? null : _submit,
              child: _busy
                  ? const CircularProgressIndicator()
                  : Text(widget.kind == '挂单' ? '确认撤单' : '确认平仓')),
          if (_unknown && Navigator.canPop(context))
            TextButton(
                onPressed: () => Navigator.pop(context, false),
                child: const Text('返回交易页核对'))
        ]),
      ));
}
