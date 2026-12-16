import 'package:flutter/material.dart';

import '../../core/network/vts_api_client.dart';
import '../../core/notifications/push_notification_service.dart';
import 'assets_page.dart';
import '../insights/insights_page.dart';
import '../insights/insights_repository.dart';
import '../markets/market_repository.dart';
import '../markets/markets_page.dart';
import 'trade_home_page.dart';
import '../profile/profile_page.dart';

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
  var _index = 0;
  String? _selectedAccountId;
  late Future<String> _accountId = _loadAccountId();

  Future<String> _loadAccountId() async {
    if (widget.userId == null || widget.userId!.isEmpty) return '';
    final data = await widget.api.getJson('/api/trade-crm/crmApi/client/detail',
        query: {'id': widget.userId});
    final accounts = data['accountList'];
    if (accounts is List && accounts.isNotEmpty && accounts.first is Map) {
      return '${accounts.first['id'] ?? ''}';
    }
    return '';
  }

  @override
  Widget build(BuildContext context) => FutureBuilder<String>(
        future: _accountId,
        builder: (context, snapshot) {
          final accountId = _selectedAccountId ?? snapshot.data ?? '';
          final pages = <Widget>[
            snapshot.hasError
                ? _ErrorPage(
                    error: snapshot.error!,
                    retry: () => setState(() => _accountId = _loadAccountId()))
                : MarketsPage(
                    repository: MarketRepository(widget.api),
                    api: widget.api,
                    accountId: accountId,
                    userId: widget.userId ?? ''),
            InsightsPage(repository: widget.insights),
            if (_index == 2)
              TradeHomePage(
                  api: widget.api,
                  accountId: accountId,
                  onNew: () => setState(() => _index = 0))
            else
              const SizedBox.shrink(),
            AssetsPage(api: widget.api, accountId: accountId),
            ProfilePage(
                api: widget.api,
                userId: widget.userId,
                accountId: accountId,
                onAccountSelected: (value) =>
                    setState(() => _selectedAccountId = value),
                onSignedOut: widget.onSignedOut,
                push: widget.push),
          ];
          return Scaffold(
            appBar: _index == 0 ? null : AppBar(title: const Text('BayGold')),
            body: SafeArea(
                top: _index == 0,
                bottom: false,
                child: IndexedStack(index: _index, children: pages)),
            bottomNavigationBar: NavigationBar(
              selectedIndex: _index,
              onDestinationSelected: (value) => setState(() => _index = value),
              destinations: const [
                NavigationDestination(
                    icon: Icon(Icons.show_chart), label: '行情'),
                NavigationDestination(icon: Icon(Icons.insights), label: '发现'),
                NavigationDestination(icon: Icon(Icons.flash_on), label: '交易'),
                NavigationDestination(
                    icon: Icon(Icons.account_balance_wallet), label: '资产'),
                NavigationDestination(
                    icon: Icon(Icons.person_outline), label: '我的'),
              ],
            ),
          );
        },
      );
}

class _ErrorPage extends StatelessWidget {
  const _ErrorPage({required this.error, required this.retry});

  final Object error;
  final VoidCallback retry;

  @override
  Widget build(BuildContext context) => Center(
          child: Column(mainAxisSize: MainAxisSize.min, children: [
        Text('$error'),
        const SizedBox(height: 12),
        FilledButton(onPressed: retry, child: const Text('重试'))
      ]));
}
