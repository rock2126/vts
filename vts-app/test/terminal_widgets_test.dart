import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/core/theme/app_theme.dart';
import 'package:vts_app/core/theme/display_preferences.dart';
import 'package:vts_app/features/markets/instrument_icon.dart';
import 'package:vts_app/features/markets/market_board.dart';
import 'package:vts_app/features/markets/market_book.dart';
import 'package:vts_app/features/markets/market_session.dart';
import 'package:vts_app/features/markets/quote_stream.dart';
import 'package:vts_app/features/markets/quote_view.dart';
import 'package:vts_app/features/markets/symbol_list.dart';

const stock = <String, dynamic>{
  'accountGroupId': 'g',
  'symbol': 'AAPL',
  'classify': 50,
  'symbolDecimal': 2,
  'symbolConf': {
    'tradeLicense': 'ENABLE',
    'orderType': '10,20,30',
    'limitStopLevel': 5
  },
  'symbolNewTicker': {
    'time': 20000,
    'open': 320,
    'close': 328.66,
    'high': 335,
    'low': 316
  },
  'symbolNewPrice': {'id': 10000, 'buy': '326.35', 'sell': '326.47'},
};

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  test('local icon registry uses only packaged names and has safe fallbacks',
      () async {
    final manifest = await AssetManifest.loadFromAssetBundle(rootBundle);
    final icons = manifest
        .listAssets()
        .where((e) => e.startsWith('assets/symbols/'))
        .toSet();
    expect(
        icons,
        containsAll(
            ['assets/symbols/META.svg', 'assets/symbols/AAPL.NAS.png']));
    for (final symbol in [
      'AAPL',
      'AMD',
      'NVDA',
      'MSFT',
      'META',
      'XAUUSD',
      'XAGUSD',
      'EURUSD',
      'BTC',
      'BTCUSD',
      'BTCUSDT',
      'BCH',
      'DOGE',
      'US30',
      'nas100'
    ]) {
      expect(icons, contains(instrumentAsset(symbol)), reason: symbol);
    }
    for (final symbol in [
      '../../bad',
      'https://cdn.example/a',
      'AAPL/../META',
      'UNKNOWN'
    ]) {
      expect(instrumentAsset(symbol), isNull);
    }
  });
  test(
      'appearance, quote density and information language persist in write order',
      () async {
    FlutterSecureStorage.setMockInitialValues({});
    final settings = DisplayPreferences();
    final next = DisplayPreferences();
    addTearDown(settings.dispose);
    addTearDown(next.dispose);
    await Future.wait([
      settings.change(theme: ThemeMode.light),
      settings.change(detailed: false),
      settings.change(language: 'en-US'),
      settings.change(theme: ThemeMode.dark)
    ]);
    await next.restore();
    expect(next.theme, ThemeMode.dark);
    expect(next.detailed, isFalse);
    expect(next.language, 'en-US');
    expect(await next.change(language: 'invalid'), isFalse);
    expect(next.language, 'en-US');
  });
  testWidgets(
      'detailed rows reserve space before the first tick and never trade a reference',
      (tester) async {
    const session = SessionStatus(SessionState.open);
    final sides = <String>[];
    final row = {...stock}..remove('symbolNewPrice');
    const now = 200000;
    Future<double> draw(MarketPrice price) async {
      await tester.pumpWidget(MaterialApp(
          home: Scaffold(
              body: Align(
                  alignment: Alignment.topLeft,
                  child: SizedBox(
                      width: 320,
                      child: MarketRow(
                          price: price,
                          starred: false,
                          toggle: () {},
                          open: () {},
                          details: () {},
                          order: sides.add,
                          detailed: true))))));
      await tester.pumpAndSettle();
      return tester.getSize(find.byType(MarketRow)).height;
    }

    final empty = await draw(MarketPrice(row, session, null, now: now));
    expect(find.text('等待报价'), findsOneWidget);
    final stale = MarketPrice(stock, session, null, now: now);
    expect(stale.bid, isNull);
    expect(stale.executable, isFalse);
    expect(await draw(stale), empty);
    expect(find.text('报价过期'), findsOneWidget);
    expect(find.textContaining('仅供参考'), findsOneWidget);
    await tester.tap(find.text('326.47'));
    expect(sides, isEmpty);
    const tick = QuoteTick(
        symbol: 'AAPL', group: 'g', buy: 329, sell: 329.5, timestamp: now);
    expect(await draw(MarketPrice(stock, session, tick, now: now)), empty);
    expect(find.textContaining('仅供参考'), findsNothing);
    await tester.tap(find.text('329.50'));
    expect(sides, ['BUY']);
    final offline = MarketPrice(stock, session, null,
        now: now, previous: tick, reconnecting: true);
    expect(await draw(offline), empty);
    expect(find.text('重新连接中'), findsOneWidget);
    await tester.tap(find.text('329.50'));
    expect(sides, ['BUY']);
  });
  testWidgets(
      '320px wide dark board shows prior quote, shortcuts and never trades a closed price',
      (tester) async {
    tester.view.physicalSize = const Size(320, 670);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.resetPhysicalSize);
    addTearDown(tester.view.resetDevicePixelRatio);
    final book = MarketBook()
      ..replace([stock])
      ..calendar({'AAPL': false});
    addTearDown(book.dispose);
    int orders = 0, details = 0, charts = 0;
    await tester.pumpWidget(MaterialApp(
        theme: AppTheme.dark,
        home: Scaffold(
            body: MediaQuery(
                data: const MediaQueryData(
                    size: Size(320, 670), textScaler: TextScaler.linear(1.25)),
                child: MarketBoard(
                    book: book,
                    watch: const {},
                    toggle: (_) {},
                    save: (_) {},
                    open: (_) => charts++,
                    order: (_, __) => orders++,
                    details: (_) => details++,
                    refresh: () async {})))));
    await tester.pumpAndSettle();
    expect(find.text('等待报价'), findsNothing);
    expect(find.text('收盘 328.66'), findsOneWidget);
    expect(find.textContaining('点差 0.12'), findsOneWidget);
    await tester.tap(find.text('326.35'));
    expect(orders, 0);
    await tester.drag(find.text('326.47'), const Offset(-125, 0));
    await tester.pumpAndSettle();
    expect(find.text('合约详情'), findsOneWidget);
    for (final button
        in tester.widgetList<FilledButton>(find.byType(FilledButton))) {
      expect(button.onPressed, isNull);
    }
    await tester.tap(find.text('合约详情'));
    await tester.pumpAndSettle();
    expect(details, 1);
    await tester.longPress(find.text('AAPL'));
    await tester.pumpAndSettle();
    await tester.tap(find.text('查看图表'));
    await tester.pumpAndSettle();
    expect(charts, 1);
    expect(orders, 0);
    await tester.tap(find.byTooltip('切换为简洁行情'));
    await tester.pumpAndSettle();
    expect(find.text('收盘 328.66'), findsNothing);
    expect(find.text('326.35'), findsOneWidget);
    expect(tester.takeException(), isNull);
  });
  testWidgets(
      'picker retains the last bid and a status for a closed instrument',
      (tester) async {
    final book = MarketBook()
      ..replace([stock])
      ..calendar({'AAPL': false});
    addTearDown(book.dispose);
    await tester.pumpWidget(MaterialApp(
        home: Scaffold(
            body: SymbolPicker(book: book, selected: stock, watch: const {}))));
    await tester.pumpAndSettle();
    expect(find.text('假期休市'), findsOneWidget);
    expect(find.text('326.35'), findsOneWidget);
    await tester.enterText(find.byType(TextField), '苹果');
    await tester.pumpAndSettle();
    expect(find.text('AAPL'), findsOneWidget);
  });
  testWidgets('direction restrictions disable only affected prices',
      (tester) async {
    String? result;
    final q = QuoteTick(
        symbol: 'EURUSD',
        group: 'g',
        buy: 1.1,
        sell: 1.11,
        timestamp: DateTime.now().millisecondsSinceEpoch);
    await tester.pumpWidget(MaterialApp(
        home: Scaffold(
            body: TwoWayPrice(
                quote: q,
                digits: 2,
                canSell: false,
                select: (s) => result = s))));
    await tester.tap(find.text('1.10'));
    expect(result, isNull);
    await tester.tap(find.text('1.11'));
    expect(result, 'BUY');
  });
}
