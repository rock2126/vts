import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/core/theme/app_theme.dart';
import 'package:vts_app/features/markets/symbol_list.dart';
import 'package:vts_app/features/profile/risk_disclosure_page.dart';

void main() {
  testWidgets('RiskDisclosurePage enables submit only when all answers are yes',
      (tester) async {
    tester.view.physicalSize = const Size(800, 1400);
    tester.view.devicePixelRatio = 1.0;
    addTearDown(tester.view.reset);

    bool? result;
    await tester.pumpWidget(MaterialApp(
      theme: AppTheme.light,
      home: Builder(
        builder: (context) => ElevatedButton(
          onPressed: () async {
            result = await Navigator.push<bool>(
              context,
              MaterialPageRoute(builder: (_) => const RiskDisclosurePage()),
            );
          },
          child: const Text('open'),
        ),
      ),
    ));

    await tester.tap(find.text('open'));
    await tester.pumpAndSettle();

    FilledButton submitButton() =>
        tester.widget<FilledButton>(find.byType(FilledButton));

    expect(submitButton().onPressed, isNull);

    final yesTiles = find.widgetWithText(RadioListTile<int>, '是');
    expect(yesTiles, findsNWidgets(3));
    for (var i = 0; i < 3; i++) {
      await tester.tap(yesTiles.at(i));
      await tester.pump();
    }
    expect(submitButton().onPressed, isNotNull);

    // Selecting "否" on the second question disables submit again.
    await tester.tap(find.widgetWithText(RadioListTile<int>, '否').at(1));
    await tester.pump();
    expect(submitButton().onPressed, isNull);

    // Switch back to "是" and confirm.
    await tester.tap(yesTiles.at(1));
    await tester.pump();
    await tester.tap(find.byType(FilledButton));
    await tester.pumpAndSettle();
    expect(result, isTrue);
  });

  testWidgets('WatchEditor reorders items via onReorderItem callback',
      (tester) async {
    Set<String>? saved;
    final items = <Map<String, dynamic>>[
      {'accountGroupId': '1', 'symbol': 'EURUSD'},
      {'accountGroupId': '1', 'symbol': 'XAUUSD'},
      {'accountGroupId': '1', 'symbol': 'BTCUSD'},
    ];

    await tester.pumpWidget(MaterialApp(
      theme: AppTheme.light,
      home: Builder(
        builder: (context) => ElevatedButton(
          onPressed: () async {
            saved = await Navigator.push<Set<String>>(
              context,
              MaterialPageRoute(
                builder: (_) => Scaffold(body: WatchEditor(items: items)),
              ),
            );
          },
          child: const Text('open'),
        ),
      ),
    ));

    await tester.tap(find.text('open'));
    await tester.pumpAndSettle();

    final listView = tester.widget<ReorderableListView>(
      find.byType(ReorderableListView),
    );
    expect(listView.onReorderItem, isNotNull);
    listView.onReorderItem!(0, 2);
    await tester.pump();

    await tester.tap(find.text('完成'));
    await tester.pumpAndSettle();
    expect(saved?.toList(), ['XAUUSD', 'BTCUSD', 'EURUSD']);
  });
}
