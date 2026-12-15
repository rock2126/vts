import 'package:flutter/material.dart';

import '../../core/models/insight_models.dart';
import 'insights_repository.dart';

class InsightsPage extends StatefulWidget {
  const InsightsPage({required this.repository, super.key});

  final InsightsRepository repository;

  @override
  State<InsightsPage> createState() => _InsightsPageState();
}

class _InsightsPageState extends State<InsightsPage>
    with SingleTickerProviderStateMixin {
  late final TabController _tabs = TabController(length: 3, vsync: this);

  @override
  void dispose() {
    _tabs.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) => Column(
        children: [
          Material(
            color: Theme.of(context).colorScheme.surface,
            child: TabBar(
              controller: _tabs,
              tabs: const [
                Tab(text: '经济日历'),
                Tab(text: '交易信号'),
                Tab(text: '市场新闻')
              ],
            ),
          ),
          Expanded(
            child: TabBarView(
              controller: _tabs,
              children: [
                CalendarTab(repository: widget.repository),
                SignalsTab(repository: widget.repository),
                NewsTab(repository: widget.repository),
              ],
            ),
          ),
        ],
      );
}

class CalendarTab extends StatefulWidget {
  const CalendarTab({required this.repository, super.key});

  final InsightsRepository repository;

  @override
  State<CalendarTab> createState() => _CalendarTabState();
}

class _CalendarTabState extends State<CalendarTab> {
  late Future<List<CalendarEvent>> _future;
  String _keyword = '';
  String _impact = '';

  @override
  void initState() {
    super.initState();
    _reload();
  }

  void _reload() =>
      _future = widget.repository.calendar(keyword: _keyword, impacts: _impact);

  @override
  Widget build(BuildContext context) => RefreshIndicator(
        onRefresh: () async => setState(_reload),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            TextField(
              decoration: const InputDecoration(
                  labelText: '搜索事件', prefixIcon: Icon(Icons.search)),
              onChanged: (value) => setState(() {
                _keyword = value;
                _reload();
              }),
            ),
            const SizedBox(height: 12),
            SegmentedButton<String>(
              segments: const [
                ButtonSegment(value: '', label: Text('全部')),
                ButtonSegment(value: '1', label: Text('低')),
                ButtonSegment(value: '2', label: Text('中')),
                ButtonSegment(value: '3', label: Text('高')),
              ],
              selected: {_impact},
              onSelectionChanged: (value) => setState(() {
                _impact = value.first;
                _reload();
              }),
            ),
            const SizedBox(height: 16),
            FutureBuilder<List<CalendarEvent>>(
              future: _future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (snapshot.hasError) {
                  return _ErrorCard(
                      error: snapshot.error!, retry: () => setState(_reload));
                }
                final events = snapshot.data ?? const <CalendarEvent>[];
                if (events.isEmpty) return const _EmptyCard(text: '暂无经济事件');
                return Column(
                    children: events
                        .map((event) => _CalendarCard(
                            event: event, repository: widget.repository))
                        .toList());
              },
            ),
          ],
        ),
      );
}

class _CalendarCard extends StatelessWidget {
  const _CalendarCard({required this.event, required this.repository});

  final CalendarEvent event;
  final InsightsRepository repository;

  @override
  Widget build(BuildContext context) => Card(
        margin: const EdgeInsets.only(bottom: 12),
        child: ListTile(
          title: Text(event.name),
          subtitle: Text(
              '${DateTime.fromMillisecondsSinceEpoch(event.timestamp).toLocal()} · ${event.countryName ?? event.countryCode ?? '—'}'),
          trailing: Text('★' * event.impact),
          onTap: () => showModalBottomSheet<void>(
            context: context,
            isScrollControlled: true,
            builder: (_) =>
                _CalendarDetail(event: event, repository: repository),
          ),
        ),
      );
}

class _CalendarDetail extends StatelessWidget {
  const _CalendarDetail({required this.event, required this.repository});

  final CalendarEvent event;
  final InsightsRepository repository;

  @override
  Widget build(BuildContext context) => FutureBuilder<Map<String, dynamic>>(
        future: repository.calendarDetail(event),
        builder: (context, snapshot) => Padding(
          padding: const EdgeInsets.all(24),
          child: snapshot.connectionState == ConnectionState.waiting
              ? const Center(child: CircularProgressIndicator())
              : snapshot.hasError
                  ? Text('加载失败：${snapshot.error}')
                  : ListView(
                      shrinkWrap: true,
                      children: [
                        Text(event.name,
                            style: Theme.of(context).textTheme.titleLarge),
                        const SizedBox(height: 12),
                        Text(
                            '${snapshot.data?['description'] ?? event.description ?? '暂无说明'}'),
                        const SizedBox(height: 12),
                        Text(
                            '历史数据：${(snapshot.data?['history'] as List?)?.length ?? 0} 条'),
                      ],
                    ),
        ),
      );
}

class SignalsTab extends StatefulWidget {
  const SignalsTab({required this.repository, super.key});

  final InsightsRepository repository;

  @override
  State<SignalsTab> createState() => _SignalsTabState();
}

class _SignalsTabState extends State<SignalsTab> {
  var _category = 'forex';
  late Future<List<Signal>> _future =
      widget.repository.signals(category: _category);

  void _reload() =>
      setState(() => _future = widget.repository.signals(category: _category));

  @override
  Widget build(BuildContext context) => RefreshIndicator(
        onRefresh: () async => _reload(),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            DropdownButtonFormField<String>(
              initialValue: _category,
              decoration: const InputDecoration(labelText: '资产分类'),
              items: const [
                'forex',
                'crypto',
                'stocks',
                'indices',
                'commodities'
              ]
                  .map((value) =>
                      DropdownMenuItem(value: value, child: Text(value)))
                  .toList(),
              onChanged: (value) {
                if (value == null) return;
                setState(() {
                  _category = value;
                  _future = widget.repository.signals(category: value);
                });
              },
            ),
            const SizedBox(height: 16),
            FutureBuilder<List<Signal>>(
              future: _future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (snapshot.hasError) {
                  return _ErrorCard(error: snapshot.error!, retry: _reload);
                }
                final signals = snapshot.data ?? const <Signal>[];
                if (signals.isEmpty) return const _EmptyCard(text: '暂无交易信号');
                return Column(
                    children: signals
                        .map((signal) => Card(
                              margin: const EdgeInsets.only(bottom: 12),
                              child: ListTile(
                                title: Text(signal.symbol),
                                subtitle: Text(
                                    '${signal.timeframe} · ${signal.expectedMove}'),
                                trailing: Text(signal.direction == 'bullish'
                                    ? '看涨'
                                    : '看跌'),
                                onTap: () => Navigator.of(context).push(
                                    MaterialPageRoute(
                                        builder: (_) =>
                                            _SignalDetail(signal: signal))),
                              ),
                            ))
                        .toList());
              },
            ),
          ],
        ),
      );
}

class _SignalDetail extends StatelessWidget {
  const _SignalDetail({required this.signal});

  final Signal signal;

  @override
  Widget build(BuildContext context) => Scaffold(
        appBar: AppBar(title: Text(signal.symbol)),
        body: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Card(
                child: ListTile(
                    title: const Text('方向'),
                    trailing:
                        Text(signal.direction == 'bullish' ? '看涨' : '看跌'))),
            Card(
                child: ListTile(
                    title: const Text('预期波动'),
                    trailing: Text(signal.expectedMove))),
            Card(
                child: ListTile(
                    title: const Text('目标价'),
                    trailing: Text(signal.targetPrice))),
            Card(
                child: ListTile(
                    title: const Text('枢轴价'),
                    trailing: Text(signal.pivotPrice))),
            if (signal.preferredScenario != null)
              Card(
                  child: Padding(
                      padding: const EdgeInsets.all(16),
                      child: Text(signal.preferredScenario!))),
          ],
        ),
      );
}

class NewsTab extends StatefulWidget {
  const NewsTab({required this.repository, super.key});

  final InsightsRepository repository;

  @override
  State<NewsTab> createState() => _NewsTabState();
}

class _NewsTabState extends State<NewsTab> {
  var _page = 1;
  var _tier = '';
  final _sentiment = '';
  late Future<NewsPage> _future = _load();

  Future<NewsPage> _load() =>
      widget.repository.news(page: _page, tier: _tier, sentiment: _sentiment);
  void _reload() => setState(() => _future = _load());

  @override
  Widget build(BuildContext context) => RefreshIndicator(
        onRefresh: () async => _reload(),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            Wrap(spacing: 8, children: [
              ChoiceChip(
                  label: const Text('全部'),
                  selected: _tier.isEmpty,
                  onSelected: (_) => setState(() {
                        _tier = '';
                        _page = 1;
                        _future = _load();
                      })),
              for (final tier in ['official', 'wire', 'market'])
                ChoiceChip(
                    label: Text(tier),
                    selected: _tier == tier,
                    onSelected: (_) => setState(() {
                          _tier = tier;
                          _page = 1;
                          _future = _load();
                        })),
            ]),
            const SizedBox(height: 12),
            FutureBuilder<NewsPage>(
              future: _future,
              builder: (context, snapshot) {
                if (snapshot.connectionState == ConnectionState.waiting) {
                  return const Center(child: CircularProgressIndicator());
                }
                if (snapshot.hasError) {
                  return _ErrorCard(error: snapshot.error!, retry: _reload);
                }
                final page =
                    snapshot.data ?? const NewsPage(items: [], hasMore: false);
                if (page.items.isEmpty) return const _EmptyCard(text: '暂无新闻');
                return Column(children: [
                  ...page.items.map((item) => Card(
                        margin: const EdgeInsets.only(bottom: 12),
                        child: ListTile(
                          title: Text(item.title),
                          subtitle: Text(
                              '${item.author ?? item.sourceAdapter ?? '—'} · ${DateTime.fromMillisecondsSinceEpoch(item.publishedAt).toLocal()}'),
                          onTap: () => showModalBottomSheet<void>(
                              context: context,
                              isScrollControlled: true,
                              builder: (_) => _NewsDetail(
                                  item: item, repository: widget.repository)),
                        ),
                      )),
                  Row(mainAxisAlignment: MainAxisAlignment.center, children: [
                    TextButton(
                        onPressed: _page > 1
                            ? () {
                                setState(() {
                                  _page--;
                                  _future = _load();
                                });
                              }
                            : null,
                        child: const Text('上一页')),
                    Text('$_page'),
                    TextButton(
                        onPressed: page.hasMore
                            ? () {
                                setState(() {
                                  _page++;
                                  _future = _load();
                                });
                              }
                            : null,
                        child: const Text('下一页')),
                  ]),
                ]);
              },
            ),
          ],
        ),
      );
}

class _NewsDetail extends StatelessWidget {
  const _NewsDetail({required this.item, required this.repository});

  final NewsItem item;
  final InsightsRepository repository;

  @override
  Widget build(BuildContext context) => FutureBuilder<NewsItem>(
        future: repository.newsDetail(item.id),
        builder: (context, snapshot) => Padding(
          padding: const EdgeInsets.all(24),
          child: snapshot.connectionState == ConnectionState.waiting
              ? const Center(child: CircularProgressIndicator())
              : snapshot.hasError
                  ? Text('加载失败：${snapshot.error}')
                  : ListView(shrinkWrap: true, children: [
                      Text(snapshot.data?.title ?? item.title,
                          style: Theme.of(context).textTheme.titleLarge),
                      const SizedBox(height: 16),
                      Text(snapshot.data?.content ??
                          item.content ??
                          item.summary ??
                          '暂无正文')
                    ]),
        ),
      );
}

class _EmptyCard extends StatelessWidget {
  const _EmptyCard({required this.text});

  final String text;

  @override
  Widget build(BuildContext context) => Card(
      child: Padding(
          padding: const EdgeInsets.all(24), child: Center(child: Text(text))));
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
