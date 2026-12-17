import '../home/assets_page.dart';
import '../../core/network/vts_api_client.dart';

class MarketRepository {
  const MarketRepository(this._api, {this.account, this.refreshAccount});
  final Future<void> Function()? refreshAccount;

  Future<List<Map<String, dynamic>>> positions(String accountId) async {
    final data = await _api
        .getJson('/api/trade-core/coreApi/orders/bgaOrderPage', query: {
      'status': 'BAG',
      'accountId': accountId,
      'current': 1,
      'size': 999
    });
    final records = data['records'];
    if (records is! List) throw const FormatException('缺少持仓快照');
    final rows = _list(records);
    final total = int.tryParse('${data['total']}');
    if (rows.length != records.length ||
        (total != null && total != rows.length) ||
        (total == null && rows.length >= 999) ||
        rows.any((r) =>
            r['tradeAccountId'] != null &&
            '${r['tradeAccountId']}' != accountId)) {
      throw const FormatException('持仓快照不完整');
    }
    return rows;
  }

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
