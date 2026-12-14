import { exports } from "cloudflare:workers";
import { afterEach, describe, expect, it, vi } from "vite-plus/test";
import { normalizeLangKey, signalCopy } from "../src/lib/locale.ts";
import { deduplicateRankedArticles, mapTvLang } from "../src/adapters/news.ts";
import { parseAiEnrichmentJson } from "../src/lib/aiEnricher.ts";
import { fromBase64Url, stripHtml, toBase64Url } from "../src/lib/http.ts";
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
});
