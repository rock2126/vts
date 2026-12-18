import 'dart:async';
import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:flutter/gestures.dart';
import 'package:flutter/material.dart';
import 'package:webview_flutter/webview_flutter.dart';

import '../../core/network/vts_api_client.dart';
import '../../core/theme/app_theme.dart';
import 'chart_history.dart';
import 'chart_preview.dart';
import 'chart_tools.dart';
import 'chart_workspace.dart';
import 'instrument_page.dart';
import 'market_book.dart';
import 'market_repository.dart';
import 'quote_stream.dart';
import 'quote_view.dart';
import 'symbol_list.dart';

class ChartPage extends StatefulWidget {
  const ChartPage(
      {required this.api,
      required this.symbol,
      required this.book,
      required this.workspace,
      required this.repository,
      required this.order,
      required this.toggle,
      this.initialInterval,
      this.visible = true,
      this.expanded = false,
      this.selection = 0,
      this.onSelect,
      this.onExpand,
      this.onExit,
      super.key});
  final VtsApiClient api;
  final Instrument symbol;
  final String? initialInterval;
  final bool visible, expanded;
  final int selection;
  final void Function(Instrument, {String? interval})? onSelect;
  final VoidCallback? onExpand, onExit;
  final MarketBook book;
  final ChartWorkspace workspace;
  final MarketRepository repository;
  final void Function(Instrument, String) order;
  final ValueChanged<String> toggle;
  @override
  State<ChartPage> createState() => _ChartPageState();
}

class _ChartPageState extends State<ChartPage> with WidgetsBindingObserver {
  late Instrument _symbol = widget.symbol;
  String get _name => '${_symbol['symbol']}';
  int get _digits => digitsOf(_symbol);
  String get _key => instrumentKey(_symbol);
  late ChartHistory _history;
  StreamSubscription<QuoteTick>? _subscription;
  WebViewController? _web;
  Timer? _timeout;
  int _generation = 0, _shell = 0;
  bool _initialized = false,
      _webReady = false,
      _ready = false,
      _loaded = false,
      _expanded = false;
  bool _dark = false;
  String? _error, _requestedPeriod;
  bool _refreshing = false;
  String _interval = '15';
  int _style = 1;
  ChartFirstPage? _first;
  Map? _layout;
  bool? _layoutDark, _initialDark;
  List<PreviewBar> _bars = const [];
  String? _drawing;
  RecentChart? _remembered;
  bool _clean = false,
      _configured = false,
      _resumePending = false,
      _paused = false;

  @override
  void didUpdateWidget(ChartPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.workspace != oldWidget.workspace) _remembered = null;
    if (widget.workspace != oldWidget.workspace ||
        instrumentKey(widget.symbol) != _key ||
        digitsOf(widget.symbol) != _digits) {
      _resumePending = false;
      _prepare(widget.symbol, interval: widget.initialInterval);
      return;
    }
    _symbol = widget.symbol;
    final requested = widget.initialInterval;
    if (widget.selection != oldWidget.selection &&
        periods.containsKey(requested) &&
        requested != _interval) {
      _resumePending = false;
      _setPeriod(requested!);
    } else if (widget.visible && _ready && _resumePending) {
      _resumePending = false;
      _reload();
    }
    if (!oldWidget.visible && widget.visible) _rememberChart();
  }

  // Preloading a hidden tab or fetching an unsuccessful resolution should
  // never take the place of the last chart the user actually saw.
  void _rememberChart() {
    if (!widget.visible || !_ready || !_loaded || _error != null) return;
    final selection = (instrument: _key, interval: _interval);
    if (_remembered == selection) return;
    _remembered = selection;
    widget.workspace.remember(_key, _interval).then((ok) {
      if (!ok && mounted && _remembered == selection) _remembered = null;
    });
  }

  void _publishLatest() {
    final q = widget.book.price(_symbol);
    if (q.executable) {
      _run('window.chartTick?.(${q.live!.timestamp},${q.bid},$_generation)');
    }
  }

  @override
  void didChangeDependencies() {
    super.didChangeDependencies();
    final dark = context.dark;
    if (!_initialized) {
      _initialized = true;
      _dark = dark;
      _prepare(_symbol, interval: widget.initialInterval);
      _open();
    } else if (dark != _dark) {
      _dark = dark;
      if (_ready) _run("window.chartTool?.('theme',$_dark)");
    }
  }

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.paused) _paused = true;
    if (state == AppLifecycleState.resumed && _paused) {
      _paused = false;
      if (!_ready) return;
      if (widget.visible) {
        _reload();
      } else {
        _resumePending = true;
      }
    }
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _generation++;
    _shell++;
    _timeout?.cancel();
    _subscription?.cancel();
    _releaseWebView();
    super.dispose();
  }

  void _notify(String message) {
    if (!mounted || !widget.visible) return;
    ScaffoldMessenger.of(context)
      ..hideCurrentSnackBar()
      ..showSnackBar(SnackBar(
          content: Text(message), duration: const Duration(seconds: 2)));
  }

  Future<void> _run(String script) async {
    final web = _web;
    final id = _generation;
    try {
      await web?.runJavaScript(script);
    } catch (_) {
      if (mounted && id == _generation && web == _web) _fail('图表连接失败');
    }
  }

  void _fail(String error) {
    _timeout?.cancel();
    if (!mounted) return;
    if (_refreshing && _loaded) {
      setState(() => _refreshing = false);
      _notify('图表刷新失败，可在更多中重试');
      return;
    }
    setState(() => _error = error);
  }

  void _loading() {
    _timeout?.cancel();
    _loaded = false;
    _refreshing = false;
    _error = null;
    _timeout = Timer(const Duration(seconds: 35), () => _fail('图表加载超时'));
  }

  void _prefetch() {
    final request = ChartFirstPage(_history, _interval);
    _first = request;
    _bars = const [];
    request.result.then((data) {
      if (!mounted || _first != request || data == null || _loaded) return;
      final bars = previewBars(data['bars']);
      if (bars.isNotEmpty) setState(() => _bars = bars);
    });
  }

  Future<void> _prepare(Instrument symbol,
      {String? interval, bool clean = false}) async {
    final id = ++_generation;
    _symbol = symbol;
    _requestedPeriod = null;
    _interval = periods.containsKey(interval) ? interval! : '15';
    _clean = clean;
    _configured = false;
    _style = 1;
    _first = null;
    _layout = null;
    _layoutDark = null;
    _bars = const [];
    _drawing = null;
    _ready = false;
    _loading();
    _history = ChartHistory(widget.api, _name);
    _subscription?.cancel();
    // Keep the single mounted chart up to date across tab changes. The
    // account stream pauses on app background, which requires a history sync.
    _subscription = widget.book.ticks(symbol).listen((tick) {
      if (mounted &&
          _generation == id &&
          _ready &&
          tick.live &&
          widget.book.status(symbol).canTrade) {
        _run('window.chartTick?.(${tick.timestamp},${tick.bid},$id)');
      }
    });
    _prefetch();
    if (!clean) {
      final state = await widget.workspace.read(_key);
      if (!mounted || _generation != id) return;
      _layout = state.layout;
      _layoutDark = state.dark;
      if (interval == null &&
          _requestedPeriod == null &&
          state.interval != null &&
          state.interval != _interval) {
        _interval = state.interval!;
        _prefetch();
      }
    }
    if (!mounted || _generation != id) return;
    _configured = true;
    setState(() {});
    if (_webReady) _start();
  }

  void _start() {
    if (!_configured || !_webReady) return;
    _initialDark = _dark;
    final options = jsonEncode({
      'symbol': _name,
      'precision': _digits,
      'interval': _interval,
      'chart': _generation,
      'dark': _dark,
      if (_layoutDark != null) 'layoutDark': _layoutDark,
      if (_layout != null) 'layout': _layout
    });
    _run('window.startChart($options)');
  }

  void _releaseWebView() {
    final old = _web;
    _web = null;
    if (old != null) {
      unawaited(old.removeJavaScriptChannel('VtsChart').catchError((_) {}));
    }
  }

  Future<void> _open() async {
    final shell = ++_shell;
    _webReady = false;
    _releaseWebView();
    try {
      final assets = await widget.workspace.assets();
      if (!mounted || shell != _shell) return;
      final web = WebViewController();
      await web.setBackgroundColor(context.panel);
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
          onMessageReceived: (msg) => _message(msg.message, shell));
      if (!mounted || _shell != shell) {
        await web.removeJavaScriptChannel('VtsChart');
        return;
      }
      setState(() => _web = web);
      await web.loadRequest(assets.entry);
    } catch (_) {
      if (mounted && _shell == shell) _fail('图表初始化失败');
    }
  }

  Future<void> _message(String raw, int shell) async {
    if (!mounted ||
        shell != _shell ||
        raw.length > ChartWorkspace.maxLayout + 4096) {
      return;
    }
    final id = _generation;
    try {
      final msg = jsonDecode(raw) as Map;
      if (msg['type'] == 'init') {
        if (_webReady) return;
        _webReady = true;
        _start();
        return;
      }
      if (msg['chart'] != id) return;
      final period = msg['resolution'];
      switch (msg['type']) {
        case 'history':
          final request = msg['id'], params = msg['params'];
          if (request is! int || params is! Map || params['symbol'] != _name) {
            return;
          }
          final history = _history;
          Map? data;
          try {
            data = await _first?.consume(params);
            if (!mounted || id != _generation) return;
            data ??= await history.load(params);
          } catch (_) {/* A null page rejects this request in the datafeed. */}
          if (mounted && id == _generation) {
            await _run('window.receivePage($request,${jsonEncode(data)})');
          }
        case 'ready':
          setState(() {
            _ready = true;
            if (_loaded) _error = null;
          });
          if (_initialDark != _dark) _run("window.chartTool?.('theme',$_dark)");
          if (_requestedPeriod != null && period != _interval) {
            _run('window.setPeriod?.(${jsonEncode(_interval)})');
          }
          _publishLatest();
          if (_loaded) _timeout?.cancel();
          _rememberChart();
        case 'interval':
          if (_requestedPeriod == null &&
              periods.containsKey(period) &&
              period != _interval) {
            setState(() => _interval = period);
          }
        case 'loading':
          if (period == _interval && !_loaded) setState(_loading);
        case 'loaded':
          if (period != _interval) return;
          if (_ready) _timeout?.cancel();
          setState(() {
            _loaded = true;
            _requestedPeriod = null;
            _refreshing = false;
            _error = null;
          });
          _rememberChart();
        case 'empty':
          if (period == _interval) _fail('当前周期暂无 K 线');
        case 'error':
          if (period == _interval) _fail('历史行情加载失败');
        case 'pageError':
          if (period == _interval) _notify('更早的 K 线暂时无法加载');
        case 'style':
          if (msg['style'] is int) setState(() => _style = msg['style']);
        case 'drawingEnded':
          if (_drawing != null) setState(() => _drawing = null);
        case 'toolError':
          if (_drawing != null) setState(() => _drawing = null);
          _notify('当前工具暂不可用');
        case 'save':
          final layout = msg['layout'];
          if (period != _interval || layout is! Map || !_ready) return;
          final saved =
              await widget.workspace.save(_key, _interval, layout, dark: _dark);
          if (mounted && _generation == id) {
            if (!saved) {
              _notify('布局未能保存到设备');
            } else if (msg['manual'] == true) {
              _notify('已保存 $_name 图表布局');
            }
          }
      }
    } catch (_) {
      if (mounted && _generation == id) _fail('图表数据异常');
    }
  }

  void _restart({bool clean = false}) {
    setState(() {
      _webReady = false;
      _open();
      _prepare(_symbol, interval: _interval, clean: clean);
    });
  }

  Future<void> _reload() async {
    if (!_ready || _refreshing) return;
    if (!_loaded || _error != null) {
      _restart();
      return;
    }
    // Leave the last complete chart visible while the replacement history
    // loads. A failed refresh must not clear the pan/zoom or indicators.
    final request = ChartFirstPage(_history, _interval);
    _first = request;
    setState(() => _refreshing = true);
    final data = await request.result;
    if (!mounted || _first != request || !_refreshing) return;
    if (data == null || (data['bars'] as List).isEmpty) {
      _fail('历史行情加载失败');
      return;
    }
    _timeout?.cancel();
    _timeout = Timer(const Duration(seconds: 35), () => _fail('图表加载超时'));
    await _run('window.reloadBars?.()');
    if (mounted && _first == request) _publishLatest();
  }

  Future<void> _pick() async {
    final selected = await showModalBottomSheet<Instrument>(
        context: context,
        useSafeArea: true,
        isScrollControlled: true,
        showDragHandle: true,
        builder: (_) => FractionallySizedBox(
            heightFactor: .88,
            child: SymbolPicker(
                book: widget.book,
                selected: _symbol,
                watch: widget.book.watch.value)));
    if (!mounted || selected == null || instrumentKey(selected) == _key) return;
    if (widget.onSelect != null) {
      widget.onSelect!(selected, interval: _interval);
      return;
    }
    setState(() {
      _prepare(selected, interval: _interval);
    });
  }

  void _setPeriod(String period) {
    if (period == _interval || !periods.containsKey(period)) return;
    setState(() {
      _requestedPeriod = _interval = period;
      _loading();
      _prefetch();
    });
    if (_ready) _run("window.setPeriod(${jsonEncode(period)})");
  }

  void _order(String side) => widget.order(_symbol, side);

  void _tool(Tool tool) {
    switch (tool.action) {
      case 'contract':
        final page =
            InstrumentPage(symbol: _symbol, book: widget.book, order: _order);
        Navigator.of(context)
            .push(MaterialPageRoute<void>(builder: (_) => page));
        return;
      case 'reload':
        _reload();
        return;
      case 'restart':
        _restart();
        return;
      case 'draw':
        setState(() => _drawing = tool.value == 'cursor' ? null : tool.label);
    }
    _run(
        'window.chartTool?.(${jsonEncode(tool.action)},${jsonEncode(tool.value)})');
  }

  Widget _heading(BuildContext context) {
    final p = widget.book.price(_symbol);
    final last = p.close ?? p.bid;
    final color = changeColor(context, p.change);
    return Padding(
        padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 3),
        child: Row(children: [
          Expanded(
              flex: 15,
              child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    FittedBox(
                        fit: BoxFit.scaleDown,
                        child: Text(last?.toStringAsFixed(_digits) ?? '—',
                            style:
                                prices.copyWith(fontSize: 24, color: color))),
                    FittedBox(
                        fit: BoxFit.scaleDown,
                        child: Text(
                            p.session.closed
                                ? p.close != null
                                    ? '收盘  ${percentText(p.change)}'
                                    : p.last != null
                                        ? '末笔卖价'
                                        : p.label
                                : p.live != null
                                    ? '较开盘  ${percentText(p.change)}'
                                    : p.label,
                            style: prices.copyWith(fontSize: 12, color: color)))
                  ])),
          for (final item
              in const {'open': '开盘', 'high': '最高', 'low': '最低'}.entries)
            Expanded(
                flex: 10,
                child: Padding(
                    padding: const EdgeInsets.only(left: 5),
                    child: Column(
                        crossAxisAlignment: CrossAxisAlignment.end,
                        children: [
                          Text(item.value,
                              style: TextStyle(
                                  color: context.muted, fontSize: 12)),
                          FittedBox(
                              fit: BoxFit.scaleDown,
                              child: Text(
                                  p.daily(item.key)?.toStringAsFixed(_digits) ??
                                      '—',
                                  style: prices.copyWith(fontSize: 14)))
                        ])))
        ]));
  }

  Widget _ticketBar(BuildContext context) {
    final p = widget.book.price(_symbol);
    return Padding(
        padding: const EdgeInsets.fromLTRB(12, 4, 12, 8),
        child: TwoWayPrice(
            quote: p.live,
            canBuy: p.canOrder("BUY"),
            canSell: p.canOrder("SELL"),
            last: p.last,
            digits: _digits,
            select: _order,
            disabledLabel: p.executable
                ? null
                : p.last != null
                    ? '末笔'
                    : p.label));
  }

  @override
  Widget build(BuildContext context) {
    final height = MediaQuery.sizeOf(context).height;
    final expanded = widget.expanded || _expanded || height < 500;
    final busy = !_loaded || !_ready;
    final contextLabel = widget.repository.account?.badge;
    return Scaffold(
        resizeToAvoidBottomInset: false,
        backgroundColor: context.panel,
        appBar: AppBar(
            leading: widget.onExit == null
                ? null
                : BackButton(onPressed: widget.onExit),
            toolbarHeight: height < 500 ? 42 : 52,
            titleSpacing: 0,
            title: InkWell(
                onTap: _pick,
                child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Row(mainAxisSize: MainAxisSize.min, children: [
                        Flexible(
                            child: Text(_name,
                                maxLines: 1,
                                overflow: TextOverflow.ellipsis,
                                style: prices.copyWith(fontSize: 19))),
                        const Icon(Icons.expand_more, size: 20)
                      ]),
                      if (contextLabel != null && !expanded)
                        Text(contextLabel,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style:
                                TextStyle(color: context.muted, fontSize: 11))
                    ])),
            actions: [
              ValueListenableBuilder<Set<String>>(
                  valueListenable: widget.book.watch,
                  builder: (_, set, __) {
                    final starred = set.contains(_name);
                    return IconButton(
                        tooltip: starred ? '移出自选' : '加入自选',
                        onPressed: () => widget.toggle(_name),
                        icon: Icon(
                            starred
                                ? Icons.star_rounded
                                : Icons.star_outline_rounded,
                            color: starred ? const Color(0xffdc9b18) : null));
                  }),
              IconButton(
                  tooltip: '切换品种',
                  onPressed: _pick,
                  icon: const Icon(Icons.search)),
              if (height >= 500)
                IconButton(
                    tooltip: expanded ? '退出大图' : '放大图表',
                    onPressed: widget.onExpand ??
                        () => setState(() => _expanded = !_expanded),
                    icon: Icon(
                        expanded ? Icons.fullscreen_exit : Icons.fullscreen))
            ]),
        body: SafeArea(
            child: Column(children: [
          if (!expanded && height >= 600)
            QuoteFrame(
                listenable: widget.book.frames,
                builder: (context, _) => _heading(context)),
          ChartIntervals(interval: _interval, select: _setPeriod),
          Expanded(
              key: const ValueKey('chart-host'),
              child: Stack(fit: StackFit.expand, children: [
                if (_web != null)
                  WebViewWidget(
                      controller: _web!,
                      key: ObjectKey(_web),
                      gestureRecognizers: {
                        Factory<EagerGestureRecognizer>(
                            () => EagerGestureRecognizer())
                      }),
                if (_refreshing)
                  const Positioned(
                      left: 0,
                      right: 0,
                      top: 0,
                      child: LinearProgressIndicator(minHeight: 2)),
                if (_error == null && busy)
                  AbsorbPointer(
                      child: ChartPreview(
                          bars: _bars,
                          symbol: _name,
                          period: periodLabels[_interval]!,
                          digits: _digits)),
                if (_error != null)
                  ColoredBox(
                      color: context.panel,
                      child: Center(
                          child: SingleChildScrollView(
                              child: Column(
                                  mainAxisSize: MainAxisSize.min,
                                  children: [
                            Text(_error!),
                            const SizedBox(height: 8),
                            TextButton(
                                onPressed: _restart, child: const Text('重试')),
                            if (_layout != null && !_clean)
                              TextButton(
                                  onPressed: () => _restart(clean: true),
                                  child: const Text('使用默认布局打开'))
                          ])))),
                if (_drawing != null && !busy)
                  Positioned(
                      left: 8,
                      top: 8,
                      child: Material(
                          color: context.strip,
                          borderRadius: BorderRadius.circular(6),
                          child: TextButton.icon(
                              icon: const Icon(Icons.close, size: 16),
                              label: Text('结束${_drawing!}'),
                              onPressed: () {
                                setState(() => _drawing = null);
                                _run("window.chartTool?.('draw','cursor')");
                              })))
              ])),
          ChartTools(
              ready: _ready && _error == null, style: _style, onTool: _tool),
          if (!expanded)
            QuoteFrame(
                listenable: widget.book.frames,
                builder: (context, _) => _ticketBar(context))
        ])));
  }
}
