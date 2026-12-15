class CalendarEvent {
  const CalendarEvent({
    required this.id,
    required this.eventId,
    required this.name,
    required this.timestamp,
    required this.impact,
    this.countryCode,
    this.countryName,
    this.actual,
    this.forecast,
    this.previous,
    this.description,
  });

  factory CalendarEvent.fromJson(Map<String, dynamic> json) => CalendarEvent(
        id: '${json['id'] ?? ''}',
        eventId: '${json['eventId'] ?? ''}',
        name: '${json['name'] ?? ''}',
        timestamp: _toInt(json['timestamp']),
        impact: _toInt(json['impact']),
        countryCode: json['countryCode'] as String?,
        countryName: json['countryName'] as String?,
        actual: json['actual'] as String?,
        forecast: json['forecast'] as String?,
        previous: json['previous'] as String?,
        description: json['description'] as String?,
      );

  final String id;
  final String eventId;
  final String name;
  final int timestamp;
  final int impact;
  final String? countryCode;
  final String? countryName;
  final String? actual;
  final String? forecast;
  final String? previous;
  final String? description;
}

class Signal {
  const Signal({
    required this.id,
    required this.symbol,
    required this.direction,
    required this.timeframe,
    required this.expectedMove,
    required this.targetPrice,
    required this.pivotPrice,
    this.tradeSymbol,
    this.currentPrice,
    this.preferredScenario,
  });

  factory Signal.fromJson(Map<String, dynamic> json) => Signal(
        id: '${json['id'] ?? ''}',
        symbol: '${json['symbol'] ?? ''}',
        direction: '${json['direction'] ?? 'neutral'}',
        timeframe: '${json['timeframe'] ?? ''}',
        expectedMove: '${json['expectedMove'] ?? ''}',
        targetPrice: '${json['targetPrice'] ?? ''}',
        pivotPrice: '${json['pivotPrice'] ?? ''}',
        tradeSymbol: json['tradeSymbol'] as String?,
        currentPrice: json['currentPrice'] as String?,
        preferredScenario: json['preferredScenario'] as String?,
      );

  final String id;
  final String symbol;
  final String direction;
  final String timeframe;
  final String expectedMove;
  final String targetPrice;
  final String pivotPrice;
  final String? tradeSymbol;
  final String? currentPrice;
  final String? preferredScenario;
}

class NewsItem {
  const NewsItem({
    required this.id,
    required this.title,
    required this.publishedAt,
    this.summary,
    this.content,
    this.author,
    this.sourceAdapter,
    this.sourceTier,
    this.sentiment,
  });

  factory NewsItem.fromJson(Map<String, dynamic> json) => NewsItem(
        id: '${json['id'] ?? ''}',
        title: '${json['title'] ?? ''}',
        publishedAt: _toInt(json['publishedTimestamp']),
        summary: json['summary'] as String?,
        content: json['content'] as String?,
        author: json['author'] as String?,
        sourceAdapter: json['sourceAdapter'] as String?,
        sourceTier: json['sourceTier'] as String?,
        sentiment: json['sentiment'] as String?,
      );

  final String id;
  final String title;
  final int publishedAt;
  final String? summary;
  final String? content;
  final String? author;
  final String? sourceAdapter;
  final String? sourceTier;
  final String? sentiment;
}

int _toInt(dynamic value) =>
    value is num ? value.toInt() : int.tryParse('$value') ?? 0;
