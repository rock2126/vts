import 'package:flutter/material.dart';

import '../portfolio/funding_page.dart';
import '../portfolio/portfolio_page.dart';
import '../portfolio/records_page.dart';
import '../../core/network/vts_api_client.dart';

class AssetsPage extends StatefulWidget {
  const AssetsPage({required this.api, required this.accountId, super.key});

  final VtsApiClient api;
  final String accountId;

  @override
  State<AssetsPage> createState() => _AssetsPageState();
}

class _AssetsPageState extends State<AssetsPage> {
  var _index = 0;

  @override
  Widget build(BuildContext context) {
    final pages = <Widget>[
      PortfolioPage(api: widget.api, accountId: widget.accountId),
      FundingPage(api: widget.api, accountId: widget.accountId),
      RecordsPage(api: widget.api, accountId: widget.accountId),
    ];
    return Column(children: [
      Material(
          child: SegmentedButton<int>(segments: const [
        ButtonSegment(value: 0, label: Text('持仓')),
        ButtonSegment(value: 1, label: Text('入金/出金')),
        ButtonSegment(value: 2, label: Text('资金记录'))
      ], selected: {
        _index
      }, onSelectionChanged: (value) => setState(() => _index = value.first))),
      Expanded(child: pages[_index]),
    ]);
  }
}
