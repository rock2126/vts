import 'package:flutter/material.dart';
import '../../core/network/vts_api_client.dart';
import '../portfolio/portfolio_page.dart';

class TradeHomePage extends StatelessWidget {
  const TradeHomePage(
      {required this.api,
      required this.accountId,
      required this.onNew,
      super.key});
  final VtsApiClient api;
  final String accountId;
  final VoidCallback onNew;

  @override
  Widget build(BuildContext context) => Column(children: [
        Padding(
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 0),
            child: Row(children: [
              Text('交易记录', style: Theme.of(context).textTheme.titleLarge),
              const Spacer(),
              FilledButton.icon(
                  onPressed: onNew,
                  icon: const Icon(Icons.add),
                  label: const Text('选择品种'))
            ])),
        Expanded(
            child: accountId.isEmpty
                ? const Center(child: Text('请先选择交易账户'))
                : PortfolioPage(
                    key: ValueKey(accountId), api: api, accountId: accountId))
      ]);
}
