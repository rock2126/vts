import '../../core/network/vts_api_client.dart';

class FundingRepository {
  const FundingRepository(this._api);

  final VtsApiClient _api;

  Future<List<Map<String, dynamic>>> methods(
      {required int fundsType, required String accountId}) async {
    final data = await _api.getJson(
        '/api/trade-payment/paymentClient/common/fundsMethodPageList',
        query: {
          'fundsType': fundsType,
          'tradeAccountId': accountId,
          'current': 1,
          'size': 50
        });
    return _rows(data);
  }

  Future<Map<String, dynamic>> createDeposit(Map<String, dynamic> body) =>
      _api.postJson('/api/trade-payment/paymentClient/deposit/create', body);
  Future<Map<String, dynamic>> depositDetail(
          {String? id, String? channelId, required String accountId}) =>
      _api.getJson('/api/trade-payment/paymentClient/deposit/getOrderDetail',
          query: {
            'id': id,
            'channelId': channelId,
            'tradeAccountId': accountId
          });
  Future<void> cancelDeposit(String id) async {
    await _api.postJson(
        '/api/trade-payment/paymentClient/deposit/cancelDepositOrdder',
        {'id': id});
  }

  Future<void> submitCertificate(String id, String certificateUrl) async {
    await _api.postJson(
        '/api/trade-payment/paymentClient/deposit/submitCertificate',
        {'id': id, 'certificateUrl': certificateUrl});
  }

  Future<Map<String, dynamic>> createWithdrawal(Map<String, dynamic> body) =>
      _api.postJson('/api/trade-payment/paymentClient/withdrawl/create', body);
  Future<Map<String, dynamic>> withdrawalDetail(String id) =>
      _api.getJson('/api/trade-payment/paymentClient/withdrawl/getOrderDetail',
          query: {'id': id});

  Future<List<Map<String, dynamic>>> orders(
      {required bool deposit, required String accountId}) async {
    final path = deposit
        ? '/api/trade-payment/paymentClient/deposit/depositOrderList'
        : '/api/trade-payment/paymentClient/withdrawl/withdrawalOrderList';
    final data = await _api.getJson(path,
        query: {'tradeAccountId': accountId, 'current': 1, 'size': 50});
    return _rows(data);
  }

  Future<List<Map<String, dynamic>>> addresses({required bool bank}) async {
    final path = bank
        ? '/api/trade-payment/paymentClient/withdrawalBank/pageList'
        : '/api/trade-payment/paymentClient/withdrawalAddress/pageList';
    final data = await _api.getJson(path, query: {'current': 1, 'size': 50});
    return _rows(data);
  }

  static List<Map<String, dynamic>> _rows(Map<String, dynamic> data) {
    final rows = data['records'] ?? data['items'] ?? data['value'];
    return rows is List
        ? rows
            .whereType<Map>()
            .map((row) => Map<String, dynamic>.from(row))
            .toList()
        : const [];
  }
}
