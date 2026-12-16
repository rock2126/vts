import 'dart:async';
import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:webview_flutter/webview_flutter.dart';
import '../../core/network/vts_api_client.dart';
import 'chart_assets.dart';
import 'chart_history.dart';
import 'market_repository.dart';
import 'markets_page.dart';
import 'quote_stream.dart';

class ChartPage extends StatefulWidget {
  const ChartPage(
      {required this.api,
      required this.symbol,
      required this.ticks,
      required this.repository,
      required this.accountId,
      super.key});

  final VtsApiClient api;
  final Map<String, dynamic> symbol;
  final Stream<QuoteTick> ticks;
  final MarketRepository repository;
  final String accountId;

  @override
  State<ChartPage> createState() => _ChartPageState();
}

class _ChartPageState extends State<ChartPage> with WidgetsBindingObserver {
  String get _name => '${widget.symbol['symbol']}';
  int get _digits =>
      (int.tryParse('${widget.symbol['symbolDecimal']}') ?? 2).clamp(0, 10);
  late final _history = ChartHistory(widget.api, _name);
  late final StreamSubscription<QuoteTick> _subscription;
  WebViewController? _web;
  ChartAssets? _assets;
  String _interval = '15';
  bool _ready = false;
  String? _status = '加载图表中…';
  Timer? _timer;
  int _generation = 0;
  QuoteTick? _last;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _subscription = widget.ticks.listen((tick) {
      if (!mounted ||
          tick.symbol != _name ||
          tick.group != '${widget.symbol['accountGroupId']}') return;
      if (tick.timestamp == null || !tick.buy.isFinite || !tick.sell.isFinite)
        return;
      if (_ready) _run('window.chartTick?.(${tick.timestamp},${tick.buy})');
      if ((_last?.timestamp ?? 0) <= tick.timestamp!)
        setState(() => _last = tick);
    });
    _open();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed && _ready)
      _run('window.reloadBars?.()');
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _generation++;
    _timer?.cancel();
    _subscription.cancel();
    _assets?.close();
    super.dispose();
  }

  void _loading() {
    _timer?.cancel();
    _status = '加载图表中…';
    _timer = Timer(const Duration(seconds: 35), () => _finish('图表加载超时'));
  }

  void _finish(String? status) {
    _timer?.cancel();
    if (mounted) setState(() => _status = status);
  }

  Future<void> _run(String script) async {
    final web = _web;
    try {
      await web?.runJavaScript(script);
    } catch (_) {
      if (mounted && web == _web) _finish('图表连接失败');
    }
  }

  Future<void> _open() async {
    final version = ++_generation;
    _ready = false;
    _assets?.close();
    _web = null;
    _loading();
    try {
      final assets = await ChartAssets.open();
      if (!mounted || version != _generation) {
        await assets.close();
        return;
      }
      _assets = assets;
      final web = WebViewController();
      await web.setJavaScriptMode(JavaScriptMode.unrestricted);
      await web.setNavigationDelegate(
          NavigationDelegate(onNavigationRequest: (request) {
        final uri = Uri.tryParse(request.url);
        return uri?.scheme == 'http' &&
                uri?.origin == assets.entry.origin &&
                uri!.path.startsWith('/${assets.entry.pathSegments.first}/')
            ? NavigationDecision.navigate
            : NavigationDecision.prevent;
      }));
      await web.addJavaScriptChannel('VtsChart',
          onMessageReceived: (message) => _message(message.message, version));
      if (!mounted || version != _generation) return;
      setState(() => _web = web);
      await web.loadRequest(assets.entry);
    } catch (_) {
      if (version == _generation) _finish('图表初始化失败');
    }
  }

  Future<void> _message(String raw, int version) async {
    if (!mounted || version != _generation) return;
    try {
      final msg = jsonDecode(raw) as Map;
      switch (msg['type']) {
        case 'init':
          final options = jsonEncode(
              {'symbol': _name, 'precision': _digits, 'interval': _interval});
          await _run('window.startChart($options)');
        case 'ready':
          setState(() => _ready = true);
        case 'history':
          final id = msg['id'];
          if (id is! int) return;
          Map? data;
          try {
            data = await _history.load(msg['params'] as Map);
          } catch (_) {/* A null page rejects this request in the datafeed. */}
          if (mounted && version == _generation)
            await _run('window.receivePage($id,${jsonEncode(data)})');
        case 'loading':
          if (periods.containsKey(msg['resolution'])) {
            setState(() {
              _interval = msg['resolution'];
              _loading();
            });
          }
        case 'loaded':
          _finish(null);
        case 'empty':
          _finish('当前周期暂无 K 线');
        case 'error':
          _finish('历史行情加载失败');
      }
    } catch (_) {
      if (version == _generation) _finish('图表数据异常');
    }
  }

  @override
  Widget build(BuildContext context) {
    final quote = _last;
    return Scaffold(
        appBar: AppBar(title: Text('$_name · K 线'), actions: [
          IconButton(
              tooltip: '刷新图表',
              onPressed: () => setState(() {
                    _open();
                  }),
              icon: const Icon(Icons.refresh)),
        ]),
        body: SafeArea(
            child: Column(children: [
          SizedBox(
              height: 44,
              child: ListView(
                  scrollDirection: Axis.horizontal,
                  padding: const EdgeInsets.symmetric(horizontal: 8),
                  children: [
                    for (final entry in const {
                      '1': '1分',
                      '5': '5分',
                      '15': '15分',
                      '30': '30分',
                      '60': '1时',
                      '240': '4时',
                      '1D': '日',
                      '1W': '周',
                      '1M': '月'
                    }.entries)
                      TextButton(
                          style: TextButton.styleFrom(
                              minimumSize: const Size(42, 32),
                              padding:
                                  const EdgeInsets.symmetric(horizontal: 8),
                              backgroundColor: _interval == entry.key
                                  ? Theme.of(context)
                                      .colorScheme
                                      .primaryContainer
                                  : null),
                          onPressed: !_ready
                              ? null
                              : () => _run("window.setPeriod('${entry.key}')"),
                          child: Text(entry.value))
                  ])),
          Expanded(
              child: Stack(children: [
            if (_web != null)
              Positioned.fill(
                  child:
                      WebViewWidget(controller: _web!, key: ObjectKey(_web))),
            if (_status != null)
              Center(
                  child: Card(
                      child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Row(mainAxisSize: MainAxisSize.min, children: [
                            Text(_status!),
                            if (_timer?.isActive ?? false)
                              const Padding(
                                  padding: EdgeInsets.only(left: 12),
                                  child: SizedBox.square(
                                      dimension: 16,
                                      child: CircularProgressIndicator(
                                          strokeWidth: 2)))
                            else
                              TextButton(
                                  onPressed: () => setState(() {
                                        _open();
                                      }),
                                  child: const Text('重试')),
                          ]))))
          ])),
          Padding(
              padding: const EdgeInsets.all(12),
              child: Row(children: [
                Expanded(
                    child: Text(
                        quote == null
                            ? '等待实时行情'
                            : '买 ${quote.buy.toStringAsFixed(_digits)}   卖 ${quote.sell.toStringAsFixed(_digits)}',
                        style: Theme.of(context).textTheme.titleSmall)),
                FilledButton.icon(
                    icon: const Icon(Icons.swap_horiz),
                    label: const Text('交易'),
                    onPressed: () => Navigator.of(context).push(
                        MaterialPageRoute(
                            builder: (_) => TradePage(
                                repository: widget.repository,
                                symbol: widget.symbol,
                                accountId: widget.accountId))))
              ]))
        ])));
  }
}
