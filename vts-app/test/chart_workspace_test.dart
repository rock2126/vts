import 'package:flutter_secure_storage/flutter_secure_storage.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/features/markets/chart_history.dart';
import 'package:vts_app/features/markets/chart_preview.dart';
import 'package:vts_app/features/markets/chart_workspace.dart';

class _History extends Fake implements ChartHistory {
  @override
  String get symbol => 'AAPL';
  bool fail = false;
  int calls = 0;
  @override
  Future<Map<String, dynamic>> load(Map params) async {
    calls++;
    expect(params['klineType'], '15min');
    expect(params['first'], true);
    if (fail) throw const FormatException();
    return {
      'bars': ['1000,1,3,1,2,1000'],
      'buckets': []
    };
  }
}

void main() {
  TestWidgetsFlutterBinding.ensureInitialized();
  setUp(() => FlutterSecureStorage.setMockInitialValues({}));
  test('only the latest valid instrument and interval survive account restart',
      () async {
    final first = ChartWorkspace('a');
    final next = ChartWorkspace('a');
    final other = ChartWorkspace('b');
    addTearDown(next.dispose);
    addTearDown(other.dispose);
    expect(await first.recent(), isNull);
    await Future.wait(
        [first.remember('group/AAPL', '5'), first.remember('group/AMD', '1D')]);
    expect(await first.remember('AAPL', '15'), isFalse);
    expect(await first.remember('group/AAPL', '0'), isFalse);
    first.dispose();
    expect(await first.remember('group/AAPL', '1D'), isFalse);
    expect(await next.recent(), (instrument: 'group/AMD', interval: '1D'));
    expect(await other.recent(), isNull);
    expect((await next.read('group/AMD')).layout, isNull);
  });
  test(
      'saved layout, theme and interval are scoped to account, group and symbol',
      () async {
    final workspace = ChartWorkspace('a');
    final other = ChartWorkspace('b');
    addTearDown(workspace.dispose);
    addTearDown(other.dispose);
    const key = 'group/AAPL';
    final first = workspace.save(key, '5', {'drawing': 'line'}, dark: false);
    final last = workspace.save(key, '1D', {'study': 'MACD'}, dark: true);
    final result = await workspace.read(key);
    expect(await first, isTrue);
    expect(await last, isTrue);
    expect(result.layout, {'study': 'MACD'});
    expect(result.interval, '1D');
    expect(result.dark, true);
    for (final name in ['other/AAPL', 'group/AMD']) {
      expect((await workspace.read(name)).layout, isNull);
    }
    expect((await other.read(key)).layout, isNull);
    expect(await workspace.save(key, 'bad', {}, dark: false), isFalse);
    expect(
        await workspace.save(key, '5', {'text': 'x' * ChartWorkspace.maxLayout},
            dark: false),
        isFalse);
    expect((await workspace.read(key)).interval, '1D');
  });
  test('invalid persisted JSON and closed sessions cannot overwrite layouts',
      () async {
    final workspace = ChartWorkspace('session');
    await workspace.save('group/AAPL', '5', {}, dark: true);
    const storage = FlutterSecureStorage();
    final key = (await storage.readAll()).keys.single;
    expect(key.contains('AAPL'), isFalse);
    await storage.write(key: key, value: '{');
    expect((await workspace.read('group/AAPL')).layout, isNull);
    workspace.dispose();
    expect(await workspace.save('group/AAPL', '5', {}, dark: true), isFalse);
  });
  test('first page is used once for exactly one instrument and interval',
      () async {
    final now = DateTime.utc(2026, 12, 18);
    final history = _History();
    final page = ChartFirstPage(history, '15', now: now);
    final good = {
      'first': true,
      'symbol': 'AAPL',
      'klineType': '15min',
      'klineTime': now.millisecondsSinceEpoch
    };
    for (final params in [
      {...good, 'first': false},
      {...good, 'symbol': 'AMD'},
      {...good, 'klineType': '30min'},
      {...good, 'klineTime': 1},
    ]) {
      expect(await page.consume(params, at: now), isNull);
    }
    expect((await page.consume(good, at: now))?['bars'], isNotEmpty);
    expect(await page.consume(good, at: now), isNull);
    expect(history.calls, 1);
    for (final age in [-1, 15]) {
      final stale = ChartFirstPage(history, '15', now: now);
      expect(await stale.consume(good, at: now.add(Duration(seconds: age))),
          isNull);
    }
    history.fail = true;
    expect(await ChartFirstPage(history, '15', now: now).consume(good, at: now),
        isNull);
  });
  test(
      'preview draws valid history in chronological order and rejects bad bars',
      () {
    const good = '1000,1,3,1,2,1000';
    expect(previewBars(['2000,2,3,1,1,2000', good]).map((b) => b.time),
        [1000, 2000]);
    for (final bad in [
      null,
      '1000,1',
      '0,1,3,1,2,0',
      '10,1,1,1,2,10',
      '10,1,3,1,NaN,10',
      '10,1,3,1,0,10',
      good
    ]) {
      expect(previewBars([good, bad]), isEmpty);
    }
  });
}
