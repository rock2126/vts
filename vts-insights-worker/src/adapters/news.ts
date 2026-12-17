import {
	fetchBoundedJson,
	fetchBoundedText,
	fromBase64Url,
	logError,
	stripHtml,
	toBase64Url,
} from "../lib/http.ts";
import { analyzeFinancialText } from "../lib/nlp.ts";
import type { AdapterResult, NewsArticleItem, SourceProvenance, SourceTier } from "../types.ts";

interface WscnListResponse {
	code?: number;
	data?: {
		items?: WscnArticleRaw[];
	};
}

interface WscnDetailResponse {
	code?: number;
	data?: WscnArticleRaw;
}

interface WscnArticleRaw {
	id?: number | string;
	title?: string;
	content_short?: string;
	content?: string;
	display_time?: number;
	uri?: string;
	image?: { uri?: string };
	author?: { display_name?: string };
	source_name?: string;
	tags?: Array<{ name?: string } | string>;
	symbols?: Array<{ key?: string; name?: string }>;
	is_paid?: boolean;
	is_priced?: boolean;
}

interface WscnLivesResponse {
	code?: number;
	data?: {
		items?: Array<{
			id?: number | string;
			title?: string;
			content_text?: string;
			content?: string;
			display_time?: number;
			score?: number;
			uri?: string;
			symbols?: Array<{ key?: string; name?: string }>;
		}>;
	};
}

interface TvNewsMediatorResponse {
	items?: TvNewsItemRaw[];
}

interface TvNewsItemRaw {
	id?: string;
	title?: string;
	published?: number;
	urgency?: number;
	relatedSymbols?: Array<{ symbol?: string; logoid?: string }>;
	storyPath?: string;
	provider?: { id?: string; name?: string };
}

interface TvStoryAstNode {
	type?: string;
	children?: Array<string | TvStoryAstNode>;
}

interface TvStoryResponse {
	id?: string;
	title?: string;
	shortDescription?: string;
	astDescription?: TvStoryAstNode;
	published?: number;
	source?: string;
	provider?: string | { name?: string };
	storyPath?: string;
	urgency?: number;
	tags?: string[];
	relatedSymbols?: Array<{ symbol?: string }>;
}

interface RankedArticle {
	item: NewsArticleItem;
	trustRank: number;
}

interface RssFeedSpec {
	adapter: string;
	tier: SourceTier;
	trustRank: number;
	authorLabel: string;
	url: string;
	userAgent?: string;
	breakingByDefault?: boolean;
	limit: number;
}

const OFFICIAL_USER_AGENT =
	"VTSInsightsAggregator/1.0 (https://insights.vtstrade.com; ops@vtstrade.com)";

export const OFFICIAL_FEEDS: RssFeedSpec[] = [
	{
		adapter: "federal-reserve",
		tier: "official",
		trustRank: 100,
		authorLabel: "Federal Reserve",
		url: "https://www.federalreserve.gov/feeds/press_all.xml",
		userAgent: OFFICIAL_USER_AGENT,
		breakingByDefault: true,
		limit: 8,
	},
	{
		adapter: "ecb",
		tier: "official",
		trustRank: 100,
		authorLabel: "European Central Bank",
		url: "https://www.ecb.europa.eu/rss/press.html",
		userAgent: OFFICIAL_USER_AGENT,
		limit: 8,
	},
	{
		adapter: "boe",
		tier: "official",
		trustRank: 100,
		authorLabel: "Bank of England",
		url: "https://www.bankofengland.co.uk/rss/news",
		userAgent: OFFICIAL_USER_AGENT,
		limit: 8,
	},
	{
		adapter: "boj",
		tier: "official",
		trustRank: 100,
		authorLabel: "Bank of Japan",
		url: "https://www.boj.or.jp/en/rss/whatsnew.xml",
		userAgent: OFFICIAL_USER_AGENT,
		limit: 8,
	},
	{
		adapter: "sec",
		tier: "official",
		trustRank: 98,
		authorLabel: "U.S. SEC",
		url: "https://www.sec.gov/news/pressreleases.rss",
		userAgent: OFFICIAL_USER_AGENT,
		limit: 8,
	},
	{
		adapter: "bea",
		tier: "official",
		trustRank: 98,
		authorLabel: "U.S. BEA",
		url: "https://apps.bea.gov/rss/rss.xml",
		userAgent: OFFICIAL_USER_AGENT,
		limit: 8,
	},
	{
		adapter: "bis",
		tier: "official",
		trustRank: 96,
		authorLabel: "BIS",
		url: "https://www.bis.org/doclist/all_pressrels.rss",
		userAgent: OFFICIAL_USER_AGENT,
		limit: 6,
	},
];

const ENGLISH_WIRE_FEEDS: RssFeedSpec[] = [
	{
		adapter: "cnbc",
		tier: "wire",
		trustRank: 85,
		authorLabel: "CNBC",
		url: "https://search.cnbc.com/rs/search/combinedcms/view.xml?partnerId=wrss01&id=10000664",
		limit: 18,
	},
	{
		adapter: "marketwatch",
		tier: "wire",
		trustRank: 85,
		authorLabel: "MarketWatch",
		url: "https://feeds.content.dowjones.io/public/rss/mw_topstories",
		limit: 15,
	},
	{
		adapter: "fxstreet-rss",
		tier: "market",
		trustRank: 75,
		authorLabel: "FXStreet",
		url: "https://www.fxstreet.com/rss/news",
		limit: 20,
	},
];

const ALL_RSS_SPECS = [...OFFICIAL_FEEDS, ...ENGLISH_WIRE_FEEDS];

function isChineseLang(lang: string): boolean {
	return lang.trim().toLowerCase().startsWith("zh");
}

export function mapTvLang(lang: string): string {
	const lower = lang.trim().toLowerCase();
	if (lower.startsWith("zh-tw") || lower.startsWith("zh-hk") || lower.startsWith("zh-hant")) {
		return "zh-Hant";
	}
	if (lower.startsWith("zh")) return "zh-Hans";
	if (lower.startsWith("ja")) return "ja";
	if (lower.startsWith("ko")) return "ko";
	if (lower.startsWith("es")) return "es";
	if (lower.startsWith("de")) return "de";
	if (lower.startsWith("fr")) return "fr";
	if (lower.startsWith("vi")) return "vi";
	if (lower.startsWith("id")) return "id";
	if (lower.startsWith("ms")) return "ms";
	if (lower.startsWith("th")) return "th";
	return "en";
}

function detectCoverVariant(title: string, tagCodes: string[]): string {
	const hay = `${title} ${tagCodes.join(" ")}`.toLowerCase();
	if (/gold|xau|silver|xag|黄金|白银|贵金属/.test(hay)) return "gold";
	if (/btc|eth|crypto|bitcoin|比特币|以太|加密/.test(hay)) return "crypto";
	if (
		/fed|federal reserve|ecb|boj|boe|bis|bea|sec|cpi|gdp|rate|inflation|央行|美联储|通胀|利率/.test(
			hay,
		)
	) {
		return "rates";
	}
	if (/oil|wti|brent|opec|原油|石油/.test(hay)) return "macro";
	if (/eur|gbp|jpy|aud|cad|usd|dxy|forex|汇率|美元|欧元|英镑|日元/.test(hay)) return "forex";
	return "equities";
}

export function canonicalizeUrl(raw: string | null): string {
	if (!raw) return "";
	try {
		const u = new URL(raw);
		return `${u.hostname.replace(/^www\./, "").toLowerCase()}${u.pathname.replace(/\/+$/, "")}`;
	} catch {
		return raw.trim().toLowerCase();
	}
}

function tokenizeTitle(title: string): Set<string> {
	const clean = title
		.toLowerCase()
		.replace(/[^\p{L}\p{N}\s]/gu, " ")
		.replace(/\s+/g, " ")
		.trim();
	const tokens = new Set<string>();
	for (const word of clean.split(" ")) {
		if (word.length >= 3) tokens.add(word);
	}
	const cjk = clean.replace(/[^\p{Script=Han}]/gu, "");
	for (let i = 0; i < cjk.length - 1; i += 1) {
		tokens.add(cjk.slice(i, i + 2));
	}
	return tokens;
}

function jaccardSimilarity(a: Set<string>, b: Set<string>): number {
	if (a.size === 0 || b.size === 0) return 0;
	let intersection = 0;
	for (const token of a) {
		if (b.has(token)) intersection += 1;
	}
	const union = a.size + b.size - intersection;
	return union === 0 ? 0 : intersection / union;
}

export function deduplicateRankedArticles(entries: RankedArticle[]): NewsArticleItem[] {
	const ordered = [...entries].sort((a, b) => {
		if (b.trustRank !== a.trustRank) return b.trustRank - a.trustRank;
		return b.item.publishedTimestamp - a.item.publishedTimestamp;
	});

	const seenUrls = new Set<string>();
	const accepted: Array<{ item: NewsArticleItem; tokens: Set<string> }> = [];
	const sixHoursMs = 6 * 60 * 60 * 1000;

	for (const entry of ordered) {
		if (!entry.item.title) continue;
		const urlKey = canonicalizeUrl(entry.item.sourceUrl);
		if (urlKey && seenUrls.has(urlKey)) continue;

		const tokens = tokenizeTitle(entry.item.title);
		const isDup = accepted.some(
			(existing) =>
				Math.abs(existing.item.publishedTimestamp - entry.item.publishedTimestamp) <=
					sixHoursMs && jaccardSimilarity(existing.tokens, tokens) >= 0.65,
		);
		if (isDup) continue;

		if (urlKey) seenUrls.add(urlKey);
		accepted.push({ item: entry.item, tokens });
	}

	return accepted
		.map((entry) => entry.item)
		.sort((a, b) => b.publishedTimestamp - a.publishedTimestamp)
		.slice(0, 80);
}

function extractAstParagraphs(node: TvStoryAstNode | string | undefined): string[] {
	if (!node) return [];
	if (typeof node === "string") {
		const clean = node.trim();
		return clean ? [clean] : [];
	}
	if (!Array.isArray(node.children)) return [];

	const collectInline = (children: Array<string | TvStoryAstNode>): string =>
		children
			.map((child) => {
				if (typeof child === "string") return child;
				if (child.type === "symbol" && Array.isArray(child.children)) {
					return collectInline(child.children);
				}
				return Array.isArray(child.children) ? collectInline(child.children) : "";
			})
			.join("")
			.replace(/\s+/g, " ")
			.trim();

	if (node.type === "p" || node.type === "h1" || node.type === "h2" || node.type === "h3") {
		const text = collectInline(node.children);
		return text ? [text] : [];
	}

	const paragraphs: string[] = [];
	for (const child of node.children) {
		if (typeof child === "string") {
			const clean = child.trim();
			if (clean) paragraphs.push(clean);
		} else {
			paragraphs.push(...extractAstParagraphs(child));
		}
	}
	return paragraphs;
}

async function fetchFromWallstreetCn(lang: string, timeoutMs: number): Promise<NewsArticleItem[]> {
	const payload = await fetchBoundedJson<WscnListResponse>(
		"https://api-one-wscn.awtmt.com/apiv1/content/articles?limit=20",
		{
			headers: { Origin: "https://wallstreetcn.com", Referer: "https://wallstreetcn.com/" },
			timeoutMs,
		},
	);
	const items = payload.data?.items ?? [];
	const freeItems = items.filter((item) => !item.is_paid && !item.is_priced && item.title);
	const selected = freeItems.length > 0 ? freeItems : items;
	if (selected.length === 0) throw new Error("WallstreetCN returned empty articles");

	return selected.slice(0, 20).map((raw, idx): NewsArticleItem => {
		const rawId = String(raw.id ?? crypto.randomUUID());
		const title = (raw.title ?? "").trim();
		const summary = stripHtml(raw.content_short) || title;
		const tsMs = typeof raw.display_time === "number" ? raw.display_time * 1000 : Date.now();
		const extraTags = (raw.tags ?? [])
			.map((t) => (typeof t === "string" ? t : (t.name ?? "")))
			.filter(Boolean);
		const rawSymbols = (raw.symbols ?? []).map((s) => ({ symbol: s.key ?? s.name }));
		const nlp = analyzeFinancialText(title, summary, rawSymbols, lang, extraTags);

		return {
			id: toBase64Url(`wscn:${rawId}`),
			title,
			summary,
			content: summary,
			author: raw.author?.display_name?.trim() || raw.source_name?.trim() || "华尔街见闻",
			sourceAdapter: "wallstreetcn",
			sourceTier: "wire",
			sentiment: nlp.sentiment,
			sentimentScore: nlp.sentimentScore,
			publishedAtUtc: new Date(tsMs).toISOString(),
			publishedTimestamp: tsMs,
			imageUrl: raw.image?.uri?.trim() || null,
			coverVariant: detectCoverVariant(title, nlp.tagCodes),
			tags: nlp.tags,
			tagCodes: nlp.tagCodes,
			breaking: idx < 2,
			sourceUrl: raw.uri?.trim() || `https://wallstreetcn.com/articles/${rawId}`,
		};
	});
}

async function fetchFromWallstreetCnLives(
	lang: string,
	timeoutMs: number,
): Promise<NewsArticleItem[]> {
	const payload = await fetchBoundedJson<WscnLivesResponse>(
		"https://api-one-wscn.awtmt.com/apiv1/content/lives?channel=global-channel&limit=20",
		{
			headers: { Origin: "https://wallstreetcn.com", Referer: "https://wallstreetcn.com/" },
			timeoutMs,
		},
	);
	const items = payload.data?.items ?? [];
	const filtered = items.filter(
		(item) => (item.content_text || item.title) && (item.score ?? 1) >= 1,
	);
	if (filtered.length === 0) throw new Error("WallstreetCN lives returned empty items");

	return filtered.slice(0, 15).map((raw): NewsArticleItem => {
		const rawId = String(raw.id ?? crypto.randomUUID());
		const bodyText = stripHtml(raw.content_text || raw.content);
		const title = (raw.title ?? "").trim() || bodyText.slice(0, 72);
		const tsMs = typeof raw.display_time === "number" ? raw.display_time * 1000 : Date.now();
		const rawSymbols = (raw.symbols ?? []).map((s) => ({ symbol: s.key ?? s.name }));
		const nlp = analyzeFinancialText(title, bodyText, rawSymbols, lang, ["7×24快讯"]);

		return {
			id: toBase64Url(`wscnlive:${rawId}`),
			title,
			summary: bodyText.slice(0, 220) || title,
			content: bodyText || title,
			author: "华尔街见闻 · 快讯",
			sourceAdapter: "wallstreetcn-lives",
			sourceTier: "wire",
			sentiment: nlp.sentiment,
			sentimentScore: nlp.sentimentScore,
			publishedAtUtc: new Date(tsMs).toISOString(),
			publishedTimestamp: tsMs,
			imageUrl: null,
			coverVariant: detectCoverVariant(title, nlp.tagCodes),
			tags: nlp.tags,
			tagCodes: nlp.tagCodes,
			breaking: (raw.score ?? 1) >= 2,
			sourceUrl: raw.uri?.trim() || "https://wallstreetcn.com/live/global",
		};
	});
}

async function fetchFromTradingViewNews(
	lang: string,
	timeoutMs: number,
): Promise<NewsArticleItem[]> {
	const tvLang = mapTvLang(lang);
	const url = `https://news-mediator.tradingview.com/news-flow/v2/news?filter=lang%3A${encodeURIComponent(tvLang)}&client=screener&streaming=false`;
	const payload = await fetchBoundedJson<TvNewsMediatorResponse>(url, {
		headers: { Origin: "https://www.tradingview.com", Referer: "https://www.tradingview.com/" },
		timeoutMs: Math.min(timeoutMs, 6000),
	});
	const items = Array.isArray(payload.items) ? payload.items : [];
	if (items.length === 0) throw new Error("TradingView news mediator returned empty items");

	return items.slice(0, 30).map((raw): NewsArticleItem => {
		const rawId = raw.id ?? crypto.randomUUID();
		const title = (raw.title ?? "").trim();
		const tsMs = typeof raw.published === "number" ? raw.published * 1000 : Date.now();
		const nlp = analyzeFinancialText(title, "", raw.relatedSymbols, lang);
		const author = raw.provider?.name?.trim() || "Reuters";
		const sourceUrl = raw.storyPath ? `https://www.tradingview.com${raw.storyPath}` : null;

		return {
			id: toBase64Url(`tv:${rawId}`),
			title,
			summary: title,
			content: title,
			author,
			sourceAdapter: "tradingview-news",
			sourceTier: "wire",
			sentiment: nlp.sentiment,
			sentimentScore: nlp.sentimentScore,
			publishedAtUtc: new Date(tsMs).toISOString(),
			publishedTimestamp: tsMs,
			imageUrl: null,
			coverVariant: detectCoverVariant(title, nlp.tagCodes),
			tags: nlp.tags,
			tagCodes: nlp.tagCodes,
			breaking: (raw.urgency ?? 1) >= 2,
			sourceUrl,
		};
	});
}

function extractXmlTag(block: string, tagName: string): string {
	const regex = new RegExp(`<${tagName}[^>]*>([\\s\\S]*?)</${tagName}>`, "i");
	const match = block.match(regex);
	if (!match) return "";
	return match[1]
		.replace(/^<!\[CDATA\[/, "")
		.replace(/\]\]>$/, "")
		.trim();
}

function extractXmlAttr(block: string, tagName: string, attrName: string): string | null {
	const regex = new RegExp(`<${tagName}[^>]*\\s${attrName}=["']([^"']+)["'][^>]*>`, "i");
	const match = block.match(regex);
	return match ? match[1].trim() : null;
}

export interface PrefetchedRssFeed {
	spec: RssFeedSpec;
	ok: boolean;
	xml?: string;
	error?: string;
}

export interface AggregateNewsOptions {
	excludeAdapters?: ReadonlySet<string>;
	prefetchedOfficialFeeds?: Promise<PrefetchedRssFeed[]> | readonly PrefetchedRssFeed[];
}

function parseRssSpecItems(spec: RssFeedSpec, xml: string, lang: string): NewsArticleItem[] {
	// Supports both RSS 2.0 <item> and RDF/RSS 1.0 <item rdf:about="...">
	const itemMatches = xml.match(/<item[\s>][\s\S]*?<\/item>/gi) ?? [];
	if (itemMatches.length === 0) throw new Error(`${spec.adapter} RSS returned no items`);

	return itemMatches.slice(0, spec.limit).map((block): NewsArticleItem => {
		const title = stripHtml(extractXmlTag(block, "title"));
		const link = extractXmlTag(block, "link");
		const guid = extractXmlTag(block, "guid") || link || title;
		const pubDateRaw =
			extractXmlTag(block, "pubDate") ||
			extractXmlTag(block, "dc:date") ||
			extractXmlTag(block, "a10:updated") ||
			extractXmlTag(block, "updated");
		const tsMs = Date.parse(pubDateRaw);
		const safeTs = Number.isFinite(tsMs) ? tsMs : Date.now();
		const desc = stripHtml(
			extractXmlTag(block, "description") || extractXmlTag(block, "content:encoded"),
		);
		const author =
			stripHtml(extractXmlTag(block, "author") || extractXmlTag(block, "dc:creator")) ||
			spec.authorLabel;
		const imageUrl =
			extractXmlAttr(block, "media:content", "url") ??
			extractXmlAttr(block, "media:thumbnail", "url") ??
			extractXmlAttr(block, "enclosure", "url");
		const extraTags = spec.tier === "official" ? [spec.authorLabel] : [];
		const nlp = analyzeFinancialText(title, desc, undefined, lang, extraTags);

		return {
			id: toBase64Url(`rss:${spec.adapter}:${guid}`),
			title,
			summary: desc.slice(0, 240) || title,
			content: desc || title,
			author: spec.tier === "official" ? spec.authorLabel : author,
			sourceAdapter: spec.adapter,
			sourceTier: spec.tier,
			sentiment: nlp.sentiment,
			sentimentScore: nlp.sentimentScore,
			publishedAtUtc: new Date(safeTs).toISOString(),
			publishedTimestamp: safeTs,
			imageUrl,
			coverVariant: detectCoverVariant(title, nlp.tagCodes),
			tags: nlp.tags,
			tagCodes: nlp.tagCodes,
			breaking: Boolean(spec.breakingByDefault),
			sourceUrl: link || null,
		};
	});
}

async function fetchRssXml(spec: RssFeedSpec, timeoutMs: number): Promise<string> {
	const headers: Record<string, string> = {
		Accept: "application/rss+xml, application/rdf+xml, application/xml, text/xml",
	};
	if (spec.userAgent) {
		headers["User-Agent"] = spec.userAgent;
	}
	return await fetchBoundedText(spec.url, {
		headers,
		timeoutMs: Math.min(timeoutMs, 10000),
	});
}

async function fetchFromRssSpec(
	spec: RssFeedSpec,
	lang: string,
	timeoutMs: number,
): Promise<NewsArticleItem[]> {
	const xml = await fetchRssXml(spec, timeoutMs);
	return parseRssSpecItems(spec, xml, lang);
}

export async function prefetchOfficialFeeds(timeoutMs: number): Promise<PrefetchedRssFeed[]> {
	const settled = await Promise.allSettled(
		OFFICIAL_FEEDS.map((spec) => fetchRssXml(spec, timeoutMs)),
	);
	return OFFICIAL_FEEDS.map((spec, idx) => {
		const outcome = settled[idx];
		if (outcome.status === "fulfilled") {
			return { spec, ok: true, xml: outcome.value };
		}
		const error =
			outcome.reason instanceof Error ? outcome.reason.message : String(outcome.reason);
		logError("news_source_failed", { adapter: spec.adapter, error });
		return { spec, ok: false, error };
	});
}

export async function aggregateNewsList(
	lang: string,
	timeoutMs: number,
	tier?: SourceTier,
	options?: AggregateNewsOptions,
): Promise<AdapterResult<NewsArticleItem[]>> {
	const zh = isChineseLang(lang);
	const excluded = options?.excludeAdapters;
	const hasPrefetchedOfficial = Boolean(options?.prefetchedOfficialFeeds);
	const tasks: Array<{
		adapter: string;
		tier: SourceTier;
		trustRank: number;
		promise: Promise<NewsArticleItem[]>;
	}> = [];

	const addTask = (
		adapter: string,
		taskTier: SourceTier,
		trustRank: number,
		run: () => Promise<NewsArticleItem[]>,
	): void => {
		if (excluded?.has(adapter)) return;
		tasks.push({ adapter, tier: taskTier, trustRank, promise: run() });
	};

	if (zh) {
		if (!tier || tier === "wire") {
			addTask("wallstreetcn", "wire", 92, () => fetchFromWallstreetCn(lang, timeoutMs));
			addTask("wallstreetcn-lives", "wire", 88, () =>
				fetchFromWallstreetCnLives(lang, timeoutMs),
			);
			addTask("tradingview-news", "wire", 90, () =>
				fetchFromTradingViewNews(lang, timeoutMs),
			);
		}
		if ((!tier || tier === "official") && !hasPrefetchedOfficial) {
			for (const spec of OFFICIAL_FEEDS) {
				addTask(spec.adapter, spec.tier, spec.trustRank, () =>
					fetchFromRssSpec(spec, lang, timeoutMs),
				);
			}
		}
	} else {
		if (!tier || tier === "wire") {
			addTask("tradingview-news", "wire", 90, () =>
				fetchFromTradingViewNews(lang, timeoutMs),
			);
		}
		const feeds = tier ? ALL_RSS_SPECS.filter((spec) => spec.tier === tier) : ALL_RSS_SPECS;
		for (const spec of feeds) {
			if (spec.tier === "official" && hasPrefetchedOfficial) continue;
			addTask(spec.adapter, spec.tier, spec.trustRank, () =>
				fetchFromRssSpec(spec, lang, timeoutMs),
			);
		}
	}

	const [settled, prefetchedOfficial] = await Promise.all([
		Promise.allSettled(tasks.map((t) => t.promise)),
		options?.prefetchedOfficialFeeds && (!tier || tier === "official")
			? Promise.resolve(options.prefetchedOfficialFeeds)
			: Promise.resolve(null),
	]);
	const ranked: RankedArticle[] = [];
	const sources: SourceProvenance[] = [];

	for (let i = 0; i < tasks.length; i += 1) {
		const task = tasks[i];
		const outcome = settled[i];
		if (outcome.status === "fulfilled") {
			sources.push({
				adapter: task.adapter,
				tier: task.tier,
				count: outcome.value.length,
				ok: true,
			});
			for (const item of outcome.value) {
				ranked.push({ item, trustRank: task.trustRank });
			}
		} else {
			sources.push({ adapter: task.adapter, tier: task.tier, count: 0, ok: false });
			logError("news_source_failed", {
				adapter: task.adapter,
				error:
					outcome.reason instanceof Error
						? outcome.reason.message
						: String(outcome.reason),
			});
		}
	}

	if (prefetchedOfficial) {
		for (const feed of prefetchedOfficial) {
			if (excluded?.has(feed.spec.adapter)) continue;
			if (!feed.ok || !feed.xml) {
				sources.push({
					adapter: feed.spec.adapter,
					tier: feed.spec.tier,
					count: 0,
					ok: false,
				});
				continue;
			}
			try {
				const items = parseRssSpecItems(feed.spec, feed.xml, lang);
				sources.push({
					adapter: feed.spec.adapter,
					tier: feed.spec.tier,
					count: items.length,
					ok: true,
				});
				for (const item of items) {
					ranked.push({ item, trustRank: feed.spec.trustRank });
				}
			} catch (err) {
				sources.push({
					adapter: feed.spec.adapter,
					tier: feed.spec.tier,
					count: 0,
					ok: false,
				});
				logError("news_source_failed", {
					adapter: feed.spec.adapter,
					error: err instanceof Error ? err.message : String(err),
				});
			}
		}
	}

	if (ranked.length === 0) {
		throw new Error("All credible news upstream sources failed");
	}

	const merged = deduplicateRankedArticles(ranked);
	const okAdapters = sources.filter((s) => s.ok && s.count > 0).map((s) => s.adapter);
	const totalExpected = sources.length;
	return {
		adapter: okAdapters.join("+"),
		fallbackUsed: okAdapters.length < totalExpected,
		data: merged,
		storage: "live",
		sources,
	};
}

export async function aggregateNewsDetail(
	encodedId: string,
	lang: string,
	timeoutMs: number,
): Promise<AdapterResult<NewsArticleItem | null>> {
	const decoded = fromBase64Url(encodedId);

	if (decoded && decoded.startsWith("wscn:")) {
		const rawId = decoded.slice(5);
		const payload = await fetchBoundedJson<WscnDetailResponse>(
			`https://api-one-wscn.awtmt.com/apiv1/content/articles/${encodeURIComponent(rawId)}?extract=0`,
			{
				headers: {
					Origin: "https://wallstreetcn.com",
					Referer: "https://wallstreetcn.com/",
				},
				timeoutMs,
			},
		);
		const raw = payload.data;
		if (!raw) return { adapter: "wallstreetcn", fallbackUsed: false, data: null };
		const title = (raw.title ?? "").trim();
		const summary = stripHtml(raw.content_short) || title;
		const content = stripHtml(raw.content) || summary;
		const tsMs = typeof raw.display_time === "number" ? raw.display_time * 1000 : Date.now();
		const extraTags = (raw.tags ?? [])
			.map((t) => (typeof t === "string" ? t : (t.name ?? "")))
			.filter(Boolean);
		const nlp = analyzeFinancialText(title, summary, undefined, lang, extraTags);

		return {
			adapter: "wallstreetcn",
			fallbackUsed: false,
			storage: "live",
			data: {
				id: encodedId,
				title,
				summary,
				content,
				author: raw.author?.display_name?.trim() || raw.source_name?.trim() || "华尔街见闻",
				sourceAdapter: "wallstreetcn",
				sourceTier: "wire",
				sentiment: nlp.sentiment,
				sentimentScore: nlp.sentimentScore,
				publishedAtUtc: new Date(tsMs).toISOString(),
				publishedTimestamp: tsMs,
				imageUrl: raw.image?.uri?.trim() || null,
				coverVariant: detectCoverVariant(title, nlp.tagCodes),
				tags: nlp.tags,
				tagCodes: nlp.tagCodes,
				breaking: false,
				sourceUrl: raw.uri?.trim() || `https://wallstreetcn.com/articles/${rawId}`,
			},
		};
	}

	if (decoded && decoded.startsWith("wscnlive:")) {
		const items = await fetchFromWallstreetCnLives(lang, timeoutMs);
		const match = items.find((item) => item.id === encodedId) ?? null;
		return { adapter: "wallstreetcn-lives", fallbackUsed: false, storage: "live", data: match };
	}

	if (decoded && decoded.startsWith("tv:")) {
		const rawId = decoded.slice(3);
		const tvLang = mapTvLang(lang);
		const url = `https://news-headlines.tradingview.com/v2/story?id=${encodeURIComponent(rawId)}&lang=${encodeURIComponent(tvLang)}`;
		const story = await fetchBoundedJson<TvStoryResponse>(url, {
			headers: {
				Origin: "https://www.tradingview.com",
				Referer: "https://www.tradingview.com/",
			},
			timeoutMs,
		});
		const title = (story.title ?? "").trim();
		const paragraphs = extractAstParagraphs(story.astDescription);
		const shortDesc = (story.shortDescription ?? "").trim();
		const content = paragraphs.length > 0 ? paragraphs.join("\n\n") : shortDesc || title;
		const summary = shortDesc || paragraphs[0] || title;
		const tsMs = typeof story.published === "number" ? story.published * 1000 : Date.now();
		const nlp = analyzeFinancialText(title, summary, story.relatedSymbols, lang, story.tags);
		const author =
			typeof story.provider === "string"
				? story.source || story.provider
				: story.provider?.name || story.source || "Reuters";

		return {
			adapter: "tradingview-news",
			fallbackUsed: false,
			storage: "live",
			data: {
				id: encodedId,
				title,
				summary: summary.slice(0, 260),
				content,
				author,
				sourceAdapter: "tradingview-news",
				sourceTier: "wire",
				sentiment: nlp.sentiment,
				sentimentScore: nlp.sentimentScore,
				publishedAtUtc: new Date(tsMs).toISOString(),
				publishedTimestamp: tsMs,
				imageUrl: null,
				coverVariant: detectCoverVariant(title, nlp.tagCodes),
				tags: nlp.tags,
				tagCodes: nlp.tagCodes,
				breaking: (story.urgency ?? 1) >= 2,
				sourceUrl: story.storyPath ? `https://www.tradingview.com${story.storyPath}` : null,
			},
		};
	}

	if (decoded && decoded.startsWith("rss:")) {
		const parts = decoded.split(":");
		const adapterName = parts[1];
		const spec = ALL_RSS_SPECS.find((s) => s.adapter === adapterName);
		if (spec) {
			const items = await fetchFromRssSpec(spec, lang, timeoutMs);
			const match = items.find((item) => item.id === encodedId) ?? null;
			return { adapter: spec.adapter, fallbackUsed: false, storage: "live", data: match };
		}
	}

	return { adapter: "multi-news", fallbackUsed: false, storage: "live", data: null };
}
