import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import '../../core/network/vts_api_client.dart';
import '../../core/notifications/push_notification_service.dart';
import '../../core/theme/app_theme.dart';
import '../insights/insights_repository.dart';
import '../markets/market_repository.dart';
import '../markets/markets_page.dart';
import '../portfolio/portfolio_tab.dart';
import '../profile/profile_page.dart';
import '../profile/notifications_page.dart';
import '../profile/support_page.dart';
import '../profile/account_creation_page.dart';
import 'assets_page.dart';
import 'trade_home_page.dart';

class HomePage extends StatefulWidget {
  const HomePage(
      {required this.insights,
      required this.api,
      required this.userId,
      required this.onSignedOut,
      required this.push,
      super.key});
  final InsightsRepository insights;
  final VtsApiClient api;
  final String? userId;
  final Future<void> Function() onSignedOut;
  final PushNotificationService push;
  @override
  State<HomePage> createState() => _HomePageState();
}

class _HomePageState extends State<HomePage> with WidgetsBindingObserver {
  int _index = 0, _beforeChart = 1;
  bool _fullChart = false;
  PortfolioTab _initialTab = PortfolioTab.positions;
  int _portfolioVisit = 0;
  bool _hidden = true, _loading = true, _failed = false;
  Future<void> _privacyWrite = Future.value();
  List<TradingAccount> _accounts = [];
  String? _selected;
  int _revision = 0;
  Timer? _poll, _retryAccount;
  bool _updating = false;
  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _poll?.cancel();
    _retryAccount?.cancel();
    super.dispose();
  }

  TradingAccount? get current =>
      _accounts.where((a) => a.id == _selected).firstOrNull;
  final _storage = const FlutterSecureStorage();
  String get _key => 'active.v1.${VtsApiClient.tenantId}.${widget.userId}';
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _load();
    _poll = Timer.periodic(const Duration(seconds: 30), (_) {
      if (!_updating &&
          !_failed &&
          current != null &&
          WidgetsBinding.instance.lifecycleState != AppLifecycleState.paused) {
        _load(periodic: true);
      }
    });
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed &&
        _failed &&
        !_updating &&
        _retryAccount != null) {
      _load();
    }
  }

  Future<String?> _readPreference(String key, {String? onError}) async {
    try {
      return await _storage.read(key: key);
    } catch (_) {
      return onError;
    }
  }

  Future<void> _load({int attempt = 0, bool periodic = false}) async {
    _retryAccount?.cancel();
    _retryAccount = null;
    final generation = ++_revision;
    _updating = true;
    try {
      if (widget.userId?.isNotEmpty != true) throw StateError('session');
      // Resolve local settings in parallel with the account list. A failed
      // preference read must never substitute a cached account response.
      final selection = _selected == null ? _readPreference(_key) : null;
      final privacy = _loading || _selected == null
          ? _readPreference('$_key.hidden', onError: 'true')
          : null;
      final data = await widget.api.getJson(
          '/api/trade-crm/crmApi/client/detail',
          query: {'id': widget.userId});
      final raw = data['accountList'];
      if (raw is! List) throw const FormatException();
      final accounts = raw
          .whereType<Map>()
          .map((m) => TradingAccount(Map<String, dynamic>.from(m)))
          .where((a) => a.id.isNotEmpty)
          .toList();
      final saved = await selection;
      final hidden = await privacy;
      if (!mounted || generation != _revision) return;
      if (_loading || _selected == null) {
        _hidden = hidden != null && hidden != 'false';
      }
      final previous = current;
      var retainMetrics = false;
      if (previous != null) {
        final index = accounts.indexWhere((a) =>
            a.id == previous.id &&
            a.fields['accountGroupId'] == previous.fields['accountGroupId']);
        if (index >= 0) {
          retainMetrics =
              periodic && previous.sameValuationInputs(accounts[index]);
          previous.fields
            ..clear()
            ..addAll(accounts[index].fields);
          accounts[index] = previous;
        } else {
          previous.invalidate();
        }
      }
      setState(() {
        _accounts = accounts;
        _selected = accounts
                .where((a) => a.id == (_selected ?? saved))
                .firstOrNull
                ?.id ??
            accounts.firstOrNull?.id;
        _loading = false;
        _failed = false;
      });
      final active = current;
      if (active != null) {
        active.positions(MarketRepository(widget.api).positions(active.id),
            background: retainMetrics && active == previous);
      }
    } catch (error) {
      if (!mounted || generation != _revision) return;
      current?.invalidate();
      final delay =
          error is VtsApiException ? error.delayForRead(attempt) : null;
      if (delay != null) {
        _retryAccount = Timer(delay, () {
          if (!mounted ||
              generation != _revision ||
              WidgetsBinding.instance.lifecycleState ==
                  AppLifecycleState.paused) {
            return;
          }
          _load(attempt: attempt + 1);
        });
      }
      setState(() {
        _loading = false;
        _failed = true;
      });
    } finally {
      if (generation == _revision) _updating = false;
    }
  }

  Future<void> _open(Widget page) async {
    await Navigator.of(context)
        .push(MaterialPageRoute<void>(builder: (_) => page));
  }

  Future<void> _create() async {
    await _open(AccountCreationPage(api: widget.api));
    if (mounted) await _load();
  }

  Future<void> _switch() async {
    final chosen = await showModalBottomSheet<String>(
        context: context,
        showDragHandle: true,
        useSafeArea: true,
        builder: (ctx) => SafeArea(
                child: ListView(shrinkWrap: true, children: [
              const Padding(
                  padding: EdgeInsets.fromLTRB(18, 0, 16, 12),
                  child: Text('切换账户',
                      style: TextStyle(
                          fontSize: 20, fontWeight: FontWeight.bold))),
              for (final account in _accounts)
                ListTile(
                    leading: Icon(account.demo
                        ? Icons.school_outlined
                        : Icons.account_balance_outlined),
                    title: Text(account.badge),
                    subtitle: Text(account.currency),
                    trailing: account.id == _selected
                        ? Icon(Icons.check_circle,
                            color: context.palette.primary)
                        : null,
                    onTap: () => Navigator.pop(ctx, account.id)),
              MenuLink(Icons.add_circle_outline, '开立交易账户',
                  () => Navigator.pop(ctx, ''))
            ])));
    if (!mounted || chosen == null || chosen == _selected) return;
    if (chosen.isEmpty) return _create();
    current?.invalidate();
    setState(() => _selected = chosen);
    final refresh = _load();
    try {
      await _storage.write(key: _key, value: chosen);
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context)
            .showSnackBar(const SnackBar(content: Text('已切换，本次选择未能保存到设备')));
      }
    }
    await refresh;
  }

  void _go(int i, {PortfolioTab? tab}) {
    FocusManager.instance.primaryFocus?.unfocus();
    setState(() {
      if (i == 2 && _index != 2) _beforeChart = _index;
      if (i != 2) _fullChart = false;
      _index = i;
      if (i == 3) {
        _initialTab = tab ?? PortfolioTab.positions;
        // Explicit receipt links must clear previous filters, even if the
        // portfolio is still mounted behind a full-screen chart.
        if (tab != null) _portfolioVisit++;
      }
    });
    if (i >= 3 || (i == 0 && !_updating && current?.needsRefresh == true)) {
      _load();
    }
  }

  void _toggle() {
    setState(() => _hidden = !_hidden);
    final hidden = _hidden;
    final key = '$_key.hidden';
    _privacyWrite = _privacyWrite
        .then((_) => _storage.write(key: key, value: '$hidden'))
        .catchError((_) {
      if (mounted && hidden == _hidden) {
        ScaffoldMessenger.of(context)
            .showSnackBar(const SnackBar(content: Text('本次金额显示设置未能保存')));
      }
    });
  }

  @override
  Widget build(BuildContext context) {
    final a = current;
    final chart = _index == 2 && a != null && !_loading && !_failed;
    final full =
        chart && (_fullChart || MediaQuery.sizeOf(context).height < 500);
    void back() {
      if (_fullChart) {
        setState(() => _fullChart = false);
      } else {
        _go(_beforeChart);
      }
    }

    final api = widget.api;
    final id = a?.id ?? '';
    final selector = TextButton.icon(
        onPressed: _switch,
        icon: Icon(
            a?.demo == true
                ? Icons.school_outlined
                : Icons.account_balance_wallet_outlined,
            size: 17),
        label: Text(a?.badge ?? '选择账户',
            style: const TextStyle(fontWeight: FontWeight.w600)));
    Widget content;
    if (_loading) {
      content = const Center(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
        SizedBox(width: 136, child: LinearProgressIndicator(minHeight: 2)),
        SizedBox(height: 16),
        Text('正在同步交易账户', style: TextStyle(fontSize: 13))
      ]));
    } else if (_failed) {
      content = Center(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
        Text(_retryAccount?.isActive == true ? '账户连接中断，正在重试' : '暂时无法获取账户信息'),
        FilledButton(
            onPressed: () {
              setState(() => _loading = true);
              _load();
            },
            child: const Text('重新加载')),
        TextButton(onPressed: widget.onSignedOut, child: const Text('退出登录'))
      ]));
    } else {
      final missing = Center(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
        const Text('尚未开立交易账户'),
        const SizedBox(height: 16),
        FilledButton(onPressed: _create, child: const Text('开立交易账户'))
      ]));
      content = IndexedStack(index: _index < 3 ? 0 : _index - 2, children: [
        if (a == null)
          missing
        else
          MarketsPage(
              key: GlobalObjectKey<MarketsPageState>(a),
              repository:
                  MarketRepository(api, account: a, refreshAccount: _load),
              api: api,
              accountId: id,
              userId: widget.userId!,
              accountSummary: BalancePanel(
                  account: a,
                  hidden: _hidden,
                  toggle: _toggle,
                  openPortfolio: () => _go(3)),
              dashboard: _index == 0,
              active: _index < 3,
              chart: chart,
              showChart: () => _go(2),
              exitChart: back,
              fullChart: full,
              expandChart: () => setState(() => _fullChart = !_fullChart),
              insights: widget.insights,
              onTrade: () => _go(1),
              onReview: (tab) {
                // Snack bar actions can outlive the ticket or the account.
                if (!mounted ||
                    !identical(current, a) ||
                    !a.isCurrent ||
                    ModalRoute.of(context)?.isCurrent != true) {
                  return;
                }
                _go(3, tab: tab);
              },
              onAccount: _switch),
        if ((_index == 3 || chart && _beforeChart == 3) && a != null)
          TradeHomePage(
              key: ValueKey((id, _portfolioVisit)),
              api: api,
              account: a,
              initialTab: _initialTab,
              openChart: (row) => GlobalObjectKey<MarketsPageState>(a)
                  .currentState
                  ?.openPosition(row),
              onNew: () => _go(1),
              hidden: _hidden,
              toggle: _toggle,
              refresh: _load)
        else if (_index == 3)
          missing
        else
          const SizedBox.shrink(),
        if (_index == 4)
          ProfilePage(
              api: api,
              userId: widget.userId!,
              account: a,
              switchAccount: _switch,
              createAccount: _create,
              onSignedOut: widget.onSignedOut,
              push: widget.push,
              hidden: _hidden,
              toggle: _toggle,
              refresh: _load,
              onHistory: () => _go(3, tab: PortfolioTab.closed))
        else
          const SizedBox.shrink()
      ]);
    }
    return PopScope(
        canPop: !chart,
        onPopInvokedWithResult: (popped, _) {
          if (!popped && chart) back();
        },
        child: Scaffold(
            appBar: chart
                ? null
                : AppBar(
                    toolbarHeight: 54,
                    titleSpacing: 14,
                    title: _index == 0
                        ? const Brand()
                        : _index == 4
                            ? const Text('我的')
                            : selector,
                    actions: [
                        IconButton(
                            tooltip: '通知消息',
                            onPressed: () => _open(NotificationsPage(api: api)),
                            icon: const Icon(Icons.mail_outline_rounded)),
                        IconButton(
                            tooltip: '在线客服',
                            onPressed: () => _open(SupportPage(api: api)),
                            icon: const Icon(Icons.headset_mic_outlined)),
                        const SizedBox(width: 4)
                      ]),
            body: SafeArea(top: false, bottom: false, child: content),
            bottomNavigationBar: full
                ? null
                : DecoratedBox(
                    decoration: BoxDecoration(
                        border: Border(top: BorderSide(color: context.line))),
                    child: BottomNavigationBar(
                        type: BottomNavigationBarType.fixed,
                        backgroundColor: context.panel,
                        selectedItemColor: context.palette.primary,
                        unselectedItemColor: context.muted,
                        elevation: 0,
                        currentIndex: _index,
                        selectedFontSize: 12,
                        unselectedFontSize: 12,
                        onTap: _go,
                        items: const [
                          BottomNavigationBarItem(
                              icon: Icon(Icons.home_outlined),
                              activeIcon: Icon(Icons.home_rounded),
                              label: '首页'),
                          BottomNavigationBarItem(
                              icon: Icon(Icons.swap_vert_rounded), label: '行情'),
                          BottomNavigationBarItem(
                              icon: Icon(Icons.candlestick_chart_outlined),
                              activeIcon: Icon(Icons.candlestick_chart),
                              label: '图表'),
                          BottomNavigationBarItem(
                              icon: Icon(Icons.show_chart_rounded),
                              label: '交易'),
                          BottomNavigationBarItem(
                              icon: Icon(Icons.person_outline_rounded),
                              activeIcon: Icon(Icons.person_rounded),
                              label: '我的')
                        ]))));
  }
}
