import 'dart:async';
import 'dart:convert';
import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/features/home/assets_page.dart';
import 'package:vts_app/core/models/order_identity.dart';
import 'package:vts_app/features/markets/account_metrics.dart';
import 'package:vts_app/features/markets/quote_stream.dart';
import 'package:vts_app/features/markets/market_repository.dart';
import 'package:vts_app/core/network/vts_api_client.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';

const account = <String, dynamic>{
  'id': '42',
  'accountGroupId': 'g',
  'currencyUnit': 'USD',
  'currencyDecimal': 2,
  'money': '1000',
  'margin': '40',
  'isolatedMargin': 0,
  'usableAdvanceCharge': 'PROFIT_LOSS'
};
const position = <String, dynamic>{
  'id': 'p1',
  'symbol': 'GOLD',
  'tradeAccountId': '42',
  'buySell': 'BUY',
  'startPrice': '101',
  'orderVolume': '0.1',
  'conf': '{"contractSize":100,"profitCurrency":"USD"}',
  'marginType': 'CROSS_MARGIN',
  'compelCloseRatio': 50
};
QuoteTick quote(String symbol, double bid, double ask, {int age = 0}) =>
    QuoteTick(
        symbol: symbol,
        group: 'g',
        buy: bid,
        sell: ask,
        timestamp: DateTime.now().millisecondsSinceEpoch - age);
void main() {
  test('accountId and tradeAccountId must agree before valuation and actions',
      () {
    const longId = '9007199254740993';
    expect(orderBelongsTo({'accountId': longId}, longId), isTrue);
    expect(orderBelongsTo({'accountId': '7', 'tradeAccountId': longId}, longId),
        isFalse);
    expect(orderBelongsTo({}, longId), isFalse);
    expect(validOrderReceipt({'id': '1', 'accountId': '7'}, longId), isFalse);
    expect(validOrderReceipt({'id': '0'}, longId), isFalse);
    expect(validOrderReceipt({'id': longId}, longId), isTrue);
    final q = {'g/GOLD': quote('GOLD', 100, 101)};
    final dto = {...position, 'accountId': '42'}..remove('tradeAccountId');
    expect(AccountMetrics.calculate(account, [dto], q), isNotNull);
    expect(
        AccountMetrics.calculate(
            account,
            [
              {...dto, 'accountId': '7'}
            ],
            q),
        isNull);
  });

  test(
      'background polling keeps only the same fresh valuation and clears a failed or replaced snapshot',
      () async {
    final a = TradingAccount({...account, 'margin': 0});
    a.positions(Future.value([]));
    await a.snapshot.value;
    expect(a.metrics.value?.equity, '1000.00');
    expect(a.sameValuationInputs(TradingAccount({...a.fields})), isTrue);
    for (final key in [
      'accountGroupId',
      'id',
      'currencyUnit',
      'money',
      'margin',
      'usableAdvanceCharge'
    ]) {
      expect(
          a.sameValuationInputs(
              TradingAccount({...a.fields, key: 'different'})),
          isFalse);
    }
    final next = Completer<List<Map<String, dynamic>>>();
    a.positions(next.future, background: true);
    expect(a.metrics.value?.equity, '1000.00');
    next.completeError(const FormatException());
    await Future<void>.delayed(Duration.zero);
    expect(a.metrics.value, isNull);
    a.positions(Future.value([]));
    await a.snapshot.value;
    final obsolete = Completer<List<Map<String, dynamic>>>();
    a.positions(obsolete.future);
    expect(a.metrics.value, isNull);
    a.invalidate();
    obsolete.complete([]);
    await Future<void>.delayed(Duration.zero);
    expect(a.metrics.value, isNull);
    expect(a.isCurrent, isFalse);
  });
  test('BigDecimal fees and margins retain exact decimal scales', () {
    final m = AccountMetrics.calculate({
      ...account,
      'money': '10000',
      'margin': '1.840328',
      'isolatedMargin': '0E-8'
    }, [
      {
        ...position,
        'startPrice': '3680.656',
        'orderVolume': '0.01',
        'symbolDecimal': 3,
        'paidHandlingFees': '0E-8',
        'handlingFees': '-1',
        'interestFees': '1.25E-7'
      }
    ], {
      'g/GOLD': quote('GOLD', 3680.676, 3680.692)
    })!;
    expect(m.byPosition['p1'], '0.02');
    expect(m.equity, '9999.03');
    expect(m.available, '9997.19');
    expect(m.occupied, '1.84');
    expect(m.maintenance, '0.92');
    expect(m.rate, '543425.54');
    expect(AccountMetrics.estimated('1.23e+3', 2), '1230.00');
    expect(AccountMetrics.estimated('-1.25E-7', 10), '0.0000001250');
    for (final invalid in ['0E-', '1e999999', '1E-49', 'NaN']) {
      expect(AccountMetrics.estimated(invalid, 2), isNull);
    }
  });

  test('equity includes charges but gross position profit excludes them', () {
    final metrics = AccountMetrics.calculate(account, [
      {
        ...position,
        'handlingFees': '-1.35',
        'paidHandlingFees': '0.20',
        'interestFees': '-0.1'
      }
    ], {
      'g/GOLD': quote('GOLD', 100, 102)
    })!;
    expect(metrics.byPosition['p1'], '-10.00');
    expect(metrics.profit, '-11.65');
    expect(metrics.equity, '988.35');
    expect(metrics.available, '948.35');
    expect(metrics.rate, '2470.87');
    expect(metrics.maintenance, '20.00');
  });
  test('mixed positions use ask for shorts and deduct isolated equity once',
      () {
    final metrics = AccountMetrics.calculate({
      ...account,
      'isolatedMargin': 50,
      'usableAdvanceCharge': 'NOT_PROFIT_LOSS'
    }, [
      position,
      {
        ...position,
        'id': 'p2',
        'buySell': 'SELL',
        'marginType': 'ISOLATED_MARGIN',
        'orderMargin': '50',
        'interestFees': '-1'
      }
    ], {
      'g/GOLD': quote('GOLD', 102, 103)
    })!;
    expect(metrics.equity, '989.00');
    expect(metrics.available, '910.00');
    expect(metrics.crossEquity, '959.00');
    expect(metrics.rate, '2397.50');
  });
  test('fx conversion uses account group, side, and direct or inverse quote',
      () {
    final p = {
      ...position,
      'conf': {'contractSize': 100, 'profitCurrency': 'JPY'}
    };
    final q = {'g/GOLD': quote('GOLD', 102, 103)};
    expect(AccountMetrics.calculate(account, [p], q), isNull);
    expect(
        AccountMetrics.calculate(
                account, [p], {...q, 'g/USDJPY': quote('USDJPY', 150, 151)})!
            .profit,
        '0.06');
    expect(
        AccountMetrics.calculate(account, [
          {...p, 'buySell': 'SELL'}
        ], {
          ...q,
          'g/JPYUSD': quote('JPYUSD', 0.006, 0.007)
        })!
            .profit,
        '-0.14');
    expect(
        AccountMetrics.calculate(account, [position],
            {'g/GOLD': quote('GOLD', 100, 102, age: 16000)}),
        isNull);
    expect(
        AccountMetrics.calculate(
            account,
            [
              {...position, 'tradeAccountId': 'other'}
            ],
            q),
        isNull);
  });
  test(
      'empty vs partial snapshot, never divide by zero or by a rounded estimate',
      () {
    final flat = AccountMetrics.calculate({...account, 'margin': 0}, [], {})!;
    expect(flat.rate, isNull);
    expect(flat.available, '1000.00');
    expect(AccountMetrics.calculate(account, [], {}), isNull);
    expect(AccountMetrics.capacity('500', '0', 2), isNull);
    expect(AccountMetrics.capacity('500', '-12.567', 2), '39.78');
    expect(AccountMetrics.estimated('-1.239', 2), '1.23');
  });
  test('truncated pages or a mismatched account cannot supply account totals',
      () async {
    for (final data in [
      {
        'records': [position],
        'total': 2
      },
      {
        'records': [
          {...position, 'tradeAccountId': '43'}
        ],
        'total': 1
      },
      {
        'records': [
          {...position, 'accountId': '43'}
        ],
        'total': 1
      }
    ]) {
      final api = VtsApiClient(
          client: MockClient((r) async =>
              http.Response(jsonEncode({'success': true, 'data': data}), 200)));
      await expectLater(
          MarketRepository(api).positions('42'), throwsFormatException);
      api.close();
    }
  });
}
