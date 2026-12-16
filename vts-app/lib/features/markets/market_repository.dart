import '../home/assets_page.dart';
import '../../core/network/vts_api_client.dart';

class MarketRepository {
  const MarketRepository(this._api, {this.account});
  final TradingAccount? account;

  final VtsApiClient _api;

  Future<List<Map<String, dynamic>>> symbols(String accountId) async {
    final data = await _api.getJson(
      '/api/trade-core/coreApi/account/tradeSymbolList',
      query: {'accountId': accountId},
    );
    return _list(data['value'] ?? data['items']);
  }

  Future<Map<String, dynamic>> holiday(String symbol) => _api.getJson(
        '/api/trade-core/coreApi/holiday/symbolIsHoliday',
        query: {'symbols': symbol},
      );

  Future<String> estimateMargin(Map<String, dynamic> order) async {
    final data = await _api.postJson(
        '/api/trade-core/coreApi/orders/newOrderMargin', order);
    final margin = data['value'];
    if (margin == null || double.tryParse('$margin')?.isFinite != true) {
      throw StateError('Missing margin');
    }
    return '$margin';
  }

  Future<Map<String, dynamic>> createMarketOrder(
      Map<String, dynamic> order) async {
    return _api.postJson('/api/trade-core/coreApi/orders/createOrder', order);
  }

  static List<Map<String, dynamic>> _list(dynamic value) => value is List
      ? value
          .whereType<Map>()
          .map((row) => Map<String, dynamic>.from(row))
          .toList()
      : const [];
}
