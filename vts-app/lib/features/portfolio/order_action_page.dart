import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';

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
  String? _message;

  Future<void> _submit() async {
    final id = widget.order['id'];
    if (id == null) return;
    final volume = double.tryParse(_volume.text);
    final available = double.tryParse('${widget.order['orderVolume']}') ?? 0;
    if (widget.kind == '持仓' &&
        (volume == null || volume <= 0 || volume > available)) {
      setState(() => _message = '平仓手数无效');
      return;
    }
    setState(() {
      _busy = true;
      _message = null;
    });
    try {
      if (widget.kind == '挂单') {
        await widget.api
            .postJson('/api/trade-core/coreApi/orders/orderCancel', {'id': id});
      } else {
        await widget.api
            .postJson('/api/trade-core/coreApi/orders/createOrder', {
          'executeOrderId': id,
          'tradeAccountId': widget.accountId,
          'symbol': widget.order['symbol'],
          'buySell': widget.order['buySell'] == 'BUY' ? 'SELL' : 'BUY',
          'type': 'MARKET_ORDER',
          'orderVolume': _volume.text
        });
      }
      if (mounted) Navigator.pop(context, true);
    } catch (error) {
      if (mounted) setState(() => _message = '$error');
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
              onPressed: _busy ? null : _submit,
              child: _busy
                  ? const CircularProgressIndicator()
                  : Text(widget.kind == '挂单' ? '确认撤单' : '确认平仓')),
        ]),
      );
}
