import '../home/dashboard.dart';
import '../insights/insights_repository.dart';
import 'dart:async';
import 'dart:convert';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'quote_view.dart';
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
      this.dashboard = false,
      this.insights,
      this.onTrade,
      this.onAccount,
      super.key});

  final MarketRepository repository;
  final VtsApiClient api;
  final String accountId;
  final String userId;
  final bool dashboard;
  final InsightsRepository? insights;
  final VoidCallback? onTrade, onAccount;

  @override
  State<MarketsPage> createState() => _MarketsPageState();
}

class _MarketsPageState extends State<MarketsPage> with WidgetsBindingObserver {
  late Future<List<Map<String, dynamic>>> _future = _loadSymbols();

  Future<List<Map<String, dynamic>>> _loadSymbols() async {
    final batch = ++_batch;
    final account = widget.accountId;
    if (account.isEmpty) return [];
    final symbols = await widget.repository.symbols(account);
    if (!mounted || batch != _batch || widget.accountId != account) return [];
    if (symbols.isEmpty) {
      _retry?.cancel();
      _stream?.dispose();
      _stream = null;
      _quotes.clear();
    } else {
      unawaited(_connect(symbols));
    }
    return symbols;
  }

  void _reloadSymbols() {
    setState(() {
      _future = _loadSymbols();
    });
  }

  int _batch = 0;
  String _query = '';
  final Map<String, QuoteTick> _quotes = {};
  QuoteStream? _stream;
  final _ticks = StreamController<QuoteTick>.broadcast();
  Timer? _retry;
  Timer? _reconcile;
  bool _refreshing = false;
  bool _dirty = false;

  // Frames can arrive out of order and lists in them are capped. Re-read the
  // authenticated snapshot instead of replacing a newer view with a partial one.
  void _changed() {
    if (!mounted) return;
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

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) {
      _changed();
      _retry?.cancel();
      _stream?.dispose();
      _stream = null;
      _quotes.clear();
      _reloadSymbols();
    }
  }

  @override
  void didUpdateWidget(MarketsPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.accountId != oldWidget.accountId ||
        widget.userId != oldWidget.userId) {
      _filter = "全部";
      _query = "";
      _search.clear();
      _readWatch();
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
    WidgetsBinding.instance.removeObserver(this);
    _reconcile?.cancel();
    _retry?.cancel();
    _stream?.dispose();
    _clock.cancel();
    _search.dispose();
    _ticks.close();
    super.dispose();
  }

  Future<void> _connect(List<Map<String, dynamic>> symbols) async {
    final websocketUrl = widget.api.websocketUrl;
    final token = widget.api.accessToken;
    if (websocketUrl == null || websocketUrl.isEmpty || token == null) {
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
      _retry = Timer(const Duration(seconds: 5), () => _connect(symbols));
    }

    stream.ticks.listen((tick) {
      if (mounted && _stream == stream) {
        final key = '${tick.group}/${tick.symbol}';
        // Never let a future timestamp pin a symbol ahead of subsequent ticks.
        if (!tick.live || (_quotes[key]?.timestamp ?? 0) > tick.timestamp!) {
          return;
        }
        _quotes[key] = tick;
        _ticks.add(tick);
      }
    }, onError: (Object _) => retry(), onDone: retry);
    final topics = symbols
        .map((row) =>
            '/${VtsApiClient.tenantId}/symbol/${row['symbol']}/${row['accountGroupId']}')
        .join(',');
    try {
      await stream.connect(topics, accountId: widget.accountId, onTrade: (_) {
        if (mounted && _stream == stream) _changed();
      });
      if (reconnecting && mounted && _stream == stream) _changed();
    } catch (_) {
      retry();
    }
  }

  final _search = TextEditingController();
  final _storage = const FlutterSecureStorage();
  String _filter = '全部';
  Set<String> _watch = {};
  bool _reading = true;
  Future<void> _pending = Future.value();
  String get _watchKey =>
      'markets.v1.${VtsApiClient.tenantId}.${widget.userId}.${widget.accountId}';
  static const _names = {
    '30': '外汇',
    '20': '商品',
    '40': '指数',
    '50': '股票',
    '10': '加密'
  };
  void _readWatch() {
    final key = _watchKey;
    _watch = {};
    _reading = true;
    _pending = _pending.then((_) => _restoreWatch(key));
  }

  Future<void> _restoreWatch(String key) async {
    if (!mounted || key != _watchKey) return;
    try {
      final value = await _storage.read(key: key);
      if (mounted && key == _watchKey && value != null) {
        _watch = (jsonDecode(value) as List).cast<String>().toSet();
      }
    } catch (_) {
      if (mounted && key == _watchKey) {
        ScaffoldMessenger.of(context)
            .showSnackBar(const SnackBar(content: Text('自选读取失败，请重试')));
        return;
      }
    }
    if (mounted && key == _watchKey) setState(() => _reading = false);
  }

  void _toggle(String name) {
    final key = _watchKey;
    _pending = _pending.then((_) => _saveWatch(key, name));
  }

  Future<void> _saveWatch(String key, String name) async {
    if (!mounted || key != _watchKey) return;
    if (_reading) await _restoreWatch(key);
    if (!mounted || key != _watchKey || _reading) return;
    final next = {..._watch};
    if (!next.add(name)) next.remove(name);

    try {
      await _storage.write(key: key, value: jsonEncode(next.toList()));
      if (mounted && key == _watchKey) setState(() => _watch = next);
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context)
            .showSnackBar(const SnackBar(content: Text('保存自选失败，请重试')));
      }
    }
  }

  late final Timer _clock;
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _readWatch();
    _clock = Timer.periodic(const Duration(seconds: 1), (_) {
      if (mounted) {
        widget.repository.account?.revalue(_quotes);
        setState(() {});
      }
    });
  }

  void _show(Map<String, dynamic> row,
      {bool details = false, String? interval}) {
    final ticks = _quotesFor(row);
    final quote = _quotes[_key(row)];
    Navigator.of(context).push(MaterialPageRoute(
        builder: (_) => details
            ? InstrumentPage(
                api: widget.api,
                repository: widget.repository,
                symbol: row,
                accountId: widget.accountId,
                ticks: ticks,
                initialQuote: quote)
            : ChartPage(
                initialInterval: interval,
                api: widget.api,
                repository: widget.repository,
                symbol: row,
                accountId: widget.accountId,
                ticks: ticks,
                initialQuote: quote)));
  }

  @override
  Widget build(BuildContext context) => Material(
      color: Colors.white,
      child: FutureBuilder<List<Map<String, dynamic>>>(
          future: _future,
          builder: (context, snapshot) {
            if (snapshot.connectionState == ConnectionState.waiting) {
              return const Center(child: CircularProgressIndicator());
            }
            if (snapshot.hasError) {
              return _ErrorCard(error: snapshot.error!, retry: _reloadSymbols);
            }
            final rows = snapshot.data ?? [];
            if (widget.dashboard) {
              return Dashboard(
                  api: widget.api,
                  insights: widget.insights!,
                  rows: rows,
                  accountId: widget.accountId,
                  quote: (r) => _quotes[_key(r)],
                  open: _show,
                  trade: widget.onTrade!,
                  switchAccount: widget.onAccount!,
                  refresh: () async {
                    _reloadSymbols();
                    try {
                      await _future;
                    } catch (_) {}
                  });
            }
            final labels = [
              '全部',
              '自选',
              ..._names.entries
                  .where((e) => rows.any((s) => '${s['classify']}' == e.key))
                  .map((e) => e.value)
            ];
            final visible = rows.where((row) {
              final name = '${row['symbol']}';
              if (_filter == '自选' && !_watch.contains(name)) return false;
              if (_filter != '全部' &&
                  _filter != '自选' &&
                  _names['${row['classify']}'] != _filter) {
                return false;
              }
              return '$name ${row['remark'] ?? ''} ${row['alias'] ?? ''}'
                  .toUpperCase()
                  .contains(_query);
            }).toList();
            final active = _quotes.values.any((q) => q.live);
            return Column(children: [
              Padding(
                  padding: const EdgeInsets.fromLTRB(16, 12, 16, 8),
                  child: Row(children: [
                    const Text('交易行情',
                        style: TextStyle(
                            fontSize: 19,
                            fontWeight: FontWeight.w700,
                            color: ink)),
                    const Spacer(),
                    Icon(Icons.circle,
                        size: 8, color: active ? upColor : muted),
                    const SizedBox(width: 6),
                    Text(
                        active
                            ? '实时行情'
                            : _retry?.isActive == true
                                ? '重新连接中'
                                : '等待报价',
                        style: const TextStyle(fontSize: 12, color: muted)),
                    const SizedBox(width: 12),
                    Text('${rows.length} 个品种',
                        style: const TextStyle(fontSize: 12, color: muted)),
                  ])),
              Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 16),
                  child: TextField(
                      controller: _search,
                      onChanged: (s) =>
                          setState(() => _query = s.trim().toUpperCase()),
                      decoration: InputDecoration(
                          filled: true,
                          fillColor: const Color(0xfff2f4f7),
                          hintText: '搜索代码或品种名称',
                          hintStyle:
                              const TextStyle(fontSize: 14, color: muted),
                          prefixIcon: const Icon(Icons.search, size: 20),
                          suffixIcon: _query.isEmpty
                              ? null
                              : IconButton(
                                  onPressed: () {
                                    _search.clear();
                                    setState(() => _query = '');
                                  },
                                  icon: const Icon(Icons.close, size: 18)),
                          isDense: true,
                          contentPadding:
                              const EdgeInsets.symmetric(vertical: 10),
                          border: OutlineInputBorder(
                              borderSide: BorderSide.none,
                              borderRadius: BorderRadius.circular(10))))),
              SizedBox(
                  height: 48,
                  child: ListView(
                      scrollDirection: Axis.horizontal,
                      padding: const EdgeInsets.symmetric(horizontal: 8),
                      children: [
                        for (final name in labels)
                          InkWell(
                              onTap: () => setState(() => _filter = name),
                              child: Container(
                                  alignment: Alignment.center,
                                  padding: const EdgeInsets.symmetric(
                                      horizontal: 11),
                                  decoration: BoxDecoration(
                                      border: Border(
                                          bottom: BorderSide(
                                              width: 2.5,
                                              color: name == _filter
                                                  ? Theme.of(context)
                                                      .colorScheme
                                                      .primary
                                                  : Colors.transparent))),
                                  child: Text(name,
                                      style: TextStyle(
                                          fontWeight: name == _filter
                                              ? FontWeight.w700
                                              : FontWeight.w500,
                                          color: name == _filter ? ink : muted,
                                          fontSize: 15))))
                      ])),
              const ColoredBox(
                  color: Color(0xfff7f8fa),
                  child: Padding(
                      padding: EdgeInsets.fromLTRB(48, 9, 12, 9),
                      child: DefaultTextStyle(
                          style: TextStyle(fontSize: 11, color: muted),
                          child: Row(children: [
                            Expanded(flex: 32, child: Text('品种 / 较开盘')),
                            Expanded(
                                flex: 26, child: Center(child: Text('卖出'))),
                            Expanded(
                                flex: 16, child: Center(child: Text('点差'))),
                            Expanded(flex: 26, child: Center(child: Text('买入')))
                          ])))),
              Expanded(
                  child: RefreshIndicator(
                      onRefresh: () async {
                        _reloadSymbols();
                        try {
                          await _future;
                        } catch (_) {/* FutureBuilder presents the error. */}
                      },
                      child: ListView.separated(
                          physics: const AlwaysScrollableScrollPhysics(),
                          itemCount: visible.isEmpty ? 1 : visible.length,
                          separatorBuilder: (_, __) => const Divider(
                              height: 1, indent: 48, color: Color(0xffeef0f4)),
                          itemBuilder: (_, i) {
                            if (visible.isEmpty) {
                              return Padding(
                                  padding: const EdgeInsets.all(32),
                                  child: Center(
                                      child: Text(_query.isNotEmpty
                                          ? '没有匹配的品种'
                                          : _filter == '自选'
                                              ? '在行情列表点星标，添加自选品种'
                                              : '暂无可用品种')));
                            }
                            final row = visible[i];
                            return MarketRow(
                                row: row,
                                quote: _quotes[_key(row)],
                                starred: _watch.contains(row['symbol']),
                                toggle: () => _toggle('${row['symbol']}'),
                                open: () => _show(row),
                                details: () => _show(row, details: true));
                          })))
            ]);
          }));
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
