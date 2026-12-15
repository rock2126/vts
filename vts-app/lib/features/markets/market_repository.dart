import '../../core/network/vts_api_client.dart';

class MarketRepository {
  const MarketRepository(this._api);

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

  Future<dynamic> estimateMargin(Map<String, dynamic> order) async {
    final data = await _api.postJson(
        '/api/trade-core/coreApi/orders/newOrderMargin', order);
    return data['value'] ?? data;
  }

  Future<void> createMarketOrder(Map<String, dynamic> order) async {
    await _api.postJson('/api/trade-core/coreApi/orders/createOrder', order);
  }

  static List<Map<String, dynamic>> _list(dynamic value) => value is List
      ? value
          .whereType<Map>()
          .map((row) => Map<String, dynamic>.from(row))
          .toList()
      : const [];
}
