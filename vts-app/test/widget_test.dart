import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/features/profile/risk_disclosure_page.dart';

void main() {
  testWidgets('risk acknowledgement requires every affirmative answer',
      (tester) async {
    tester.view.physicalSize = const Size(1200, 1800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    await tester.pumpWidget(const MaterialApp(home: RiskDisclosurePage()));
    final button = find.widgetWithText(FilledButton, '确认并继续');
    expect(tester.widget<FilledButton>(button).onPressed, isNull);
    final answers =
        find.byWidgetPredicate((widget) => widget is RadioListTile<int>);
    // Set all answers, including a negative response, then correct it.
    for (final index in [0, 2, 5]) {
      await tester.ensureVisible(answers.at(index));
      await tester.tap(answers.at(index));
      await tester.pump();
    }
    expect(tester.widget<FilledButton>(button).onPressed, isNull);
    await tester.ensureVisible(answers.at(4));
    await tester.tap(answers.at(4));
    await tester.pump();
    expect(tester.widget<FilledButton>(button).onPressed, isNotNull);
  });
}
