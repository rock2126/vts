import 'package:flutter/material.dart';

import '../../core/theme/app_theme.dart';
import 'instrument_icon.dart';
import 'market_book.dart';
import 'quote_view.dart';

const marketGroups = {
  '30': '外汇',
  '20': '商品',
  '40': '指数',
  '50': '股票',
  '10': '加密'
};
const _labels = {
  'XAUUSD': '黄金',
  'XAGUSD': '白银',
  'UKOIL': '布伦特原油',
  'USOIL': '美原油',
  'BTC': '比特币',
  'ETH': '以太坊',
  'AAPL': '苹果',
  'NVDA': '英伟达',
  'MSFT': '微软',
  'AMZN': '亚马逊',
  'GOOG': '谷歌',
  'TSLA': '特斯拉',
  'META': 'Meta 平台',
  'AMD': '超威半导体',
  'NAS100': '纳斯达克 100',
  'US30': '道琼斯 30',
  'US500': '标普 500',
};
const _currencies = {
  'USD': '美元',
  'EUR': '欧元',
  'JPY': '日元',
  'CHF': '瑞郎',
  'GBP': '英镑',
  'AUD': '澳元',
  'CAD': '加元',
  'NZD': '纽元',
  'HKD': '港元',
  'CNH': '离岸人民币'
};
String symbolLabel(Instrument row) {
  final name = '${row['symbol']}';
  if (_labels.containsKey(name)) return _labels[name]!;
  if (name.length == 6) {
    final base = _currencies[name.substring(0, 3)];
    final quote = _currencies[name.substring(3)];
    if (base != null && quote != null) return '$base / $quote';
  }
  for (final value in [
    row['alias'],
    row['remark'],
    marketGroups['${row['classify']}']
  ]) {
    if (value is String && value.trim().isNotEmpty && value != name) {
      return value.trim();
    }
  }
  return name;
}

String searchKey(String input) =>
    input.toUpperCase().replaceAll(RegExp(r'[\s/／._-]+'), '');
List<Instrument> filterSymbols(
    List<Instrument> rows, Set<String> watch, String group, String input) {
  final query = searchKey(input);
  final matches = <Instrument>[];
  for (final row in rows) {
    final name = '${row['symbol']}';
    if (group == '自选' && !watch.contains(name)) continue;
    if (group != '自选' &&
        group != '全部' &&
        marketGroups['${row['classify']}'] != group) {
      continue;
    }
    if (query.isEmpty ||
        [name, symbolLabel(row), row['alias'], row['remark'], row['subSymbol']]
            .whereType<String>()
            .any((s) => searchKey(s).contains(query))) {
      matches.add(row);
    }
  }
  if (group == '自选') {
    final order = {for (final item in watch.indexed) item.$2: item.$1};
    matches.sort((a, b) => order[a['symbol']]!.compareTo(order[b['symbol']]!));
  } else if (query.isNotEmpty) {
    int rank(Instrument row) {
      final name = searchKey('${row['symbol']}');
      return name == query
          ? 0
          : name.startsWith(query)
              ? 1
              : 2;
    }

    matches.sort((a, b) => rank(a).compareTo(rank(b)));
  }
  return matches;
}

class SymbolSearch extends StatelessWidget {
  const SymbolSearch(
      {required this.controller,
      required this.changed,
      this.autofocus = false,
      super.key});
  final TextEditingController controller;
  final ValueChanged<String> changed;
  final bool autofocus;
  @override
  Widget build(BuildContext context) => TextField(
      controller: controller,
      onChanged: changed,
      autofocus: autofocus,
      autocorrect: false,
      enableSuggestions: false,
      textInputAction: TextInputAction.search,
      decoration: InputDecoration(
          hintText: '搜索品种，例如 EUR/USD、黄金',
          hintStyle: TextStyle(fontSize: 14, color: context.muted),
          prefixIcon: const Icon(Icons.search, size: 21),
          suffixIcon: controller.text.isEmpty
              ? null
              : IconButton(
                  tooltip: '清空搜索',
                  icon: const Icon(Icons.close, size: 18),
                  onPressed: () {
                    controller.clear();
                    changed('');
                  }),
          isDense: true,
          contentPadding: const EdgeInsets.symmetric(vertical: 10)));
}

class SymbolPicker extends StatefulWidget {
  const SymbolPicker(
      {required this.book,
      required this.selected,
      required this.watch,
      super.key});
  final MarketBook book;
  final Instrument selected;
  final Set<String> watch;
  @override
  State<SymbolPicker> createState() => _SymbolPickerState();
}

class _SymbolPickerState extends State<SymbolPicker> {
  final _query = TextEditingController();
  @override
  void dispose() {
    _query.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final list =
        filterSymbols(widget.book.rows, widget.watch, '全部', _query.text);
    if (_query.text.isEmpty) {
      final fav = filterSymbols(list, widget.watch, '自选', '');
      list.removeWhere(fav.contains);
      list.insertAll(0, fav);
    }
    return SafeArea(
        child: Padding(
            padding: EdgeInsets.only(
                bottom: MediaQuery.viewInsetsOf(context).bottom),
            child: Column(children: [
              Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 14),
                  child: SymbolSearch(
                      controller: _query, changed: (_) => setState(() {}))),
              const SizedBox(height: 8),
              Expanded(
                  child: list.isEmpty
                      ? const Center(child: Text('没有匹配的品种'))
                      : ListView.builder(
                          key: ValueKey(_query.text),
                          keyboardDismissBehavior:
                              ScrollViewKeyboardDismissBehavior.onDrag,
                          itemCount: list.length,
                          itemBuilder: (_, i) {
                            final row = list[i];
                            final selected = instrumentKey(row) ==
                                instrumentKey(widget.selected);
                            return ListTile(
                                title: Text('${row['symbol']}', style: prices),
                                subtitle: Text(symbolLabel(row),
                                    overflow: TextOverflow.ellipsis,
                                    maxLines: 1),
                                selected: selected,
                                leading: selected
                                    ? const Icon(Icons.check)
                                    : InstrumentIcon('${row['symbol']}'),
                                trailing: QuoteFrame(
                                    listenable: widget.book.frames,
                                    builder: (_, __) {
                                      final price = widget.book.price(row);
                                      return Column(
                                          mainAxisSize: MainAxisSize.min,
                                          crossAxisAlignment:
                                              CrossAxisAlignment.end,
                                          children: [
                                            if (price.bid != null)
                                              Text(
                                                  price.bid!.toStringAsFixed(
                                                      digitsOf(row)),
                                                  style: prices.copyWith(
                                                      color: price.executable
                                                          ? context.ink
                                                          : context.muted)),
                                            if (!price.executable)
                                              Text(price.label,
                                                  style: TextStyle(
                                                      fontSize: 12,
                                                      color: context.muted)),
                                          ]);
                                    }),
                                onTap: () => Navigator.pop(context, row));
                          }))
            ])));
  }
}

class WatchEditor extends StatefulWidget {
  const WatchEditor({required this.items, super.key});
  final List<Instrument> items;
  @override
  State<WatchEditor> createState() => _WatchEditorState();
}

class _WatchEditorState extends State<WatchEditor> {
  late final rows = [...widget.items];
  @override
  Widget build(BuildContext context) => SafeArea(
          child: Column(children: [
        Padding(
            padding: const EdgeInsets.fromLTRB(18, 0, 12, 5),
            child: Row(children: [
              const Expanded(
                  child: Text('编辑自选',
                      style: TextStyle(
                          fontSize: 19, fontWeight: FontWeight.w600))),
              TextButton(
                  onPressed: () => Navigator.pop(context,
                      <String>{for (final r in rows) '${r['symbol']}'}),
                  child: const Text('完成'))
            ])),
        Expanded(
            child: rows.isEmpty
                ? const Center(child: Text('自选已清空，点击完成保存'))
                : ReorderableListView.builder(
                    buildDefaultDragHandles: false,
                    itemCount: rows.length,
                    onReorder: (from, to) => setState(() {
                          rows.insert(
                              to > from ? to - 1 : to, rows.removeAt(from));
                        }),
                    itemBuilder: (_, i) {
                      final row = rows[i];
                      return ListTile(
                          key: ValueKey(instrumentKey(row)),
                          leading: IconButton(
                              tooltip: "移除 ${row['symbol']}",
                              icon: Icon(Icons.remove_circle_outline,
                                  color: context.loss),
                              onPressed: () =>
                                  setState(() => rows.removeAt(i))),
                          title: Text('${row['symbol']}', style: prices),
                          subtitle: Text(symbolLabel(row),
                              maxLines: 1, overflow: TextOverflow.ellipsis),
                          trailing: ReorderableDragStartListener(
                              index: i,
                              child: const SizedBox.square(
                                  dimension: 44,
                                  child: Icon(Icons.drag_handle))));
                    }))
      ]));
}
