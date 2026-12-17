export type SourceTier = "official" | "wire" | "market";
export type SentimentLabel = "bullish" | "bearish" | "neutral";

export interface CalendarEventItem {
	id: string;
	eventId: string;
	name: string;
	period: string;
	countryCode: string;
	countryName: string;
	currencyCode: string;
	dateUtc: string;
	timestamp: number;
	impact: number;
	eventType: "economic" | "holiday";
	actual: string | null;
	forecast: string | null;
	previous: string | null;
	actualNum: number | null;
	forecastNum: number | null;
	previousNum: number | null;
	unit: string;
	description: string | null;
	source: string | null;
	hasHistory: boolean;
	revisionCount?: number;
}

export interface CalendarRevisionItem {
	revisionId: number;
	eventDateId: string;
	eventId: string;
	lang: string;
	eventName: string;
	countryCode: string;
	fieldName: "actual" | "forecast" | "previous";
	oldValue: string | null;
	newValue: string | null;
	detectedAt: string;
}

export interface CalendarHistoryPoint {
	id: string;
	dateUtc: string;
	timestamp: number;
	actual: number | null;
	forecast: number | null;
	previous: number | null;
	displayActual: string | null;
	displayForecast: string | null;
	displayPrevious: string | null;
	unit: string;
	period: string;
}

export interface CalendarDetailPayload {
	event: CalendarEventItem | null;
	description: string;
	source: string;
	unit: string;
	history: CalendarHistoryPoint[];
}

export interface NewsArticleItem {
	id: string;
	title: string;
	summary: string;
	content: string;
	author: string;
	sourceAdapter?: string;
	sourceTier?: SourceTier;
	sentiment?: SentimentLabel;
	sentimentScore?: number;
	aiImpact?: string | null;
	aiEnriched?: boolean;
	publishedAtUtc: string;
	publishedTimestamp: number;
	imageUrl: string | null;
	coverVariant: string;
	tags: string[];
	tagCodes: string[];
	breaking: boolean;
	sourceUrl: string | null;
}

export interface TradingSignalItem {
	id: string;
	symbol: string;
	tradeSymbol: string;
	category: "forex" | "crypto" | "stocks" | "indices" | "commodities";
	timeframe: string;
	publishedAtUtc: string;
	publishedTimestamp: number;
	publishedLabel: string;
	direction: "bullish" | "bearish";
	expectedMove: string;
	targetPrice: string;
	pivotPrice: string;
	currentPrice: string;
	resistances: string[];
	supports: string[];
	decimals: number;
	xLabels: string[];
	chartImageUrl: string | null;
	preferredScenario: string;
	alternativeScenario: string;
	attribution: string;
}

export interface SourceProvenance {
	adapter: string;
	tier: SourceTier;
	count: number;
	ok: boolean;
}

export interface AggregatorMeta {
	selectedAdapter: string;
	fallbackUsed: boolean;
	fetchedAt: string;
	requestId: string;
	cacheHit?: boolean;
	storage?: "d1" | "live";
	sources?: SourceProvenance[];
}

export interface ApiSuccessEnvelope<T> {
	code: 0;
	msg: "success";
	data: T;
	meta: AggregatorMeta;
}

export interface ApiErrorEnvelope {
	code: number;
	errorCode: string;
	msg: string;
	requestId: string;
	timestamp?: string;
	cfRay?: string;
}

export interface AdapterResult<T> {
	adapter: string;
	fallbackUsed: boolean;
	data: T;
	storage?: "d1" | "live";
	sources?: SourceProvenance[];
}
