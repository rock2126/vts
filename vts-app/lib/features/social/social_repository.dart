import '../../core/network/vts_api_client.dart';

class SocialRepository {
  const SocialRepository(this._api);

  final VtsApiClient _api;

  Future<List<Map<String, dynamic>>> discovery() async {
    final data = await _api.getJson(
        '/api/trade-social/socialApi/lead/discovery',
        query: {'current': 1, 'size': 30});
    return _rows(data);
  }

  Future<Map<String, dynamic>> detail(String leadId) =>
      _api.getJson('/api/trade-social/socialApi/lead/detail',
          query: {'leadId': leadId});
  Future<void> follow(Map<String, dynamic> body) async {
    await _api.postJson('/api/trade-social/socialApi/follower/save', body);
  }

  Future<void> closeFollow(String followerId) async {
    await _api.getJson('/api/trade-social/socialApi/follower/close',
        query: {'followerId': followerId});
  }

  Future<List<Map<String, dynamic>>> management(
      {String state = 'in_progress'}) async {
    final data = await _api.getJson(
        '/api/trade-social/socialApi/follower/management/$state',
        query: {'current': 1, 'size': 30});
    return _rows(data);
  }

  Future<List<Map<String, dynamic>>> history({String? followerId}) async {
    final data = await _api.getJson(
        '/api/trade-social/socialApi/follower/management/history',
        query: {'followerId': followerId, 'current': 1, 'size': 50});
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
