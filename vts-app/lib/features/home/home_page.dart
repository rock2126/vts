import 'dart:async';
import 'package:flutter/material.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import '../../core/network/vts_api_client.dart';
import '../../core/notifications/push_notification_service.dart';
import '../../core/theme/app_theme.dart';
import '../insights/insights_repository.dart';
import '../markets/market_repository.dart';
import '../markets/markets_page.dart';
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

class _HomePageState extends State<HomePage> {
  int _index = 0;
  bool _hidden = false, _loading = true, _failed = false;
  List<TradingAccount> _accounts = [];
  String? _selected;
  int _revision = 0;
  Timer? _poll;
  bool _updating = false;
  @override
  void dispose() {
    _poll?.cancel();
    super.dispose();
  }

  TradingAccount? get current =>
      _accounts.where((a) => a.id == _selected).firstOrNull;
  final _storage = const FlutterSecureStorage();
  String get _key => 'active.v1.${VtsApiClient.tenantId}.${widget.userId}';
  @override
  void initState() {
    super.initState();
    _load();
    _poll = Timer.periodic(const Duration(seconds: 30), (_) {
      if (!_updating &&
          !_failed &&
          current != null &&
          (_index >= 2 || ModalRoute.of(context)?.isCurrent == false)) {
        _load();
      }
    });
  }

  Future<void> _load() async {
    final generation = ++_revision;
    _updating = true;
    try {
      if (widget.userId?.isNotEmpty != true) throw StateError('session');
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
      String? saved;
      if (_selected == null) {
        try {
          saved = await _storage.read(key: _key);
        } catch (_) {}
      }
      if (!mounted || generation != _revision) return;
      final previous = current;
      if (previous != null) {
        final index = accounts.indexWhere((a) =>
            a.id == previous.id &&
            a.fields['accountGroupId'] == previous.fields['accountGroupId']);
        if (index >= 0) {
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
        active.positions(MarketRepository(widget.api).positions(active.id));
      }
    } catch (_) {
      if (!mounted || generation != _revision) return;
      current?.invalidate();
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
                        ? const Icon(Icons.check_circle, color: AppTheme.blue)
                        : null,
                    onTap: () => Navigator.pop(ctx, account.id)),
              MenuLink(Icons.add_circle_outline, '开立交易账户',
                  () => Navigator.pop(ctx, ''))
            ])));
    if (!mounted || chosen == null || chosen == _selected) return;
    if (chosen.isEmpty) return _create();
    current?.invalidate();
    setState(() => _selected = chosen);
    try {
      await _storage.write(key: _key, value: chosen);
    } catch (_) {
      if (mounted) {
        ScaffoldMessenger.of(context)
            .showSnackBar(const SnackBar(content: Text('已切换，本次选择未能保存到设备')));
      }
    }
    if (mounted) await _load();
  }

  void _go(int i) {
    FocusManager.instance.primaryFocus?.unfocus();
    setState(() => _index = i);
    if (i >= 2) _load();
  }

  void _toggle() => setState(() => _hidden = !_hidden);
  @override
  Widget build(BuildContext context) {
    final a = current;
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
      content = const Center(child: CircularProgressIndicator());
    } else if (_failed) {
      content = Center(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
        const Text('暂时无法获取账户信息'),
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
      content = IndexedStack(index: _index < 2 ? 0 : _index - 1, children: [
        if (a == null)
          missing
        else
          MarketsPage(
              key: ValueKey('markets.$id'),
              repository:
                  MarketRepository(api, account: a, refreshAccount: _load),
              api: api,
              accountId: id,
              userId: widget.userId!,
              dashboard: _index == 0,
              insights: widget.insights,
              onTrade: () => _go(1),
              onAccount: _switch),
        if (_index == 2 && a != null)
          TradeHomePage(
              key: ValueKey(id),
              api: api,
              account: a,
              onNew: () => _go(1),
              hidden: _hidden,
              toggle: _toggle,
              refresh: _load)
        else if (_index == 2)
          missing
        else
          const SizedBox.shrink(),
        if (_index == 3)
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
              onHistory: () => _go(2))
        else
          const SizedBox.shrink()
      ]);
    }
    return Scaffold(
        appBar: AppBar(
            toolbarHeight: 54,
            titleSpacing: 14,
            title: _index == 0 ? const Brand() : selector,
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
        bottomNavigationBar: DecoratedBox(
            decoration: const BoxDecoration(
                border: Border(top: BorderSide(color: AppTheme.line))),
            child: BottomNavigationBar(
                type: BottomNavigationBarType.fixed,
                backgroundColor: Colors.white,
                selectedItemColor: AppTheme.blue,
                unselectedItemColor: const Color(0xff47505d),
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
                      icon: Icon(Icons.show_chart_rounded),
                      activeIcon: Icon(Icons.insert_chart_rounded),
                      label: '交易'),
                  BottomNavigationBarItem(
                      icon: Icon(Icons.bar_chart_outlined),
                      activeIcon: Icon(Icons.bar_chart_rounded),
                      label: '仓位'),
                  BottomNavigationBarItem(
                      icon: Icon(Icons.person_outline_rounded),
                      activeIcon: Icon(Icons.person_rounded),
                      label: '我的')
                ])));
  }
}
