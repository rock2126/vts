import 'package:flutter_test/flutter_test.dart';
import 'package:vts_app/features/markets/quote_stream.dart';

void main() {
  test('parses legacy comma-delimited quote frames', () {
    final tick =
        QuoteTick.fromMessage({'body': '1,1.1000,0,1.1002,0,source,EURUSD,7'});
    expect(tick.symbol, 'EURUSD');
    expect(tick.group, '7');
    expect(tick.timestamp, 1);
    expect(tick.buy, 1.1);
    expect(tick.sell, 1.1002);
  });

  test('parses structured quote frames', () {
    final tick = QuoteTick.fromMessage({
      'body': {
        'symbol': 'BTCUSD',
        'accountGroupId': 'crypto',
        'priceData': {
          'id': '1735636763941',
          'buy': 100,
          'sell': 101,
          'source': 'feed'
        },
      },
    });
    expect(tick.symbol, 'BTCUSD');
    expect(tick.sell, 101);
    expect(tick.timestamp, 1735636763941);
  });
}
