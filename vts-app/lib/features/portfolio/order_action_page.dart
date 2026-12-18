import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import '../markets/order_draft.dart';

class OrderActionPage extends StatefulWidget {
  const OrderActionPage(
      {required this.api,
      required this.accountId,
      required this.order,
      required this.kind,
      super.key});

  final VtsApiClient api;
  final String accountId;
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
    final account = widget.order['tradeAccountId'] ?? widget.order['accountId'];
    if (!const ['持仓', '挂单'].contains(widget.kind) ||
        !RegExp(r'^[1-9][0-9]*$').hasMatch('$id') ||
        widget.accountId.isEmpty ||
        account == null ||
        '$account' != widget.accountId) {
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
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      if (widget.kind == '挂单') {
        await widget.api.postJson(
            '/api/trade-core/coreApi/orders/orderCancel', const {},
            query: {'id': '$id'});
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
        if (result['id'] == null || result['status'] != 'FINISH') {
          throw StateError('unconfirmed');
        }
      }
      if (mounted) Navigator.pop(context, true);
    } catch (_) {
      if (mounted) {
        setState(() {
          _unknown = true;
          _message = '操作结果未确认，请先返回仓位核对记录，避免重复操作。';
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
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: Text(widget.kind == '挂单' ? '撤销挂单' : '平仓')),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          Card(
              child: ListTile(
                  title: Text('${widget.order['symbol'] ?? '订单'}'),
                  subtitle: Text(
                      '订单号 ${widget.order['id']}\n方向 ${widget.order['buySell'] ?? '—'}'))),
          if (widget.kind != '挂单')
            TextField(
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
        ]),
      );
}
