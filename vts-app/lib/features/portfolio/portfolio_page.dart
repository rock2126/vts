import 'dart:async';

import 'package:flutter/material.dart';
import 'package:intl/intl.dart';

import '../../core/models/order_identity.dart';
import '../../core/network/vts_api_client.dart';
import '../../core/theme/app_theme.dart';
import '../home/assets_page.dart';
import '../markets/market_book.dart';
import '../markets/symbol_list.dart';
import 'order_action_page.dart';
import 'order_row.dart';
import 'portfolio_tab.dart';

class PortfolioPage extends StatefulWidget {
  const PortfolioPage(
      {required this.api,
      required this.account,
      required this.hidden,
      required this.summary,
      required this.refresh,
      required this.onNew,
      this.openChart,
      this.initialTab = PortfolioTab.positions,
      super.key});
  final VtsApiClient api;
  final TradingAccount account;
  final bool hidden;
  final PortfolioTab initialTab;
  final Widget summary;
  final Future<void> Function() refresh;
  final VoidCallback onNew;
  final ValueChanged<Instrument>? openChart;
  @override
  State<PortfolioPage> createState() => _PortfolioPageState();
}

class _PortfolioPageState extends State<PortfolioPage> {
  static const _tabs = PortfolioTab.values;
  static const _ranges = {0: '全部时间', 1: '今天', 7: '近 7 天', 30: '近 30 天'};
  static const _size = 30;
  late int _index = widget.initialTab.index;
  String get _kind => _tabs[_index].label;
  int _revision = 0, _page = 0, _days = 0;
  String _query = '';
  bool _busy = false, _failed = false, _more = false, _appendFailed = false;
  List<Instrument> _rows = const [];
  Future<void>? _pending;
  bool get _filtered => _query.isNotEmpty || _days != 0;

  @override
  void initState() {
    super.initState();
    widget.account.snapshot.addListener(_onSnapshot);
    _onSnapshot();
  }

  @override
  void dispose() {
    widget.account.snapshot.removeListener(_onSnapshot);
    super.dispose();
  }

  @override
  void didUpdateWidget(PortfolioPage oldWidget) {
    super.didUpdateWidget(oldWidget);
    if (widget.account != oldWidget.account) {
      oldWidget.account.snapshot.removeListener(_onSnapshot);
      widget.account.snapshot.addListener(_onSnapshot);
      _reset();
    }
  }

  void _reset() {
    _rows = const [];
    _query = '';
    _days = 0;
    _page = 0;
    _more = false;
    _pending = _load();
  }

  void _onSnapshot() {
    if (_index >= 2 && _page > 1 && !_failed) return;
    _pending = _load();
  }

  Future<void> _refresh() async {
    final before = widget.account.snapshot.value;
    await widget.refresh();
    if (!mounted) return;
    if (identical(before, widget.account.snapshot.value) || _page > 1) {
      _pending = _load();
    }
    await _pending;
  }

  Future<void> _load({bool append = false}) async {
    if (append && (_busy || !_more)) return;
    final revision = ++_revision;
    final account = widget.account;
    final id = account.id;
    final index = _index;
    final page = append ? _page + 1 : 1;
    setState(() {
      _busy = true;
      _failed = _appendFailed = false;
    });
    try {
      List<Instrument> items;
      int? total;
      if (index == 0) {
        final snapshot = account.snapshot.value;
        if (snapshot == null) return;
        items = await snapshot;
      } else {
        final date = DateFormat('yyyy-MM-dd');
        final now = DateTime.now();
        final first = DateTime(now.year, now.month, now.day - _days + 1);
        final resource = index == 2 ? 'bgaOrderPage' : 'orderPage';
        final data = await widget.api
            .getJson('/api/trade-core/coreApi/orders/$resource', query: {
          'accountId': id,
          'status': _tabs[index].status,
          'orderByField': index >= 2 ? 'finishTime' : 'createTime',
          'orderBy': 'DESC',
          'current': page,
          'size': _size,
          if (_query.isNotEmpty) 'symbol': _query,
          if (_days > 0) ...{
            'startTime': '${date.format(first)} 00:00:00',
            'endTime': '${date.format(now)} 23:59:59'
          }
        });
        final records = data['records'] ?? data['value'];
        if (records is! List) throw const FormatException();
        items = records.map((r) => Instrument.from(r as Map)).toList();
        total = int.tryParse('${data['total']}');
      }
      if (!mounted || revision != _revision || widget.account != account) {
        return;
      }
      if (items.any((row) => !orderBelongsTo(row, id))) {
        throw const FormatException('账户不匹配');
      }
      final seen = <String>{};
      final merged = <Instrument>[
        for (final r in [if (append) ..._rows, ...items])
          if (r['id'] == null || seen.add('${r['id']}')) r
      ];
      setState(() {
        _rows = merged;
        _page = page;
        _more = index != 0 &&
            items.isNotEmpty &&
            (total != null ? merged.length < total : items.length >= _size);
      });
    } catch (_) {
      if (!mounted || revision != _revision) return;
      setState(() {
        if (append) {
          _appendFailed = true;
        } else {
          _rows = const [];
          _failed = true;
          _more = false;
        }
      });
    } finally {
      if (mounted && revision == _revision) setState(() => _busy = false);
    }
  }

  Future<void> _action(Instrument row) async {
    if (_busy || _failed || _index >= 2 || !_rows.contains(row)) return;
    final page = OrderActionPage(
        api: widget.api,
        accountId: widget.account.id,
        account: widget.account,
        order: row,
        kind: _kind);
    await Navigator.of(context)
        .push<bool>(MaterialPageRoute(builder: (_) => page));
    if (mounted) await _refresh();
  }

  Future<void> _filter() async {
    final values = await showModalBottomSheet<(String, int)>(
        context: context,
        showDragHandle: true,
        isScrollControlled: true,
        useSafeArea: true,
        builder: (_) => _Filters(
            symbol: _query,
            days: _days,
            ranges: _ranges,
            timeLabel: _index == 2 ? '开仓时间' : '委托时间'));
    if (!mounted || values == null) return;
    setState(() {
      _resetWith(values.$1, values.$2);
    });
  }

  void _resetWith(String symbol, int days) {
    _query = symbol;
    _days = days;
    _rows = const [];
    _page = 0;
    _more = false;
    _pending = _load();
  }

  @override
  Widget build(BuildContext context) {
    return RefreshIndicator(
        onRefresh: _refresh,
        child: CustomScrollView(
            physics: const AlwaysScrollableScrollPhysics(),
            slivers: [
              SliverToBoxAdapter(
                  child: Padding(
                      padding: const EdgeInsets.fromLTRB(12, 10, 12, 10),
                      child: widget.summary)),
              SliverToBoxAdapter(
                  child: ColoredBox(
                      color: context.panel,
                      child: Row(children: [
                        Expanded(
                            child: DefaultTabController(
                                length: _tabs.length,
                                initialIndex: _index,
                                child: TabBar(
                                    labelPadding: const EdgeInsets.symmetric(
                                        horizontal: 4),
                                    labelStyle: const TextStyle(
                                        fontSize: 14,
                                        fontWeight: FontWeight.w600),
                                    onTap: (i) {
                                      if (_index != i) {
                                        setState(() {
                                          _index = i;
                                          _reset();
                                        });
                                      }
                                    },
                                    tabs: [
                                      for (final tab in _tabs)
                                        Tab(
                                            child: FittedBox(
                                                fit: BoxFit.scaleDown,
                                                child: Text(tab.label)))
                                    ]))),
                        if (_index == 0)
                          IconButton(
                              tooltip: '新订单',
                              onPressed: widget.onNew,
                              icon: const Icon(Icons.add))
                        else
                          IconButton(
                              tooltip: '筛选记录',
                              onPressed: _filter,
                              icon: Icon(Icons.filter_list,
                                  color: _filtered
                                      ? context.palette.primary
                                      : null))
                      ]))),
              if (_filtered)
                SliverToBoxAdapter(
                    child: ListTile(
                        title: Text(
                            [
                              if (_query.isNotEmpty) _query,
                              if (_days > 0)
                                '${_index == 2 ? "开仓" : "委托"} · ${_ranges[_days]}'
                            ].join('  '),
                            style: const TextStyle(fontSize: 13)),
                        trailing: IconButton(
                            tooltip: '清除筛选',
                            onPressed: () => _resetWith('', 0),
                            icon: const Icon(Icons.close, size: 19)))),
              SliverToBoxAdapter(
                  child: SizedBox(
                      height: 2,
                      child: _busy ? const LinearProgressIndicator() : null)),
              if (_failed)
                SliverToBoxAdapter(
                    child: TextButton(
                        onPressed: _refresh, child: Text('$_kind加载失败，点击重试')))
              else if (!_busy && _rows.isEmpty)
                SliverToBoxAdapter(
                    child: Padding(
                        padding: const EdgeInsets.all(28),
                        child: Column(children: [
                          Icon(Icons.receipt_long_outlined,
                              size: 39, color: context.muted),
                          const SizedBox(height: 12),
                          Text(_filtered ? '没有符合条件的记录' : '暂无$_kind记录'),
                          const SizedBox(height: 15),
                          if (_filtered)
                            TextButton(
                                onPressed: () => _resetWith('', 0),
                                child: const Text('清除筛选条件'))
                          else
                            FilledButton.icon(
                                onPressed: widget.onNew,
                                icon: const Icon(Icons.add),
                                label: const Text('前往交易'))
                        ])))
              else
                SliverList.builder(
                    itemCount: _rows.length,
                    itemBuilder: (_, i) {
                      final row = _rows[i];
                      return Column(
                          key: ValueKey(
                              '${widget.account.id}/$_kind/${row['id'] ?? i}'),
                          children: [
                            OrderRow(
                                row: row,
                                kind: _kind,
                                account: widget.account,
                                hidden: widget.hidden,
                                chart: widget.openChart == null
                                    ? null
                                    : () => widget.openChart!(row),
                                action: _busy ? null : () => _action(row)),
                            const Divider(indent: 14)
                          ]);
                    }),
              if (_more)
                SliverToBoxAdapter(
                    child: TextButton(
                        onPressed: _busy ? null : () => _load(append: true),
                        child: Text(_appendFailed
                            ? '加载失败，点击重试'
                            : _busy
                                ? '正在加载…'
                                : '加载更多'))),
              const SliverToBoxAdapter(child: SizedBox(height: 20))
            ]));
  }
}

class _Filters extends StatefulWidget {
  const _Filters(
      {required this.symbol,
      required this.days,
      required this.ranges,
      required this.timeLabel});
  final String symbol, timeLabel;
  final int days;
  final Map<int, String> ranges;
  @override
  State<_Filters> createState() => _FiltersState();
}

class _FiltersState extends State<_Filters> {
  late int days = widget.days;
  late final symbol = TextEditingController(text: widget.symbol);
  @override
  void dispose() {
    symbol.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => SafeArea(
      child: SingleChildScrollView(
          padding: EdgeInsets.fromLTRB(
              16, 0, 16, MediaQuery.viewInsetsOf(context).bottom + 20),
          child: Column(
              crossAxisAlignment: CrossAxisAlignment.stretch,
              mainAxisSize: MainAxisSize.min,
              children: [
                const Text('筛选记录',
                    style:
                        TextStyle(fontWeight: FontWeight.bold, fontSize: 19)),
                const SizedBox(height: 14),
                TextField(
                    controller: symbol,
                    autocorrect: false,
                    enableSuggestions: false,
                    decoration: const InputDecoration(
                        labelText: '品种代码', hintText: 'EURUSD')),
                const SizedBox(height: 14),
                Text(widget.timeLabel),
                const SizedBox(height: 6),
                Wrap(spacing: 8, children: [
                  for (final e in widget.ranges.entries)
                    ChoiceChip(
                        showCheckmark: false,
                        label: Text(e.value),
                        selected: days == e.key,
                        onSelected: (_) => setState(() => days = e.key))
                ]),
                const SizedBox(height: 20),
                FilledButton(
                    onPressed: () =>
                        Navigator.pop(context, (searchKey(symbol.text), days)),
                    child: const Text('应用筛选'))
              ])));
}
