import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/features/markets/market_book.dart';
import 'package:vts_app/features/markets/market_session.dart';
import 'package:vts_app/features/markets/quote_stream.dart';
import 'package:vts_app/features/markets/symbol_list.dart';

const week = [
  'MONDAY',
  'TUESDAY',
  'WEDNESDAY',
  'THURSDAY',
  'FRIDAY',
  'SATURDAY',
  'SUNDAY'
];
Map<String, dynamic> stocks() => {
      for (final (index, name) in week.indexed)
        name: {
          'timeZone': 'America/New_York',
          'isAlone': false,
          'price': [
            if (index < 5) {'start': 570, 'end': 960}
          ],
          'trade': []
        }
    };
final stock = {
  'symbol': 'AAPL',
  'accountGroupId': 'g',
  'classify': '50',
  'symbolConf': {'tradeTimeConf': jsonEncode(stocks())}
};

void main() {
  test('raw VTS schedules use New York time, with a half-open session and DST',
      () {
    final hours = ContractHours.parse(jsonEncode(stocks()))!;
    for (final (month, utc) in [(7, 13), (12, 14)]) {
      final start = DateTime.utc(2026, month, 1, utc, 30);
      expect(hours.isOpen(start.subtract(const Duration(minutes: 1))), isFalse);
      expect(hours.isOpen(start), isTrue);
      expect(hours.isOpen(start.add(const Duration(minutes: 389))), isTrue);
      expect(hours.isOpen(start.add(const Duration(minutes: 390))), isFalse);
      expect(hours.status(start, holidayAllowed: false).state,
          SessionState.holiday);
      expect(hours.status(start, holidayAllowed: null).canTrade, isFalse);
    }
    final date = DateTime.utc(2026, 12, 18, 3, 36);
    final closed = hours.status(date, holidayAllowed: true);
    expect(closed.label, '休市');
    expect(closed.nextOpen, DateTime.utc(2026, 12, 18, 14, 30));
    expect(hours.nextOpen(DateTime.utc(2026, 12, 11, 22)),
        DateTime.utc(2026, 12, 14, 14, 30));
    expect(hours.nextOpen(DateTime.utc(2026, 3, 6, 22)),
        DateTime.utc(2026, 3, 9, 13, 30));
  });
  test('split sessions, independent trade times and legacy inclusive end', () {
    final legacy = ContractHours.parse([
      {
        'weekDay': 'MONDAY',
        'isAlone': '1',
        'price': [360, 400],
        'trade': [361, 400, 500, 600]
      }
    ])!;
    final date = DateTime.parse('2026-11-30T06:00:00+08:00');
    expect(legacy.isOpen(date), isFalse);
    expect(legacy.isOpen(date.add(const Duration(minutes: 40))), isTrue);
    expect(legacy.nextOpen(date.add(const Duration(minutes: 41))),
        date.add(const Duration(minutes: 140)));
    expect(
        ContractHours.parse({
          'MONDAY': {
            'price': [5]
          }
        }),
        isNull);
    expect(ContractHours.parse('bad'), isNull);
    expect(
        ContractHours.parse({
          'MONDAY': {'timeZone': 'nonsense', 'price': []}
        }),
        isNull);
  });
  test(
      'spring gaps and repeated fall minutes are projected from absolute instants',
      () {
    final hours = ContractHours.parse([
      for (final day in week)
        {
          'weekDay': day,
          'timeZone': 'America/New_York',
          'price': day == 'SUNDAY' ? [90, 105, 135, 150] : []
        }
    ])!;
    expect(hours.nextOpen(DateTime.utc(2026, 3, 8, 6, 46)),
        DateTime.utc(2026, 3, 15, 5, 30));
    expect(hours.nextOpen(DateTime.utc(2026, 11, 1, 5, 46)),
        DateTime.utc(2026, 11, 1, 6, 30));
  });
  test(
      'closed markets show the newest complete tick even when the day was backfilled',
      () {
    const quote = QuoteTick(
        symbol: 'AAPL', group: 'g', buy: 21, sell: 22, timestamp: 1500);
    final row = <String, dynamic>{
      ...stock,
      'symbolNewTicker': {'time': '1000', 'close': '19', 'open': '20'},
      'symbolNewPrice': {'id': '1100', 'buy': 10, 'sell': 12},
      'symbolClosingQuote': {
        'id': '1300',
        'buy': 11,
        'sell': 12,
        'sessionStart': 1000
      }
    };
    expect(closingPair(row, null, 2000)?.bid, 11);
    expect(closingPair(row, quote, 2000)?.bid, 21);
    expect(closingPair(row, quote, 1400)?.bid, 11);
    row['symbolClosingQuote']['sessionStart'] = 999;
    expect(closingPair(row, null, 2000)?.bid, 10);
    row['symbolNewPrice']['sell'] = 8;
    expect(closingPair(row, null, 2000), isNull);
    row['symbolNewPrice'] = {'id': 900, 'buy': 9, 'sell': 10};
    expect(closingPair(row, null, 2000), (bid: 9.0, ask: 10.0, time: 900));
    row['symbolClosingQuote'] = {
      'id': 950,
      'buy': 12,
      'sell': 13,
      'sessionStart': 500
    };
    expect(closingPair(row, null, 2000)?.time, 950);
    row['symbolClosingQuote']['id'] = 300;
    expect(closingPair(row, null, 2000)?.time, 900);
    final p = MarketPrice(row, const SessionStatus(SessionState.closed), quote,
        now: 1550);
    expect(p.change, closeTo(-5, .001));
    expect(p.live, isNull);
    expect(p.executable, isFalse);
    expect(p.label, '休市');
  });
  test(
      'previous closing tick is visible on a closed contract and never executable',
      () {
    final prior = DateTime.parse('2026-12-16T20:59:00Z').millisecondsSinceEpoch;
    final start = DateTime.parse('2026-12-16T22:00:00Z').millisecondsSinceEpoch;
    final now = DateTime.parse('2026-12-18T03:45:00Z').millisecondsSinceEpoch;
    final row = <String, dynamic>{
      ...stock,
      'symbolNewTicker': {'time': start, 'open': '100', 'close': '103'},
      'symbolNewPrice': {'id': '$prior', 'buy': '120', 'sell': '120.02'},
      'symbolClosingQuote': {
        'id': prior - 5000,
        'sessionStart': start - 86400000,
        'buy': 88,
        'sell': 89
      }
    };
    final closed = MarketPrice(
        row, const SessionStatus(SessionState.closed), null,
        now: now);
    expect(closed.last, (bid: 120.0, ask: 120.02, time: prior));
    expect(closed.change, closeTo(3, .001));
    expect(closed.spread, '0.02');
    expect(closed.executable, isFalse);
    expect(closed.live, isNull);
    final open = MarketPrice(row, const SessionStatus(SessionState.open), null,
        now: now);
    expect(open.executable, isFalse);
    expect(open.bid, isNull);
    expect(open.last, isNull);
    row.remove('symbolClosingQuote');
    for (final bad in [
      {'id': prior, 'buy': 20},
      {'id': prior, 'sell': 21},
      {'id': prior, 'buy': 21, 'sell': 19},
      {'id': now + 1, 'buy': 21, 'sell': 22},
      {'id': prior, 'buy': -1, 'sell': 1},
      {'id': prior, 'buy': 1, 'sell': double.infinity},
    ]) {
      row['symbolNewPrice'] = bad;
      expect(closingPair(row, null, now), isNull);
    }
  });
  test(
      'a late first tick remains display-only and cannot feed charts or valuation',
      () async {
    final book = MarketBook()..replace([stock]);
    addTearDown(book.dispose);
    final ticks = <QuoteTick>[];
    final sub = book.ticks(stock).listen(ticks.add);
    addTearDown(sub.cancel);
    final now = DateTime.now();
    final id = now.millisecondsSinceEpoch - 60000;
    for (final (group, stamp, bid, ask) in [
      ('g', id, 80.0, 81.0),
      ('g', id - 1, 45.0, 46.0),
      ('g', id + 1, 89.0, 88.0),
      ('x', id + 2, 99.0, 100.0)
    ]) {
      book.accept(QuoteTick(
          symbol: 'AAPL', group: group, timestamp: stamp, buy: bid, sell: ask));
    }
    await Future<void>.delayed(Duration.zero);
    expect(ticks, isEmpty);
    expect(book.quotes, isEmpty);
    expect(book.latest(stock), isNull);
    book.calendar({'AAPL': false});
    final price = book.price(stock, at: now);
    expect(price.last, (bid: 80.0, ask: 81.0, time: id));
    expect(price.executable, isFalse);
    book.replace([]);
    expect(book.price(stock, at: now).reference, isNull);
  });
  test('calendar and quotes are scoped to the loaded group and connection', () {
    final book = MarketBook()..replace([stock]);
    addTearDown(book.dispose);
    final open = DateTime.utc(2026, 12, 18, 16);
    expect(book.status(stock, at: open).canTrade, isFalse);
    book.calendar({'AAPL': true});
    expect(book.status(stock, at: open).canTrade, isTrue);
    book.calendar({'AAPL': false});
    expect(book.status(stock, at: open).state, SessionState.holiday);
    final stamp = DateTime.now().millisecondsSinceEpoch;
    for (final (g, t) in [
      ('wrong', stamp),
      ('g', stamp + 60000),
      ('g', stamp),
      ('g', stamp - 1)
    ]) {
      book.accept(
          QuoteTick(symbol: 'AAPL', group: g, timestamp: t, buy: 1, sell: 2));
    }
    expect(book.quotes.length, 1);
    expect(book.latest(stock)?.timestamp, stamp);
    book.connection(retry: true);
    expect(book.latest(stock), isNull);
    book.connection(retry: false);
    book.accept(QuoteTick(
        symbol: 'AAPL', group: 'g', timestamp: stamp - 1, buy: 2, sell: 3));
    expect(book.latest(stock), isNull);
    book.calendar({'AAPL': false});
    expect(book.price(stock).bid, 1);
    book.replace([
      {
        ...stock,
        'symbolNewTicker': {'close': 123.45}
      }
    ]);
    book.calendar({'AAPL': false});
    expect(book.price(stock).close, 123.45);
    expect(book.price(stock).executable, isFalse);
  });
  test('pair separators and common Chinese labels match, watch order persists',
      () {
    final rows = [
      stock,
      {'symbol': 'EURUSD', 'classify': 30},
      {'symbol': 'XAUUSD', 'classify': 20}
    ];
    final watch = {'XAUUSD', 'AAPL'};
    expect(filterSymbols(rows, watch, '自选', '').first['symbol'], 'XAUUSD');
    for (final q in ['eur / usd', '欧元美元', 'EuR／uSd']) {
      expect(filterSymbols(rows, watch, '全部', q).single['symbol'], 'EURUSD');
    }
    expect(filterSymbols(rows, watch, '全部', '黄金').single['symbol'], 'XAUUSD');
    expect(filterSymbols(rows, watch, '股票', '苹果').single['symbol'], 'AAPL');
  });
  test('SymbolHolidayStatus parses new contract and skips holiday + weekend',
      () {
    expect(SymbolHolidayStatus.tryParse(null), isNull);
    expect(SymbolHolidayStatus.tryParse(true), isNull);
    expect(SymbolHolidayStatus.tryParse({'isHoliday': 'yes'}), isNull);
    expect(SymbolHolidayStatus.tryParse({'isHoliday': false})?.tradingAllowed,
        isTrue);

    final xmasStart =
        DateTime.parse('2026-12-25T06:10:00+08:00').millisecondsSinceEpoch;
    final xmasEnd =
        DateTime.parse('2026-12-26T06:10:00+08:00').millisecondsSinceEpoch;
    final nyStart =
        DateTime.parse('2027-01-01T07:10:00+08:00').millisecondsSinceEpoch;
    final nyEnd =
        DateTime.parse('2027-01-02T07:10:00+08:00').millisecondsSinceEpoch;

    final parsed = SymbolHolidayStatus.tryParse({
      'isHoliday': true,
      'endTime': xmasEnd,
      'windows': [
        {'startTime': xmasStart, 'endTime': xmasEnd},
        {'startTime': nyStart, 'endTime': nyEnd},
        {'startTime': nyEnd, 'endTime': nyStart},
        'malformed',
      ],
    })!;
    expect(parsed.isHoliday, isTrue);
    expect(parsed.tradingAllowed, isFalse);
    expect(parsed.endTime, xmasEnd);
    expect(parsed.windows.length, 2);

    final hours = ContractHours.parse(jsonEncode(stocks()))!;
    final now = DateTime.parse('2026-12-25T17:57:00+08:00');
    final status = hours.status(
      now,
      holidayAllowed: parsed.tradingAllowed,
      holidayEndTime: parsed.endTime,
      holidayRanges: parsed.windows,
    );
    expect(status.state, SessionState.holiday);
    // AAPL opens Monday 2026-12-28 09:30 EST (14:30 UTC / 22:30 CST)
    expect(status.nextOpen, DateTime.utc(2026, 12, 28, 14, 30));

    // Also verify GER40-style cross-year New Year holiday skips weekend to Monday 2027-01-04
    final crossYear = ContractHours.parse([
      for (final day in week)
        {
          'weekDay': day,
          'timeZone': 'America/New_York',
          'price': (day == 'SATURDAY' || day == 'SUNDAY') ? [] : [0, 1440],
        }
    ])!;
    final dec31 = DateTime.parse('2026-12-31T12:00:00+08:00');
    final nyCross = SymbolHolidayStatus.tryParse({
      'isHoliday': true,
      'endTime':
          DateTime.parse('2027-01-02T08:30:00+08:00').millisecondsSinceEpoch,
      'windows': [
        {
          'startTime': DateTime.parse('2026-12-31T08:30:00+08:00')
              .millisecondsSinceEpoch,
          'endTime': DateTime.parse('2027-01-02T08:30:00+08:00')
              .millisecondsSinceEpoch,
        }
      ],
    })!;
    final crossStatus = crossYear.status(
      dec31,
      holidayAllowed: nyCross.tradingAllowed,
      holidayEndTime: nyCross.endTime,
      holidayRanges: nyCross.windows,
    );
    expect(crossStatus.state, SessionState.holiday);
    // 2027-01-02 08:30 CST is Friday 19:30 EST, still open in [0,1440), so opens right at endTime!
    expect(crossStatus.nextOpen, DateTime.parse('2027-01-02T00:30:00Z'));

    // With MarketBook integration
    final book = MarketBook()..replace([stock]);
    addTearDown(book.dispose);
    book.calendar({'AAPL': parsed.tradingAllowed},
        holidayStatuses: {'AAPL': parsed});
    final bookStatus = book.status(stock, at: now);
    expect(bookStatus.state, SessionState.holiday);
    expect(bookStatus.nextOpen, DateTime.utc(2026, 12, 28, 14, 30));
  });
}
