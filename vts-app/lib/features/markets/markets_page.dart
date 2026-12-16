import 'dart:async';
import 'package:flutter/material.dart';
import 'chart_page.dart';

import '../../core/network/vts_api_client.dart';
import 'instrument_page.dart';
import 'market_repository.dart';
import 'quote_stream.dart';

class MarketsPage extends StatefulWidget {
  const MarketsPage(
      {required this.repository,
      required this.api,
      required this.accountId,
      required this.userId,
      super.key});

  final MarketRepository repository;
  final VtsApiClient api;
  final String accountId;
  final String userId;

  @override
  State<MarketsPage> createState() => _MarketsPageState();
}

class _MarketsPageState extends State<MarketsPage> {
  late Future<List<Map<String, dynamic>>> _future = _loadSymbols();

  Future<List<Map<String, dynamic>>> _loadSymbols() async {
    final account = widget.accountId;
    if (account.isEmpty) return [];
    final symbols = await widget.repository.symbols(account);
    if (!mounted || widget.accountId != account) return [];
    if (mounted && symbols.isNotEmpty) unawaited(_connect(symbols));
    return symbols;
  }

  String _query = '';
  final Map<String, QuoteTick> _quotes = {};
  QuoteStream? _stream;
  final _ticks = StreamController<QuoteTick>.broadcast();
  Timer? _retry;

  @override
  void didUpdateWidget(MarketsPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.accountId != oldWidget.accountId) {
      _retry?.cancel();
      _stream?.dispose();
      _stream = null;
      _quotes.clear();
      _future = _loadSymbols();
    }
  }

  String _key(Map row) => "${row['accountGroupId']}/${row['symbol']}";
  Stream<QuoteTick> _quotesFor(Map row) =>
      _ticks.stream.where((q) => "${q.group}/${q.symbol}" == _key(row));

  @override
  void dispose() {
    _retry?.cancel();
    _stream?.dispose();
    _ticks.close();
    super.dispose();
  }

  Future<void> _connect(List<Map<String, dynamic>> symbols) async {
    final websocketUrl = widget.api.websocketUrl;
    final token = widget.api.accessToken;
    if (websocketUrl == null || websocketUrl.isEmpty || token == null) {
      return;
    }
    _retry?.cancel();
    _stream?.dispose();
    final stream = QuoteStream(
        websocketUrl: websocketUrl, userId: widget.userId, token: token);
    _stream = stream;
    void retry() {
      if (!mounted || _stream != stream || (_retry?.isActive ?? false)) return;
      _retry = Timer(const Duration(seconds: 5), () => _connect(symbols));
    }

    stream.ticks.listen((tick) {
      if (mounted && _stream == stream) {
        _ticks.add(tick);
        setState(() => _quotes['${tick.group}/${tick.symbol}'] = tick);
      }
    }, onError: (Object _) => retry(), onDone: retry);
    final topics = symbols
        .map(
            (row) => '/${VtsApiClient.tenantId}/symbol/${row['symbol']}/${row['accountGroupId']}')
        .join(',');
    try {
      await stream.connect(topics);
    } catch (_) {
      retry();
    }
  }

  String _quoteLabel(Map<String, dynamic> row) {
    final quote = _quotes[_key(row)];
    if (quote != null) return '买 ${quote.buy} · 卖 ${quote.sell}';
    return '等待实时行情 · 最小手数 ${row['symbolConf']?['minTrade'] ?? row['minTrade'] ?? '—'}';
  }

  @override
  Widget build(BuildContext context) => RefreshIndicator(
        onRefresh: () async => setState(() => _future = _loadSymbols()),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            TextField(
                decoration: const InputDecoration(
                    labelText: '搜索品种', prefixIcon: Icon(Icons.search)),
                onChanged: (value) =>
                    setState(() => _query = value.trim().toUpperCase())),
            const SizedBox(height: 16),
            FutureBuilder<List<Map<String, dynamic>>>(
              future: _future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (snapshot.hasError) {
                  return _ErrorCard(
                      error: snapshot.error!,
                      retry: () => setState(() => _future = _loadSymbols()));
                }
                final symbols = (snapshot.data ?? const [])
                    .where((row) =>
                        '${row['symbol'] ?? ''}'.toUpperCase().contains(_query))
                    .toList();
                if (symbols.isEmpty) {
                  return const Card(
                      child: Padding(
                          padding: EdgeInsets.all(24), child: Text('暂无品种')));
                }
                return Column(
                    children: symbols
                        .map((row) => Card(
                              margin: const EdgeInsets.only(bottom: 12),
                              child: ListTile(
                                leading: const Icon(Icons.show_chart),
                                title: Text('${row['symbol'] ?? '—'}'),
                                subtitle: Text(_quoteLabel(row)),
                                trailing: IconButton(
                                  tooltip: 'TradingView K 线',
                                  icon: const Icon(Icons.candlestick_chart),
                                  onPressed: () => Navigator.of(context).push(
                                      MaterialPageRoute(
                                          builder: (_) => ChartPage(
                                              api: widget.api,
                                              symbol: row,
                                              ticks: _quotesFor(row),
                                              repository: widget.repository,
                                              accountId: widget.accountId))),
                                ),
                                onTap: () => Navigator.of(context).push(
                                    MaterialPageRoute(
                                        builder: (_) => InstrumentPage(
                                            ticks: _quotesFor(row),
                                            api: widget.api,
                                            repository: widget.repository,
                                            symbol: row,
                                            accountId: widget.accountId))),
                              ),
                            ))
                        .toList());
              },
            ),
          ],
        ),
      );
}

class TradePage extends StatefulWidget {
  const TradePage(
      {required this.repository,
      required this.symbol,
      required this.accountId,
      super.key});

  final MarketRepository repository;
  final Map<String, dynamic> symbol;
  final String accountId;

  @override
  State<TradePage> createState() => _TradePageState();
}

class _TradePageState extends State<TradePage> {
  final _volume = TextEditingController(text: '0.01');
  final _limitPrice = TextEditingController();
  final _stopLoss = TextEditingController();
  final _takeProfit = TextEditingController();
  var _side = 'BUY';
  var _type = 'MARKET_ORDER';
  var _busy = false;
  String? _error;

  @override
  void dispose() {
    _volume.dispose();
    _limitPrice.dispose();
    _stopLoss.dispose();
    _takeProfit.dispose();
    super.dispose();
  }

  Future<void> _submit() async {
    final volume = double.tryParse(_volume.text);
    if (volume == null || volume <= 0) {
      setState(() => _error = '请输入有效手数');
      return;
    }
    if (_type != 'MARKET_ORDER' &&
        (double.tryParse(_limitPrice.text) ?? 0) <= 0) {
      setState(() => _error = '请输入有效的挂单价格');
      return;
    }
    final confirmed = await showDialog<bool>(
        context: context,
        builder: (context) => AlertDialog(
                title: const Text('确认订单与风险'),
                content: Text(
                    '${_side == 'BUY' ? '买入' : '卖出'} ${widget.symbol['symbol']}，手数 ${_volume.text}。CFD 杠杆可能放大亏损，止损可能滑点。'),
                actions: [
                  TextButton(
                      onPressed: () => Navigator.pop(context, false),
                      child: const Text('取消')),
                  FilledButton(
                      onPressed: () => Navigator.pop(context, true),
                      child: const Text('确认提交'))
                ]));
    if (confirmed != true || !mounted) return;
    setState(() {
      _busy = true;
      _error = null;
    });
    try {
      await widget.repository.createMarketOrder({
        'tradeAccountId': widget.accountId,
        'symbol': widget.symbol['symbol'],
        'buySell': _side,
        'type': _type == 'MARKET_ORDER'
            ? _type
            : _type
                .replaceAll('_BUY_', '_${_side == 'BUY' ? 'BUY' : 'SELL'}_')
                .replaceAll(
                    '_BUY_ORDER', '_${_side == 'BUY' ? 'BUY' : 'SELL'}_ORDER'),
        'orderVolume': _volume.text,
        if (_limitPrice.text.trim().isNotEmpty)
          'limitPrice': _limitPrice.text.trim(),
        if (_stopLoss.text.trim().isNotEmpty) 'stopLoss': _stopLoss.text.trim(),
        if (_takeProfit.text.trim().isNotEmpty)
          'takeProfit': _takeProfit.text.trim(),
      });
      if (mounted) Navigator.of(context).pop();
    } catch (error) {
      if (mounted) setState(() => _error = '$error');
    } finally {
      if (mounted) setState(() => _busy = false);
    }
  }

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: Text('${widget.symbol['symbol'] ?? '交易'}')),
        body: ListView(padding: const EdgeInsets.all(16), children: [
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: 'BUY', label: Text('买入')),
                ButtonSegment(value: 'SELL', label: Text('卖出'))
              ],
              selected: {
                _side
              },
              onSelectionChanged: (value) =>
                  setState(() => _side = value.first)),
          const SizedBox(height: 12),
          SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: 'MARKET_ORDER', label: Text('市价')),
                ButtonSegment(value: 'LIMIT_BUY_ORDER', label: Text('限价')),
                ButtonSegment(
                    value: 'STOP_LOSS_MARKET_BUY_ORDER', label: Text('止损'))
              ],
              selected: {
                _type
              },
              onSelectionChanged: (value) =>
                  setState(() => _type = value.first)),
          const SizedBox(height: 16),
          const Card(
              child: Padding(
                  padding: EdgeInsets.all(16),
                  child: Text(
                      '风险提示：CFD 使用杠杆，亏损可能超过预期。提交订单前请确认方向、手数、保证金和交易时段。止损在快速波动或流动性不足时可能无法按指定价格成交。'))),
          const SizedBox(height: 16),
          TextField(
              controller: _volume,
              decoration: const InputDecoration(labelText: '手数'),
              keyboardType:
                  const TextInputType.numberWithOptions(decimal: true)),
          if (_type != 'MARKET_ORDER') ...[
            const SizedBox(height: 12),
            TextField(
                controller: _limitPrice,
                decoration: const InputDecoration(labelText: '触发/挂单价格'),
                keyboardType:
                    const TextInputType.numberWithOptions(decimal: true)),
          ],
          const SizedBox(height: 12),
          TextField(
              controller: _stopLoss,
              decoration: const InputDecoration(labelText: '止损价格（可选）'),
              keyboardType:
                  const TextInputType.numberWithOptions(decimal: true)),
          const SizedBox(height: 12),
          TextField(
              controller: _takeProfit,
              decoration: const InputDecoration(labelText: '止盈价格（可选）'),
              keyboardType:
                  const TextInputType.numberWithOptions(decimal: true)),
          if (_error != null)
            Padding(
                padding: const EdgeInsets.only(top: 12),
                child: Text(_error!,
                    style:
                        TextStyle(color: Theme.of(context).colorScheme.error))),
          const SizedBox(height: 16),
          FilledButton(
              onPressed: _busy ? null : _submit,
              child: _busy
                  ? const CircularProgressIndicator()
                  : const Text('提交市价单')),
        ]),
      );
}

class _ErrorCard extends StatelessWidget {
  const _ErrorCard({required this.error, required this.retry});

  final Object error;
  final VoidCallback retry;

  @override
  Widget build(BuildContext context) => Card(
      child: Padding(
          padding: const EdgeInsets.all(16),
          child: Column(children: [
            Text('$error'),
            const SizedBox(height: 8),
            FilledButton(onPressed: retry, child: const Text('重试'))
          ])));
}
