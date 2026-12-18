import 'package:flutter/material.dart';
import '../../core/network/vts_api_client.dart';
import '../portfolio/portfolio_page.dart';
import '../portfolio/portfolio_tab.dart';
import 'assets_page.dart';

class TradeHomePage extends StatelessWidget {
  const TradeHomePage(
      {required this.api,
      required this.account,
      required this.hidden,
      this.openChart,
      this.initialTab = PortfolioTab.positions,
      required this.toggle,
      required this.refresh,
      required this.onNew,
      super.key});
  final VtsApiClient api;
  final TradingAccount account;
  final bool hidden;
  final PortfolioTab initialTab;
  final ValueChanged<Map<String, dynamic>>? openChart;
  final VoidCallback onNew, toggle;
  final Future<void> Function() refresh;
  @override
  Widget build(BuildContext context) => PortfolioPage(
      api: api,
      account: account,
      hidden: hidden,
      openChart: openChart,
      initialTab: initialTab,
      summary: BalancePanel(account: account, hidden: hidden, toggle: toggle),
      onNew: onNew,
      refresh: refresh);
}
