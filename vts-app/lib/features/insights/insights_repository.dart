import '../../core/models/insight_models.dart';
import '../../core/network/vts_api_client.dart';

class InsightsRepository {
  const InsightsRepository(this._api);

  final VtsApiClient _api;

  Future<List<CalendarEvent>> calendar(
      {String? keyword, String? impacts}) async {
    final now = DateTime.now().toUtc();
    final from = DateTime.utc(now.year, now.month, now.day);
    final to = from
        .add(const Duration(days: 1))
        .subtract(const Duration(milliseconds: 1));
    final data = await _api.getJson(
      '/api/trade-market/marketApi/public/economic-calendar/events',
      query: {
        'fromUtc': from.toIso8601String(),
        'toUtc': to.toIso8601String(),
        'eventType': 'all',
        'lang': _api.locale,
        if (keyword != null && keyword.trim().isNotEmpty)
          'keyword': keyword.trim(),
        if (impacts != null && impacts.isNotEmpty) 'impacts': impacts,
      },
    );
    return _list(data['items'])
        .map(CalendarEvent.fromJson)
        .toList(growable: false);
  }

  Future<Map<String, dynamic>> calendarDetail(CalendarEvent event) =>
      _api.getJson(
        '/api/trade-market/marketApi/public/economic-calendar/events/${Uri.encodeComponent(event.eventId)}/detail',
        query: {'eventDateId': event.id, 'lang': _api.locale},
      );

  Future<List<Signal>> signals(
      {String category = 'forex', String? keyword}) async {
    final data = await _api.getJson(
      '/api/trade-market/marketApi/public/trading-signals/list',
      query: {
        'category': category,
        'lang': _api.locale,
        if (keyword != null && keyword.trim().isNotEmpty)
          'keyword': keyword.trim(),
      },
    );
    return _list(data['items']).map(Signal.fromJson).toList(growable: false);
  }

  Future<NewsPage> news(
      {int page = 1, String? keyword, String? tier, String? sentiment}) async {
    final data = await _api.getJson(
      '/api/trade-market/marketApi/public/news/list',
      query: {
        'page': page,
        'pageSize': 10,
        'lang': _api.locale,
        if (keyword != null && keyword.trim().isNotEmpty)
          'keyword': keyword.trim(),
        if (tier != null && tier.isNotEmpty) 'tier': tier,
        if (sentiment != null && sentiment.isNotEmpty) 'sentiment': sentiment,
      },
    );
    return NewsPage(
      items:
          _list(data['items']).map(NewsItem.fromJson).toList(growable: false),
      hasMore: data['hasMore'] == true,
    );
  }

  Future<NewsItem> newsDetail(String id) async {
    final data = await _api.getJson(
      '/api/trade-market/marketApi/public/news/${Uri.encodeComponent(id)}',
      query: {'lang': _api.locale},
    );
    return NewsItem.fromJson(data);
  }

  static List<Map<String, dynamic>> _list(dynamic value) => value is List
      ? value
          .whereType<Map>()
          .map((item) => Map<String, dynamic>.from(item))
          .toList()
      : const [];
}

class NewsPage {
  const NewsPage({required this.items, required this.hasMore});

  final List<NewsItem> items;
  final bool hasMore;
}
