import 'package:flutter/material.dart';
import '../../core/network/vts_api_client.dart';
import '../portfolio/portfolio_page.dart';
import 'assets_page.dart';

class TradeHomePage extends StatelessWidget {
  const TradeHomePage(
      {required this.api,
      required this.account,
      required this.hidden,
      required this.toggle,
      required this.refresh,
      required this.onNew,
      super.key});
  final VtsApiClient api;
  final TradingAccount account;
  final bool hidden;
  final VoidCallback onNew, toggle;
  final Future<void> Function() refresh;
  @override
  Widget build(BuildContext context) => PortfolioPage(
      api: api,
      account: account,
      hidden: hidden,
      summary: BalancePanel(account: account, hidden: hidden, toggle: toggle),
      onNew: onNew,
      refresh: refresh);
}
