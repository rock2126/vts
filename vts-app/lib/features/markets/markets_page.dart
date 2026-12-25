import 'dart:async';
import 'dart:convert';

import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:webview_flutter/webview_flutter.dart' show WebViewPlatform;

import '../../core/network/vts_api_client.dart';
import '../../core/theme/app_theme.dart';
import '../home/dashboard.dart';
import '../insights/insights_repository.dart';
import '../portfolio/portfolio_tab.dart';
import 'chart_page.dart';
import 'chart_workspace.dart';
import 'instrument_page.dart';
import 'market_board.dart';
import 'market_book.dart';
import 'market_repository.dart';
import 'market_session.dart';
import 'quote_stream.dart';
import 'trade_page.dart';

class MarketsPage extends StatefulWidget {
  const MarketsPage(
      {required this.repository,
      required this.api,
      required this.accountId,
      required this.userId,
      this.dashboard = false,
      this.active = true,
      this.chart = false,
      this.fullChart = false,
      this.showChart,
      this.exitChart,
      this.expandChart,
      this.insights,
      this.onTrade,
      this.onReview,
      this.onAccount,
      this.accountSummary,
      super.key});

  final MarketRepository repository;
  final VtsApiClient api;
  final String accountId, userId;
  final bool dashboard, active, chart, fullChart;
  final VoidCallback? showChart, exitChart, expandChart;
  final InsightsRepository? insights;
  final VoidCallback? onTrade, onAccount;
  final ValueChanged<PortfolioTab>? onReview;
  final Widget? accountSummary;

  @override
  State<MarketsPage> createState() => MarketsPageState();
}

class MarketsPageState extends State<MarketsPage> with WidgetsBindingObserver {
  MarketBook _book = MarketBook();
  late ChartWorkspace _charts = ChartWorkspace(_watchKey);
  QuoteStream? _stream;
  Timer? _retry, _reconcile, _warmup, _retrySymbols;
  int? _loadingBatch;
  Instrument? _chart;
  late Future<RecentChart?> _restoreChart;
  RecentChart? _recent;
  String? _interval;
  int _selection = 0;
  late final Timer _clock;
  int _batch = 0;
  bool _refreshing = false,
      _dirty = false,
      _failed = false,
      _loaded = false,
      _visitedHome = false,
      _visitedBoard = false;
  bool _foreground = true;
  DateTime? _checked;
  int? _checking;

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _readWatch();
    _loadSymbols();
    _clock = Timer.periodic(const Duration(seconds: 1), (_) {
      if (!_foreground) return;
      final now = DateTime.now();
      _book.pulse(now);
      widget.repository.account?.revalue(_book.quotes);
      if (!_failed &&
          _book.rows.isNotEmpty &&
          (_checked == null || now.difference(_checked!).inSeconds >= 60)) {
        _calendar(_batch);
      }
    });
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _clock.cancel();
    _stop();
    _charts.dispose();
    _book.dispose();
    super.dispose();
  }

  @override
  void didUpdateWidget(MarketsPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.accountId != oldWidget.accountId ||
        widget.userId != oldWidget.userId) {
      _stop();
      _charts.dispose();
      _book.dispose();
      _book = MarketBook();
      _charts = ChartWorkspace(_watchKey);
      _loaded = _failed = _visitedBoard = _visitedHome = false;
      _chart = null;
      _interval = null;
      _selection++;
      _readWatch();
      _loadSymbols();
    } else if (widget.chart && !oldWidget.chart) {
      _selectDefaultChart();
    }
  }

  void _selectDefaultChart() {
    if (_chart != null || _book.rows.isEmpty) return;
    final recent = _recent;
    if (recent != null) {
      _chart = _book.rows
          .where((row) => instrumentKey(row) == recent.instrument)
          .firstOrNull;
      if (_chart != null) {
        _interval = recent.interval;
        return;
      }
    }
    final byName = {for (final row in _book.rows) row['symbol']: row};
    _chart = byName[_book.watch.value.firstOrNull] ??
        byName['XAUUSD'] ??
        _book.rows.first;
  }

  // Once quotes are visible, idle-load one real chart in this account.
  // The same controller stays mounted for later visits and symbol changes.
  void _warmChart() {
    if (_chart != null ||
        widget.showChart == null ||
        _book.rows.isEmpty ||
        WebViewPlatform.instance == null) {
      return;
    }
    _warmup?.cancel();
    _warmup = Timer(const Duration(milliseconds: 1100), () {
      if (!mounted ||
          !_foreground ||
          !widget.active ||
          _chart != null ||
          ModalRoute.isCurrentOf(context) == false) {
        return;
      }
      setState(_selectDefaultChart);
    });
  }

  void _stop() {
    _batch++;
    _retrySymbols?.cancel();
    _warmup?.cancel();
    _reconcile?.cancel();
    _retry?.cancel();
    _stream?.dispose();
    _stream = null;
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.paused ||
        state == AppLifecycleState.detached) {
      _foreground = false;
      _stop();
      _book.connection(retry: true);
      _book.calendar({});
    } else if (state == AppLifecycleState.resumed && !_foreground) {
      _foreground = true;
      _book.connection(retry: true);
      _changed();
      _loadSymbols();
    }
  }

  Future<void> _loadSymbols({int attempt = 0}) async {
    if (!_foreground || _loadingBatch == _batch) return;
    _retrySymbols?.cancel();
    final batch = ++_batch;
    _loadingBatch = batch;
    if (_failed && mounted) setState(() {});

    try {
      final symbols = widget.accountId.isEmpty
          ? <Instrument>[]
          : await widget.repository.symbols(widget.accountId);
      if (!mounted || batch != _batch) return;
      if (_chart == null && symbols.isNotEmpty) {
        final recent = await _restoreChart;
        if (!mounted || batch != _batch) return;
        _recent = recent;
      }
      _book.replace(symbols);
      if (_chart != null) {
        final key = instrumentKey(_chart!);
        _chart = symbols.where((row) => instrumentKey(row) == key).firstOrNull;
        if (_chart == null) _interval = null;
      }
      if (widget.chart) {
        _selectDefaultChart();
      } else {
        _warmChart();
      }
      _retry?.cancel();
      if (symbols.isEmpty) {
        _stream?.dispose();
        _stream = null;
      } else {
        unawaited(_calendar(batch));
        unawaited(_connect());
      }
      setState(() {
        _loaded = true;
        _failed = false;
      });
    } catch (error) {
      if (!mounted || batch != _batch) return;
      _retry?.cancel();
      _stream?.dispose();
      _stream = null;
      _book.connection(retry: true);
      _book.calendar({});
      widget.repository.account?.revalue({});
      final transient = error is VtsApiException && error.temporary;
      if (!transient) {
        _book.replace([]);
        _loaded = false;
        _chart = null;
        _interval = null;
      }
      final delay =
          error is VtsApiException ? error.delayForRead(attempt) : null;
      if (delay != null) {
        _retrySymbols = Timer(delay, () {
          if (mounted && _foreground && batch == _batch) {
            _loadSymbols(attempt: attempt + 1);
          }
        });
      }
      setState(() => _failed = true);
    } finally {
      if (batch == _batch) _loadingBatch = null;
    }
  }

  Future<void> _calendar(int batch) async {
    if (_checking == batch || _book.rows.isEmpty) return;
    _checking = batch;
    _checked = DateTime.now();
    final names = _book.rows.map((row) => '${row['symbol']}').toSet().toList();
    final allowed = <String, bool>{};
    final statuses = <String, SymbolHolidayStatus>{};
    try {
      for (int i = 0; i < names.length; i += 64) {
        final slice = names.skip(i).take(64);
        final data = await widget.repository.holiday(slice.join(','));
        if (!mounted || batch != _batch) return;
        for (final name in slice) {
          final parsed = SymbolHolidayStatus.tryParse(data[name]);
          if (parsed != null) {
            allowed[name] = parsed.tradingAllowed;
            statuses[name] = parsed;
          }
        }
      }
    } catch (_) {
      // A failed calendar check must not unlock trading.
    } finally {
      if (_checking == batch) _checking = null;
    }
    if (!mounted || batch != _batch) return;
    _book.calendar(allowed, holidayStatuses: statuses);
    if (allowed.length != names.length) {
      _checked = DateTime.now().subtract(const Duration(seconds: 45));
    }
  }

  // Notifications are incomplete, unordered hints. Read one authoritative
  // account snapshot after a burst, including a follow-up if another arrived.
  void _changed() {
    if (!mounted || !_foreground) return;
    _dirty = true;
    if (_refreshing || _reconcile?.isActive == true) return;
    _reconcile = Timer(const Duration(milliseconds: 180), () async {
      if (!mounted) return;
      _dirty = false;
      _refreshing = true;
      try {
        await widget.repository.refreshAccount?.call();
      } finally {
        _refreshing = false;
        if (_dirty) _changed();
      }
    });
  }

  Future<void> _connect() async {
    final websocketUrl = widget.api.websocketUrl;
    final token = widget.api.accessToken;
    if (websocketUrl == null ||
        websocketUrl.isEmpty ||
        token == null ||
        !_foreground) {
      return;
    }
    final reconnecting = _stream != null;
    _retry?.cancel();
    _stream?.dispose();
    final stream = QuoteStream(
        websocketUrl: websocketUrl, userId: widget.userId, token: token);
    _stream = stream;
    void retry() {
      if (!mounted || _stream != stream || (_retry?.isActive ?? false)) return;
      _book.connection(retry: true);
      widget.repository.account?.revalue({});
      _retry = Timer(const Duration(seconds: 5), _connect);
    }

    stream.ticks.listen((tick) {
      if (mounted && _stream == stream) _book.accept(tick);
    }, onError: (Object _) => retry(), onDone: retry);
    final topics = _book.rows
        .map((row) =>
            '/${VtsApiClient.tenantId}/symbol/${row['symbol']}/${row['accountGroupId']}')
        .join(',');
    try {
      await stream.connect(topics, accountId: widget.accountId, onTrade: (_) {
        if (mounted && _stream == stream) _changed();
      });
      if (!mounted || _stream != stream) return;
      _book.connection(retry: false);
      if (reconnecting) _changed();
    } catch (_) {
      retry();
    }
  }

  final _storage = const FlutterSecureStorage();
  Future<void> _pending = Future.value();
  bool _reading = true;
  String get _watchKey =>
      'markets.v1.${VtsApiClient.tenantId}.${widget.userId}.${widget.accountId}';
  void _readWatch() {
    _recent = null;
    _restoreChart = _charts
        .recent()
        .timeout(const Duration(milliseconds: 600), onTimeout: () => null);
    _reading = true;
    final key = _watchKey;
    _pending = _pending.then((_) => _restoreWatch(key));
  }

  Future<void> _restoreWatch(String key) async {
    if (!mounted || key != _watchKey) return;
    try {
      final value = await _storage.read(key: key);
      if (!mounted || key != _watchKey) return;
      _book.watch.value = value == null
          ? <String>{}
          : (jsonDecode(value) as List).cast<String>().toSet();
      _reading = false;
    } catch (_) {
      if (mounted && key == _watchKey) _notice('自选读取失败，请重试');
    }
  }

  void _toggle(String name) => _writeWatch((next) {
        if (!next.add(name)) next.remove(name);
        return next;
      });
  void _writeWatch(Set<String> Function(Set<String>) edit) {
    final key = _watchKey;
    _pending = _pending.then((_) async {
      if (!mounted || key != _watchKey) return;
      if (_reading) await _restoreWatch(key);
      if (!mounted || key != _watchKey || _reading) return;
      final next = edit({..._book.watch.value});
      try {
        await _storage.write(key: key, value: jsonEncode(next.toList()));
        if (mounted && key == _watchKey) _book.watch.value = next;
      } catch (_) {
        if (mounted && key == _watchKey) _notice('保存自选失败，请重试');
      }
    });
  }

  void _notice(String text) =>
      ScaffoldMessenger.of(context).showSnackBar(SnackBar(content: Text(text)));

  void openPosition(Instrument order) {
    final group = order['accountGroupId'];
    final rows = _book.rows.where((row) =>
        row['symbol'] == order['symbol'] &&
        (group == null || '$group' == '${row['accountGroupId']}'));
    if (rows.length != 1) {
      _notice('当前账户找不到对应品种，请刷新行情');
      return;
    }
    _show(rows.single);
  }

  void _show(Instrument row, {String? interval}) {
    FocusManager.instance.primaryFocus?.unfocus();
    if (widget.showChart == null) {
      Navigator.of(context).push(MaterialPageRoute<void>(
          builder: (_) => _chartPage(row, interval: interval)));
      return;
    }
    setState(() {
      _chart = row;
      _interval = interval;
      _selection++;
    });
    widget.showChart!();
  }

  Widget _chartPage(Instrument row, {String? interval}) {
    final embedded = widget.showChart != null;
    return ChartPage(
        workspace: _charts,
        api: widget.api,
        repository: widget.repository,
        symbol: row,
        initialInterval: interval,
        selection: _selection,
        visible: !embedded || widget.chart,
        expanded: widget.fullChart,
        onSelect: embedded ? _show : null,
        onExit: widget.exitChart,
        onExpand: widget.expandChart,
        book: _book,
        order: _order,
        toggle: _toggle);
  }

  void _order(Instrument row, String side) {
    final price = _book.price(row);
    if (!price.canOrder(side)) {
      _notice(price.session.closed
          ? price.session.description
          : !price.executable
              ? price.label
              : price.rules.restriction(side == 'BUY') ?? '该品种暂不可交易');
      return;
    }
    FocusManager.instance.primaryFocus?.unfocus();
    ScaffoldMessenger.of(context).hideCurrentSnackBar();
    final page = TradePage(
        onReview: widget.onReview,
        repository: widget.repository,
        symbol: price.row,
        accountId: widget.accountId,
        ticks: _book.ticks(price.row),
        book: _book,
        initialQuote: price.live,
        side: side);
    Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => page));
  }

  void _details(Instrument row) {
    final page = InstrumentPage(
        symbol: row,
        book: _book,
        chart: () {
          Navigator.pop(context);
          _show(row);
        },
        order: (s) => _order(row, s));
    Navigator.of(context).push(MaterialPageRoute<void>(builder: (_) => page));
  }

  @override
  Widget build(BuildContext context) {
    final retrying = _loadingBatch == _batch || _retrySymbols?.isActive == true;
    if (_failed && !_loaded && !widget.dashboard) {
      return Center(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
        Text(retrying ? '行情连接中断，正在重试' : '行情加载失败，请检查连接'),
        const SizedBox(height: 10),
        FilledButton(
            onPressed: _loadingBatch == _batch ? null : _loadSymbols,
            child: const Text('重新加载行情'))
      ]));
    }
    if (!_loaded && !widget.dashboard) {
      return const Center(child: CircularProgressIndicator());
    }
    _visitedHome |= widget.dashboard;
    _visitedBoard |= widget.active && !widget.dashboard && !widget.chart;
    final showChart = widget.active && widget.chart;
    // Android does not paint the platform texture of an offstage WebView.
    // Keep the single chart below an opaque board until it is selected.
    return Stack(fit: StackFit.expand, children: [
      if (_chart != null)
        ExcludeSemantics(
            excluding: !showChart,
            child: ExcludeFocus(
                excluding: !showChart,
                child: IgnorePointer(
                    ignoring: !showChart,
                    child: TickerMode(
                        enabled: showChart,
                        child: _chartPage(_chart!, interval: _interval)))))
      else if (widget.chart)
        Center(
            child: TextButton(
                onPressed: widget.exitChart, child: const Text('暂无可用图表，返回')))
      else
        const SizedBox.shrink(),
      Offstage(
          offstage: widget.chart,
          child: Material(
              color: context.panel,
              child: IndexedStack(index: widget.dashboard ? 0 : 1, children: [
                if (_visitedHome)
                  TickerMode(
                      enabled: widget.active && widget.dashboard,
                      child: Dashboard(
                          loading: !_loaded && (!_failed || retrying),
                          failed: _failed,
                          accountSummary:
                              widget.accountSummary ?? const SizedBox.shrink(),
                          api: widget.api,
                          insights: widget.insights!,
                          rows: _book.rows,
                          accountId: widget.accountId,
                          book: _book,
                          open: _show,
                          trade: widget.onTrade!,
                          switchAccount: widget.onAccount!,
                          refresh: _loadSymbols))
                else
                  const SizedBox.shrink(),
                if (_visitedBoard)
                  TickerMode(
                      enabled:
                          widget.active && !widget.dashboard && !widget.chart,
                      child: ValueListenableBuilder<Set<String>>(
                          valueListenable: _book.watch,
                          builder: (_, watch, __) => MarketBoard(
                              key: ValueKey(_watchKey),
                              book: _book,
                              watch: watch,
                              toggle: _toggle,
                              save: (next) => _writeWatch((_) => next),
                              open: _show,
                              details: _details,
                              order: _order,
                              refresh: _loadSymbols)))
                else
                  const SizedBox.shrink(),
              ]))),
      if (_failed && _loaded && !widget.dashboard)
        Positioned(
          left: 0,
          right: 0,
          bottom: 0,
          child: Material(
            color: Theme.of(context).colorScheme.errorContainer,
            child: TextButton.icon(
              onPressed: _loadingBatch == _batch ? null : _loadSymbols,
              icon: const Icon(Icons.wifi_off_outlined, size: 17),
              label: Text(retrying ? '行情连接中断，正在重试' : '行情连接中断，点此重试'),
            ),
          ),
        )
    ]);
  }
}
