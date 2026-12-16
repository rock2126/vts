import '../../core/network/vts_api_client.dart';

const periods = {
  '1': '1min',
  '5': '5min',
  '15': '15min',
  '30': '30min',
  '60': '60min',
  '240': '4hour',
  '1D': '1day',
  '1W': '1week',
  '1M': '1mon',
};

class ChartHistory {
  const ChartHistory(this.api, this.symbol);
  final VtsApiClient api;
  final String symbol;

  Future<Map<String, dynamic>> load(Map params) async {
    final end = params['klineTime'];
    final type = params['klineType'];
    if (!periods.containsValue(type) ||
        end is! int ||
        end <= 0 ||
        end > 8640000000000000) {
      throw const FormatException('无效的图表请求');
    }
    final data = await api
        .getJson('/api/trade-market/marketApi/kline/symbol/klineList', query: {
      'symbol': symbol,
      'chart': true,
      'first': params['first'] == true,
      'current': 1,
      'size': 200,
      'klineTime': end,
      'klineType': type,
    });
    if (data['bars'] is! List || data['buckets'] is! List) {
      throw const FormatException('K 线数据格式错误');
    }
    return {'bars': data['bars'], 'buckets': data['buckets']};
  }
}
