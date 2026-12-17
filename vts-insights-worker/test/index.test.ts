import { env, exports } from "cloudflare:workers";
import { afterEach, describe, expect, it, vi } from "vite-plus/test";
import { aggregateCalendarEvents, mapFxsCulture } from "../src/adapters/calendar.ts";
import { normalizeLangKey, signalCopy } from "../src/lib/locale.ts";
import {
	aggregateNewsList,
	deduplicateRankedArticles,
	detectCoverVariant,
	mapTvLang,
	OFFICIAL_FEEDS,
	prefetchOfficialFeeds,
} from "../src/adapters/news.ts";
import { shouldFetchFxstreetRss } from "../src/index.ts";
import {
	buildAiEnrichmentRequest,
	extractTextFromAiOutput,
	parseAiEnrichmentJson,
} from "../src/lib/aiEnricher.ts";
import {
	queryCalendarFromD1,
	selectPrimaryCalendarAdapter,
	upsertCalendarEventsWithRevisions,
} from "../src/lib/d1Store.ts";
import {
	buildRequestFlagContext,
	evaluateFlagsSnapshot,
	FLAG_KEYS,
	type FlagshipLike,
	resolveIngestFlags,
} from "../src/lib/flags.ts";
import { fromBase64Url, stripHtml, toBase64Url, verifyAdminToken } from "../src/lib/http.ts";
import { analyzeFinancialText } from "../src/lib/nlp.ts";

describe("vts-insights-worker", () => {
	it("keeps all client languages distinct and preserves price placeholders", () => {
		const locales = ["en-US", "zh-CN", "zh-TW", "vi-VN", "ja-JP", "id-ID", "th-TH", "ms-MY"];
		expect(locales.map(normalizeLangKey)).toEqual(locales);
		expect(locales.map(mapTvLang)).toEqual([
			"en",
			"zh-Hans",
			"zh-Hant",
			"vi",
			"ja",
			"id",
			"th",
			"ms",
		]);
		for (const locale of locales) {
			const copy = signalCopy[normalizeLangKey(locale)];
			for (const render of [
				copy.above,
				copy.below,
				copy.alternativeUp,
				copy.alternativeDown,
			]) {
				expect(render("1.2300", "1.2310", "1.2320")).toMatch(/1\.2300.*1\.2310.*1\.2320/);
			}
		}
		expect(normalizeLangKey("invalid_language")).toBe("en-US");
	});
	afterEach(() => {
		vi.restoreAllMocks();
	});

	it("returns health metadata on /health", async () => {
		const response = await exports.default.fetch("https://example.com/health");
		expect(response.status).toBe(200);
		const body = (await response.json()) as {
			code: number;
			data: { service: string; status: string; adapters: Record<string, string[]> };
		};
		expect(body.code).toBe(0);
		expect(body.data.service).toBe("vts-insights-worker");
		expect(body.data.status).toBe("ok");
		expect(body.data.adapters.calendar).toContain("fxsstatic");
		expect(body.data.adapters.news).toContain("tradingview-news");
		expect(body.data.adapters.signals).toContain("tradingview-scanner");
	});

	it("rejects non-GET methods with 405", async () => {
		const response = await exports.default.fetch("https://example.com/api/v1/signals", {
			method: "POST",
		});
		expect(response.status).toBe(405);
	});

	it("returns 404 for unknown routes", async () => {
		const response = await exports.default.fetch("https://example.com/api/v1/unknown");
		expect(response.status).toBe(404);
	});

	it("normalizes calendar events from fxsstatic upstream", async () => {
		const fetchSpy = vi.spyOn(globalThis, "fetch").mockImplementationOnce(
			async () =>
				new Response(
					JSON.stringify([
						{
							id: "ed-1",
							eventId: "ev-1",
							dateUtc: "2026-12-11T13:30:00Z",
							periodDateUtc: "2026-11-01T00:00:00Z",
							periodType: "MONTH",
							actual: 2.7,
							consensus: 2.6,
							previous: 2.5,
							name: "美国CPI年率",
							countryCode: "US",
							currencyCode: "USD",
							unit: "%",
							potency: "ZERO",
							volatility: "HIGH",
							isAllDay: false,
							hasHistorical: true,
						},
					]),
					{ status: 200, headers: { "Content-Type": "application/json" } },
				),
		);

		const response = await exports.default.fetch(
			"https://example.com/api/v1/calendar/events?from=2026-12-11T00:00:00Z&to=2026-12-11T23:59:59Z&lang=zh-CN",
		);
		expect(response.status).toBe(200);
		expect(fetchSpy).toHaveBeenCalledTimes(1);
		const body = (await response.json()) as {
			code: number;
			data: Array<{
				id: string;
				eventId: string;
				countryCode: string;
				impact: number;
				actual: string;
				forecast: string;
				previous: string;
				actualNum: number;
			}>;
			meta: { selectedAdapter: string; fallbackUsed: boolean };
		};
		expect(body.code).toBe(0);
		expect(body.meta.selectedAdapter).toBe("fxsstatic");
		expect(body.meta.fallbackUsed).toBe(false);
		expect(body.data).toHaveLength(1);
		expect(body.data[0].countryCode).toBe("US");
		expect(body.data[0].impact).toBe(3);
		expect(body.data[0].actual).toBe("2.7%");
		expect(body.data[0].actualNum).toBe(2.7);
	});

	it("normalizes trading signals from TradingView scanner", async () => {
		vi.spyOn(globalThis, "fetch").mockImplementationOnce(
			async () =>
				new Response(
					JSON.stringify({
						totalCount: 1,
						data: [
							{
								s: "FX:EURUSD",
								d: [
									"EURUSD",
									1.0825,
									0.45,
									0.3,
									1.08,
									1.076,
									1.072,
									1.086,
									1.091,
									1.079,
									1.074,
									1.069,
									1.088,
									1.094,
									0.0022,
									0.006,
									58,
								],
							},
						],
					}),
					{ status: 200, headers: { "Content-Type": "application/json" } },
				),
		);

		const response = await exports.default.fetch(
			"https://example.com/api/v1/signals?category=forex&lang=zh-CN",
		);
		expect(response.status).toBe(200);
		const body = (await response.json()) as {
			code: number;
			data: Array<{
				symbol: string;
				tradeSymbol: string;
				direction: string;
				pivotPrice: string;
				targetPrice: string;
				resistances: string[];
				supports: string[];
			}>;
			meta: { selectedAdapter: string };
		};
		expect(body.code).toBe(0);
		expect(body.meta.selectedAdapter).toBe("tradingview-scanner");
		expect(body.data).toHaveLength(1);
		expect(body.data[0].symbol).toBe("EUR/USD");
		expect(body.data[0].direction).toBe("bullish");
		expect(body.data[0].pivotPrice).toBe("1.0800");
		expect(body.data[0].targetPrice).toBe("1.0860");
		expect(body.data[0].resistances).toEqual(["1.0860", "1.0910"]);
		expect(body.data[0].supports).toEqual(["1.0760", "1.0720"]);
	});

	it("encodes and decodes base64url IDs and strips HTML cleanly", () => {
		const raw = "tv:tag:reuters.com,2026:newsml_L4S47M08F:0";
		const encoded = toBase64Url(raw);
		expect(encoded).not.toMatch(/[+/=:]/);
		expect(fromBase64Url(encoded)).toBe(raw);
		expect(stripHtml("<p>Hello &amp; <b>world</b></p>")).toBe("Hello & world");
	});

	it("deduplicates overlapping news stories and preserves higher-trust source", () => {
		const now = Date.now();
		const deduped = deduplicateRankedArticles([
			{
				trustRank: 75,
				item: {
					id: "low",
					title: "Federal Reserve holds interest rates steady amid inflation uncertainty",
					summary: "low summary",
					content: "low content",
					author: "FXStreet",
					publishedAtUtc: new Date(now).toISOString(),
					publishedTimestamp: now,
					imageUrl: null,
					coverVariant: "rates",
					tags: [],
					tagCodes: [],
					breaking: false,
					sourceUrl: "https://fxstreet.com/news/fed-holds-rates",
				},
			},
			{
				trustRank: 100,
				item: {
					id: "official",
					title: "Federal Reserve holds interest rates steady amid inflation uncertainty",
					summary: "official summary",
					content: "official content",
					author: "Federal Reserve",
					publishedAtUtc: new Date(now - 60_000).toISOString(),
					publishedTimestamp: now - 60_000,
					imageUrl: null,
					coverVariant: "rates",
					tags: ["Federal Reserve"],
					tagCodes: [],
					breaking: true,
					sourceUrl:
						"https://www.federalreserve.gov/newsevents/pressreleases/monetary.htm",
				},
			},
		]);
		expect(deduped).toHaveLength(1);
		expect(deduped[0].id).toBe("official");
		expect(deduped[0].author).toBe("Federal Reserve");
	});

	it("classifies financial sentiment and extracts central bank & asset entities", () => {
		const bullish = analyzeFinancialText(
			"Gold surges to record high as Federal Reserve signals rate cut boost",
			"XAU/USD rallied strongly while DXY weakened.",
			undefined,
			"en-US",
		);
		expect(bullish.sentiment).toBe("bullish");
		expect(bullish.sentimentScore).toBeGreaterThan(0);
		expect(bullish.tagCodes).toContain("XAUUSD");
		expect(bullish.tagCodes).toContain("FED");
		expect(bullish.tagCodes).toContain("DXY");

		const bearish = analyzeFinancialText(
			"日本央行鹰派警告引发科技股暴跌，英伟达与比特币重挫",
			"市场担忧经济衰退风险升温",
			undefined,
			"zh-CN",
		);
		expect(bearish.sentiment).toBe("bearish");
		expect(bearish.sentimentScore).toBeLessThan(0);
		expect(bearish.tagCodes).toContain("BOJ");
		expect(bearish.tagCodes).toContain("NVDA");
		expect(bearish.tagCodes).toContain("BTCUSD");
	});

	it("parses structured Workers AI sentiment and entity JSON output safely", () => {
		const raw =
			'```json\n[{"id":"n-1","sentiment":"bullish","score":0.85,"tagCodes":["xauusd","fed","invalid code!"],"impactNote":"美联储偏鸽提振黄金走强"}]\n```';
		const parsed = parseAiEnrichmentJson(raw);
		expect(parsed).toHaveLength(1);
		expect(parsed[0].id).toBe("n-1");
		expect(parsed[0].sentiment).toBe("bullish");
		expect(parsed[0].sentimentScore).toBe(0.85);
		expect(parsed[0].tagCodes).toEqual(["XAUUSD", "FED"]);
		expect(parsed[0].aiImpact).toBe("美联储偏鸽提振黄金走强");
	});

	it("maps fxsstatic cultures to fxstreet.com origin and avoids 403 zh-tw/fxstreet.cn", () => {
		expect(mapFxsCulture("zh-CN")).toEqual({
			culture: "zh-cn",
			origin: "https://www.fxstreet.com",
		});
		expect(mapFxsCulture("zh-TW")).toEqual({
			culture: "zh-cn",
			origin: "https://www.fxstreet.com",
		});
		expect(mapFxsCulture("ja-JP")).toEqual({
			culture: "ja",
			origin: "https://www.fxstreet.com",
		});
		expect(mapFxsCulture("en-US")).toEqual({
			culture: "en",
			origin: "https://www.fxstreet.com",
		});
	});

	it("throttles fxstreet-rss during cron to 15-minute intervals while keeping on_demand enabled", () => {
		expect(shouldFetchFxstreetRss("on_demand", Date.parse("2026-12-17T02:05:00Z"))).toBe(true);
		expect(shouldFetchFxstreetRss("cron", Date.parse("2026-12-17T02:00:00Z"))).toBe(true);
		expect(shouldFetchFxstreetRss("cron", Date.parse("2026-12-17T02:05:00Z"))).toBe(false);
		expect(shouldFetchFxstreetRss("cron", Date.parse("2026-12-17T02:10:00Z"))).toBe(false);
		expect(shouldFetchFxstreetRss("cron", Date.parse("2026-12-17T02:15:00Z"))).toBe(true);
	});

	it("reuses prefetched official RSS feeds once across locales and honors excludeAdapters", async () => {
		const sampleRss = `<?xml version="1.0"?><rss><channel><item><title>Fed holds rates steady</title><link>https://www.federalreserve.gov/newsevents/pressreleases/1.htm</link><pubDate>Thu, 17 Dec 2026 02:00:00 GMT</pubDate><description>Policy statement</description></item></channel></rss>`;
		const requestedUrls: string[] = [];
		vi.spyOn(globalThis, "fetch").mockImplementation(async (input) => {
			const url =
				typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
			requestedUrls.push(url);
			if (url.includes("news-mediator.tradingview.com")) {
				return new Response(
					JSON.stringify({
						items: [
							{
								id: "tv-1",
								title: "Gold rises on rate outlook",
								published: 1797472800,
								provider: { name: "Reuters" },
							},
						],
					}),
					{ status: 200, headers: { "Content-Type": "application/json" } },
				);
			}
			if (url.includes("api-one-wscn.awtmt.com")) {
				return new Response(
					JSON.stringify({
						data: {
							items: [
								{
									id: "1",
									title: "美联储按兵不动",
									content_short: "市场预期维持利率不变",
									content_text: "市场预期维持利率不变",
									display_time: 1797472800,
								},
							],
						},
					}),
					{ status: 200, headers: { "Content-Type": "application/json" } },
				);
			}
			return new Response(sampleRss, {
				status: 200,
				headers: { "Content-Type": "application/xml" },
			});
		});

		const prefetched = prefetchOfficialFeeds(5000);
		const [zhRes, enRes] = await Promise.all([
			aggregateNewsList("zh-CN", 5000, undefined, { prefetchedOfficialFeeds: prefetched }),
			aggregateNewsList("en-US", 5000, undefined, {
				prefetchedOfficialFeeds: prefetched,
				excludeAdapters: new Set(["fxstreet-rss"]),
			}),
		]);

		expect(zhRes.data.length).toBeGreaterThan(0);
		expect(enRes.data.length).toBeGreaterThan(0);
		for (const feed of OFFICIAL_FEEDS) {
			const hits = requestedUrls.filter((u) => u === feed.url);
			expect(hits).toHaveLength(1);
		}
		expect(requestedUrls.some((u) => u.includes("fxstreet.com/rss/news"))).toBe(false);
	});

	it("selects a single fresh calendar adapter and prunes stale fallback/ghost rows in D1", async () => {
		expect(
			selectPrimaryCalendarAdapter([
				{ source_adapter: "fxsstatic", latest_updated_at: 1_000 },
				{ source_adapter: "tradingview-calendar", latest_updated_at: 10_000_000 },
			]),
		).toBe("tradingview-calendar");
		expect(
			selectPrimaryCalendarAdapter([
				{ source_adapter: "fxsstatic", latest_updated_at: 10_000_000 },
				{ source_adapter: "tradingview-calendar", latest_updated_at: 10_000_000 },
			]),
		).toBe("fxsstatic");

		await env.DB.batch([
			env.DB.prepare(
				`CREATE TABLE IF NOT EXISTS calendar_events (
					id TEXT NOT NULL,
					lang TEXT NOT NULL,
					event_id TEXT NOT NULL,
					name TEXT NOT NULL,
					period TEXT NOT NULL DEFAULT '',
					country_code TEXT NOT NULL,
					country_name TEXT NOT NULL,
					currency_code TEXT NOT NULL DEFAULT '',
					date_utc TEXT NOT NULL,
					timestamp INTEGER NOT NULL,
					impact INTEGER NOT NULL DEFAULT 1,
					event_type TEXT NOT NULL DEFAULT 'economic',
					actual TEXT,
					forecast TEXT,
					previous TEXT,
					actual_num REAL,
					forecast_num REAL,
					previous_num REAL,
					unit TEXT NOT NULL DEFAULT '',
					description TEXT,
					source TEXT,
					has_history INTEGER NOT NULL DEFAULT 1,
					source_adapter TEXT NOT NULL DEFAULT 'fxsstatic',
					revision_count INTEGER NOT NULL DEFAULT 0,
					first_seen_at INTEGER NOT NULL,
					updated_at INTEGER NOT NULL,
					PRIMARY KEY (id, lang)
				)`,
			),
			env.DB.prepare(
				`CREATE TABLE IF NOT EXISTS calendar_revisions (
					revision_id INTEGER PRIMARY KEY AUTOINCREMENT,
					event_date_id TEXT NOT NULL,
					event_id TEXT NOT NULL,
					lang TEXT NOT NULL,
					event_name TEXT NOT NULL,
					country_code TEXT NOT NULL,
					field_name TEXT NOT NULL,
					old_value TEXT,
					new_value TEXT,
					detected_at INTEGER NOT NULL
				)`,
			),
		]);

		const window = {
			fromUtc: "2026-12-17T00:00:00Z",
			toUtc: "2026-12-17T23:59:59Z",
		};
		const eventTs = Date.parse("2026-12-17T00:30:00Z");

		// 1. Seed stale fxsstatic rows (including a ghost row that will later disappear)
		await upsertCalendarEventsWithRevisions(
			env.DB,
			"zh-CN",
			"fxsstatic",
			[
				{
					id: "fxs-au-jobs",
					eventId: "ev-au-jobs",
					name: "澳大利亚就业人数变化（季调后）",
					period: "11月",
					countryCode: "AU",
					countryName: "澳大利亚",
					currencyCode: "AUD",
					dateUtc: "2026-12-17T00:30:00Z",
					timestamp: eventTs,
					impact: 3,
					eventType: "economic",
					actual: null,
					forecast: null,
					previous: "-43.5K",
					actualNum: null,
					forecastNum: null,
					previousNum: -43.5,
					unit: "K",
					description: null,
					source: null,
					hasHistory: true,
				},
				{
					id: "fxs-ghost",
					eventId: "ev-ghost",
					name: "已改期幽灵事件",
					period: "11月",
					countryCode: "RU",
					countryName: "俄罗斯",
					currencyCode: "RUB",
					dateUtc: "2026-12-17T00:30:00Z",
					timestamp: eventTs,
					impact: 1,
					eventType: "economic",
					actual: null,
					forecast: null,
					previous: null,
					actualNum: null,
					forecastNum: null,
					previousNum: null,
					unit: "",
					description: null,
					source: null,
					hasHistory: false,
				},
			],
			{ ...window, nowMs: 1_000_000 },
		);

		// 2. Simulate outage fallback to tradingview-calendar 1 hour later
		await upsertCalendarEventsWithRevisions(
			env.DB,
			"zh-CN",
			"tradingview-calendar",
			[
				{
					id: "tv-au-jobs",
					eventId: "tv-au-jobs",
					name: "Employment Change",
					period: "Nov",
					countryCode: "AU",
					countryName: "澳大利亚",
					currencyCode: "AUD",
					dateUtc: "2026-12-17T00:30:00Z",
					timestamp: eventTs,
					impact: 3,
					eventType: "economic",
					actual: "17.9K",
					forecast: "25K",
					previous: "-43.5K",
					actualNum: 17.9,
					forecastNum: 25,
					previousNum: -43.5,
					unit: "K",
					description: null,
					source: null,
					hasHistory: false,
				},
			],
			{ ...window, nowMs: 5_000_000 },
		);

		// Query during outage returns ONLY the fresh fallback adapter, never mixing stale fxsstatic rows
		const duringOutage = await queryCalendarFromD1(
			env.DB,
			window.fromUtc,
			window.toUtc,
			"zh-CN",
		);
		expect(duringOutage.adapter).toBe("tradingview-calendar");
		expect(duringOutage.items.map((i) => i.id)).toEqual(["tv-au-jobs"]);

		// 3. Primary fxsstatic recovers with actual/forecast values; fallback + ghost rows are pruned
		const recovery = await upsertCalendarEventsWithRevisions(
			env.DB,
			"zh-CN",
			"fxsstatic",
			[
				{
					id: "fxs-au-jobs",
					eventId: "ev-au-jobs",
					name: "澳大利亚就业人数变化（季调后）",
					period: "11月",
					countryCode: "AU",
					countryName: "澳大利亚",
					currencyCode: "AUD",
					dateUtc: "2026-12-17T00:30:00Z",
					timestamp: eventTs,
					impact: 3,
					eventType: "economic",
					actual: "17.9K",
					forecast: "25K",
					previous: "-43.5K",
					actualNum: 17.9,
					forecastNum: 25,
					previousNum: -43.5,
					unit: "K",
					description: null,
					source: null,
					hasHistory: true,
				},
			],
			{ ...window, nowMs: 6_000_000 },
		);
		expect(recovery.pruned).toBe(2);
		expect(recovery.revisions).toBe(2);

		const afterRecovery = await queryCalendarFromD1(
			env.DB,
			window.fromUtc,
			window.toUtc,
			"zh-CN",
		);
		expect(afterRecovery.adapter).toBe("fxsstatic");
		expect(afterRecovery.items).toHaveLength(1);
		expect(afterRecovery.items[0].id).toBe("fxs-au-jobs");
		expect(afterRecovery.items[0].actual).toBe("17.9K");
		expect(afterRecovery.items[0].forecast).toBe("25K");
	});

	it("evaluates Flagship flags safely with defaults, overrides, and error fallback", async () => {
		const ctx = buildRequestFlagContext(
			new Request("https://insights.vtstrade.com/api/v1/status", {
				headers: { "X-Tenant-Id": "tenant-a", Authorization: "Bearer secret" },
			}),
			"/api/v1/status",
			"zh-CN",
		);
		expect(ctx).toEqual({
			targetingKey: "tenant-a",
			tenantId: "tenant-a",
			lang: "zh-CN",
			path: "/api/v1/status",
			service: "vts-insights-worker",
		});

		// Empty local Flagship binding returns safe defaults matching existing behavior
		const localSnapshot = await evaluateFlagsSnapshot(env.FLAGS, env.AI_MODEL, ctx);
		expect(localSnapshot[FLAG_KEYS.AI_ENRICHMENT_ENABLED].value).toBe(true);
		expect(localSnapshot[FLAG_KEYS.CALENDAR_PRIMARY_FXSSTATIC].value).toBe(true);
		expect(localSnapshot[FLAG_KEYS.DISABLED_NEWS_ADAPTERS].value).toEqual([]);

		// Mock Flagship overrides & kill switches
		const mockFlags: FlagshipLike = {
			async getBooleanDetails(flagKey) {
				if (flagKey === FLAG_KEYS.AI_ENRICHMENT_ENABLED) {
					return { flagKey, value: false, variant: "off", reason: "DISABLED" };
				}
				if (flagKey === FLAG_KEYS.CALENDAR_PRIMARY_FXSSTATIC) {
					return { flagKey, value: false, variant: "fallback", reason: "DISABLED" };
				}
				throw new Error("simulated flagship failure");
			},
			async getStringDetails(flagKey) {
				return {
					flagKey,
					value: "@cf/meta/llama-3.1-8b-instruct-fast",
					variant: "llama8b",
					reason: "STATIC",
				};
			},
			async getNumberDetails(flagKey) {
				return { flagKey, value: 99, variant: "oversized", reason: "STATIC" };
			},
			async getObjectDetails<T extends object>(flagKey: string) {
				return {
					flagKey,
					value: { adapters: ["FXSTREET-RSS", " wallstreetcn ", ""] } as unknown as T,
					variant: "custom",
					reason: "TARGETING_MATCH",
				};
			},
		};

		const resolved = await resolveIngestFlags(mockFlags, env.AI_MODEL, ctx);
		expect(resolved.aiEnrichmentEnabled).toBe(false);
		expect(resolved.aiEnrichmentModel).toBe("@cf/meta/llama-3.1-8b-instruct-fast");
		expect(resolved.aiEnrichmentBatchSize).toBe(20);
		expect(resolved.calendarPrimaryFxsstatic).toBe(false);
		expect(resolved.fxstreetRssCronEnabled).toBe(true);
		expect(Array.from(resolved.disabledNewsAdapters)).toEqual(["fxstreet-rss", "wallstreetcn"]);
	});

	it("skips fxsstatic immediately when calendar-primary-fxsstatic flag is disabled", async () => {
		const requestedUrls: string[] = [];
		vi.spyOn(globalThis, "fetch").mockImplementationOnce(async (input) => {
			const url =
				typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
			requestedUrls.push(url);
			return new Response(
				JSON.stringify({
					status: "ok",
					result: [
						{
							id: "tv-101",
							title: "US CPI YoY",
							country: "US",
							date: "2026-12-17T13:30:00Z",
							importance: 1,
							actual: 2.7,
							forecast: 2.6,
							previous: 2.5,
							unit: "%",
							currency: "USD",
						},
					],
				}),
				{ status: 200, headers: { "Content-Type": "application/json" } },
			);
		});

		const res = await aggregateCalendarEvents(
			"2026-12-17T00:00:00Z",
			"2026-12-17T23:59:59Z",
			"zh-CN",
			5000,
			{ usePrimaryFxsstatic: false },
		);
		expect(res.adapter).toBe("tradingview-calendar");
		expect(res.fallbackUsed).toBe(false);
		expect(res.data).toHaveLength(1);
		expect(requestedUrls).toHaveLength(1);
		expect(requestedUrls[0]).toContain("economic-calendar.tradingview.com");
	});

	it("adapts Workers AI request payloads and output extraction across Flagship model families", () => {
		const deepseekReq = buildAiEnrichmentRequest(
			"@cf/deepseek-ai/deepseek-v4.1-flash-1214",
			"sys",
			[{ id: "1" }],
		);
		expect(deepseekReq.reasoning_effort).toBe("none");
		expect(deepseekReq.chat_template_kwargs).toBeUndefined();

		const glmReq = buildAiEnrichmentRequest("@cf/zai-org/glm-4.7-flash", "sys", [{ id: "1" }]);
		expect(glmReq.chat_template_kwargs).toEqual({ enable_thinking: false });
		expect(glmReq.reasoning_effort).toBeUndefined();

		const gemmaReq = buildAiEnrichmentRequest("@cf/google/gemma-4-26b-a4b-it", "sys", [
			{ id: "1" },
		]);
		expect(gemmaReq.chat_template_kwargs).toEqual({ enable_thinking: false });

		const gptOssReq = buildAiEnrichmentRequest("@cf/openai/gpt-oss-120b", "sys", [{ id: "1" }]);
		expect(gptOssReq.reasoning).toEqual({ effort: "low" });
		expect(gptOssReq.max_output_tokens).toBe(1600);
		expect(Array.isArray(gptOssReq.input)).toBe(true);
		expect(gptOssReq.messages).toBeUndefined();

		const llamaReq = buildAiEnrichmentRequest(
			"@cf/meta/llama-3.3-70b-instruct-fp8-fast",
			"sys",
			[{ id: "1" }],
		);
		expect(llamaReq.reasoning_effort).toBeUndefined();
		expect(llamaReq.chat_template_kwargs).toBeUndefined();

		const extractedResponsesApi = extractTextFromAiOutput({
			object: "response",
			output: [
				{ type: "reasoning", content: [{ type: "reasoning_text", text: "internal" }] },
				{
					type: "message",
					content: [
						{
							type: "output_text",
							text: '[{"id":"1","sentiment":"bullish","score":0.8,"tagCodes":["XAUUSD"],"impactNote":"黄金上涨"}]',
						},
					],
				},
			],
		});
		expect(parseAiEnrichmentJson(extractedResponsesApi)).toHaveLength(1);
	});

	it("verifies X-Insights-Admin-Token and preserves CF-Ray and timestamp on error responses", async () => {
		const missingReq = new Request("https://insights.vtstrade.com/api/v1/status");
		const wrongReq = new Request("https://insights.vtstrade.com/api/v1/status", {
			headers: { "X-Insights-Admin-Token": "wrong-token" },
		});
		const validReq = new Request("https://insights.vtstrade.com/api/v1/status", {
			headers: { "X-Insights-Admin-Token": "expected-admin-token" },
		});

		expect(await verifyAdminToken(missingReq, "expected-admin-token")).toBe(false);
		expect(await verifyAdminToken(wrongReq, "expected-admin-token")).toBe(false);
		expect(await verifyAdminToken(validReq, "expected-admin-token")).toBe(true);
		expect(await verifyAdminToken(missingReq, "")).toBe(true);

		const response = await exports.default.fetch("https://example.com/api/v1/unknown", {
			headers: { "cf-ray": "9999abcdef012345-SIN" },
		});
		expect(response.status).toBe(404);
		expect(response.headers.get("X-CF-Ray")).toBe("9999abcdef012345-SIN");
		const body = (await response.json()) as {
			code: number;
			cfRay?: string;
			timestamp?: string;
		};
		expect(body.cfRay).toBe("9999abcdef012345-SIN");
		expect(typeof body.timestamp).toBe("string");
		expect(Number.isFinite(Date.parse(body.timestamp ?? ""))).toBe(true);
	});

	it("classifies news coverVariant by content and serves zh-CN market tier without 502", async () => {
		expect(detectCoverVariant("黄仁勋损失1000亿美元", ["NVDA"])).toBe("tech");
		expect(detectCoverVariant("日本2027财年料发行约40万亿日圆新债--彭博", [])).toBe("rates");
		expect(
			detectCoverVariant("《汇市短评》美元/日圆相对持坚，日圆交叉盘进一步走低", ["USDJPY"]),
		).toBe("forex");
		expect(detectCoverVariant("一巨鲸将4,235枚ETH转移至新钱包并质押", ["ETHUSD"])).toBe(
			"crypto",
		);
		expect(detectCoverVariant("波音737 MAX空难家属促董事会重安全", ["BA"])).toBe("industry");
		expect(detectCoverVariant("A股异动丨三联虹普跌超7%，遭南京金羚起诉索赔8亿元", [])).toBe(
			"policy",
		);
		expect(detectCoverVariant("美联储主席鲍威尔发表讲话称将谨慎观察通胀", ["FED"])).toBe(
			"rates",
		);
		expect(detectCoverVariant("某央企董事长接受专访谈行业趋势", [])).toBe("speaker");
		expect(detectCoverVariant("现货黄金突破历史新高", ["XAUUSD"])).toBe("gold");
		expect(detectCoverVariant("OPEC+讨论原油减产协议", ["USOIL"])).toBe("macro");

		const aiParsed = parseAiEnrichmentJson(
			'[{"id":"n-2","sentiment":"neutral","score":0,"coverVariant":"tech","tagCodes":["NVDA"],"impactNote":"国产GPU交付提速"}]',
		);
		expect(aiParsed[0]?.coverVariant).toBe("tech");

		vi.spyOn(globalThis, "fetch").mockImplementationOnce(
			async () =>
				new Response(
					JSON.stringify({
						data: {
							items: [
								{
									id: "888",
									title: "港股午评：半导体股、软件类股活跃",
									content_short: "科技板块领涨",
									display_time: 1797472800,
								},
							],
						},
					}),
					{ status: 200, headers: { "Content-Type": "application/json" } },
				),
		);

		const marketRes = await aggregateNewsList("zh-CN", 5000, "market");
		expect(marketRes.adapter).toBe("wallstreetcn");
		expect(marketRes.data).toHaveLength(1);
		expect(marketRes.data[0].sourceTier).toBe("market");
		expect(marketRes.data[0].coverVariant).toBe("tech");
	});
});
