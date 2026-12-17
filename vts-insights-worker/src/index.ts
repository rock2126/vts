import { env } from "cloudflare:workers";
import { aggregateCalendarDetail, aggregateCalendarEvents } from "./adapters/calendar.ts";
import {
	aggregateNewsDetail,
	aggregateNewsList,
	OFFICIAL_FEEDS,
	prefetchOfficialFeeds,
} from "./adapters/news.ts";
import { aggregateTradingSignals } from "./adapters/signals.ts";
import { enrichNewsBatchWithWorkersAi } from "./lib/aiEnricher.ts";
import {
	buildRequestFlagContext,
	evaluateFlagsSnapshot,
	resolveCalendarPrimaryFlag,
	resolveDisabledNewsAdaptersFlag,
	resolveIngestFlags,
} from "./lib/flags.ts";
import {
	applyAiEnrichmentsToD1,
	getD1StatusSummary,
	getNewsDetailFromD1,
	queryCalendarFromD1,
	queryCalendarRevisionsFromD1,
	queryNewsFromD1,
	recordIngestRun,
	selectUnenrichedNewsFromD1,
	upsertCalendarEventsWithRevisions,
	upsertNewsArticles,
} from "./lib/d1Store.ts";
import {
	extractCfRay,
	jsonError,
	jsonSuccess,
	logError,
	logInfo,
	parsePositiveInt,
	verifyAdminToken,
	verifyBearerOrHeaderToken,
} from "./lib/http.ts";
import type { AdapterResult, SourceProvenance, SourceTier } from "./types.ts";

const D1_FRESHNESS_MS = 10 * 60 * 1000; // 10 minutes before live refresh

function defaultDateWindow(): { fromUtc: string; toUtc: string } {
	const now = new Date();
	const start = new Date(
		Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate(), 0, 0, 0),
	);
	const end = new Date(
		Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate(), 23, 59, 59),
	);
	return { fromUtc: start.toISOString(), toUtc: end.toISOString() };
}

function cronCalendarWindow(): { fromUtc: string; toUtc: string } {
	const now = new Date();
	const start = new Date(now.getTime() - 3 * 24 * 60 * 60 * 1000);
	const end = new Date(now.getTime() + 10 * 24 * 60 * 60 * 1000);
	return { fromUtc: start.toISOString(), toUtc: end.toISOString() };
}

export function shouldFetchFxstreetRss(
	triggerType: "cron" | "on_demand",
	nowMs = Date.now(),
): boolean {
	if (triggerType !== "cron") return true;
	// Poll FXStreet RSS every 15 minutes during Cron to avoid HTTP 429 rate limiting.
	return new Date(nowMs).getUTCMinutes() % 15 < 5;
}

async function runScheduledIngest(triggerType: "cron" | "on_demand"): Promise<{
	newsInserted: number;
	aiEnriched: number;
	calendarUpserted: number;
	calendarRevisions: number;
	sources: SourceProvenance[];
	durationMs: number;
}> {
	const startedAt = Date.now();
	const timeoutMs = parsePositiveInt(env.UPSTREAM_TIMEOUT_MS, 12000, 2000, 28000);
	const calWindow = cronCalendarWindow();
	const allSources: SourceProvenance[] = [];
	let newsInserted = 0;
	let aiEnriched = 0;
	let calendarUpserted = 0;
	let calendarRevisions = 0;
	let failures = 0;

	// Evaluate Flagship feature flags once per ingest run (safe defaults preserve existing behavior).
	const ingestFlags = await resolveIngestFlags(env.FLAGS, env.AI_MODEL, {
		targetingKey: `ingest:${triggerType}`,
		triggerType,
		service: "vts-insights-worker",
	});

	// Fetch official central-bank RSS feeds once per ingest cycle and reuse across zh-CN and en-US.
	const prefetchedOfficialFeeds = prefetchOfficialFeeds(timeoutMs);
	const zhExcludeAdapters =
		ingestFlags.disabledNewsAdapters.size > 0 ? ingestFlags.disabledNewsAdapters : undefined;
	const enExcludeSet = new Set<string>(ingestFlags.disabledNewsAdapters);
	if (!ingestFlags.fxstreetRssCronEnabled || !shouldFetchFxstreetRss(triggerType, startedAt)) {
		enExcludeSet.add("fxstreet-rss");
	}
	const enExcludeAdapters = enExcludeSet.size > 0 ? enExcludeSet : undefined;

	const [newsZh, newsEn, calZh, calEn] = await Promise.allSettled([
		aggregateNewsList("zh-CN", timeoutMs, undefined, {
			prefetchedOfficialFeeds,
			excludeAdapters: zhExcludeAdapters,
		}),
		aggregateNewsList("en-US", timeoutMs, undefined, {
			prefetchedOfficialFeeds,
			excludeAdapters: enExcludeAdapters,
		}),
		aggregateCalendarEvents(calWindow.fromUtc, calWindow.toUtc, "zh-CN", timeoutMs, {
			usePrimaryFxsstatic: ingestFlags.calendarPrimaryFxsstatic,
		}),
		aggregateCalendarEvents(calWindow.fromUtc, calWindow.toUtc, "en-US", timeoutMs, {
			usePrimaryFxsstatic: ingestFlags.calendarPrimaryFxsstatic,
		}),
	]);

	if (newsZh.status === "fulfilled") {
		const res = await upsertNewsArticles(env.DB, "zh-CN", newsZh.value.data);
		newsInserted += res.inserted;
		if (newsZh.value.sources) allSources.push(...newsZh.value.sources);
	} else {
		failures += 1;
		logError("cron_news_zh_failed", { error: String(newsZh.reason) });
	}

	if (newsEn.status === "fulfilled") {
		const res = await upsertNewsArticles(env.DB, "en-US", newsEn.value.data);
		newsInserted += res.inserted;
		if (newsEn.value.sources) allSources.push(...newsEn.value.sources);
	} else {
		failures += 1;
		logError("cron_news_en_failed", { error: String(newsEn.reason) });
	}

	if (calZh.status === "fulfilled") {
		const res = await upsertCalendarEventsWithRevisions(
			env.DB,
			"zh-CN",
			calZh.value.adapter,
			calZh.value.data,
			calWindow,
		);
		calendarUpserted += res.upserted;
		calendarRevisions += res.revisions;
	} else {
		failures += 1;
		logError("cron_cal_zh_failed", { error: String(calZh.reason) });
	}

	if (calEn.status === "fulfilled") {
		const res = await upsertCalendarEventsWithRevisions(
			env.DB,
			"en-US",
			calEn.value.adapter,
			calEn.value.data,
			calWindow,
		);
		calendarUpserted += res.upserted;
		calendarRevisions += res.revisions;
	} else {
		failures += 1;
		logError("cron_cal_en_failed", { error: String(calEn.reason) });
	}

	// Enrich newest un-enriched zh-CN & en-US articles via Cloudflare Workers AI (gated by Flagship)
	if (ingestFlags.aiEnrichmentEnabled) {
		for (const targetLang of ["zh-CN", "en-US"]) {
			try {
				const pending = await selectUnenrichedNewsFromD1(
					env.DB,
					targetLang,
					ingestFlags.aiEnrichmentBatchSize,
				);
				if (pending.length > 0) {
					const enriched = await enrichNewsBatchWithWorkersAi(
						env.AI,
						ingestFlags.aiEnrichmentModel,
						pending,
						targetLang,
					);
					if (enriched.length > 0) {
						const byId = new Map(pending.map((item) => [item.id, item]));
						aiEnriched += await applyAiEnrichmentsToD1(
							env.DB,
							enriched,
							byId,
							targetLang,
						);
					}
				}
			} catch (err) {
				logError("cron_ai_enrichment_failed", { lang: targetLang, error: String(err) });
			}
		}
	}

	const durationMs = Date.now() - startedAt;
	await recordIngestRun(env.DB, {
		module: "cron_all",
		triggerType,
		status: failures === 0 ? "ok" : failures < 4 ? "partial" : "error",
		insertedCount: newsInserted,
		updatedCount: calendarUpserted,
		revisionsCount: calendarRevisions,
		sources: allSources,
		durationMs,
	});

	logInfo("ingest_completed", {
		triggerType,
		newsInserted,
		aiEnriched,
		calendarUpserted,
		calendarRevisions,
		durationMs,
		failures,
		flags: {
			aiEnrichmentEnabled: ingestFlags.aiEnrichmentEnabled,
			aiEnrichmentModel: ingestFlags.aiEnrichmentModel,
			aiEnrichmentBatchSize: ingestFlags.aiEnrichmentBatchSize,
			calendarPrimaryFxsstatic: ingestFlags.calendarPrimaryFxsstatic,
			fxstreetRssCronEnabled: ingestFlags.fxstreetRssCronEnabled,
			disabledNewsAdapters: Array.from(ingestFlags.disabledNewsAdapters),
		},
	});

	return {
		newsInserted,
		aiEnriched,
		calendarUpserted,
		calendarRevisions,
		sources: allSources,
		durationMs,
	};
}

async function withEdgeCache<T>(
	request: Request,
	ctx: ExecutionContext,
	ttlSeconds: number,
	requestId: string,
	loader: () => Promise<AdapterResult<T>>,
): Promise<Response> {
	const cache = caches.default;
	const cacheKey = new Request(request.url, { method: "GET" });
	const cached = await cache.match(cacheKey);
	if (cached) {
		const hit = new Response(cached.body, cached);
		hit.headers.set("X-Request-Id", requestId);
		hit.headers.set("X-Cache-Status", "HIT");
		return hit;
	}

	const result = await loader();
	const response = jsonSuccess(
		result.data,
		{
			selectedAdapter: result.adapter,
			fallbackUsed: result.fallbackUsed,
			fetchedAt: new Date().toISOString(),
			requestId,
			cacheHit: false,
			storage: result.storage,
			sources: result.sources,
		},
		ttlSeconds,
	);
	response.headers.set("X-Cache-Status", "MISS");
	ctx.waitUntil(cache.put(cacheKey, response.clone()));
	return response;
}

export default {
	async scheduled(
		_controller: ScheduledController,
		_env: unknown,
		ctx: ExecutionContext,
	): Promise<void> {
		ctx.waitUntil(runScheduledIngest("cron"));
	},

	async fetch(request: Request, _env: unknown, ctx: ExecutionContext): Promise<Response> {
		const requestId = request.headers.get("X-Request-Id")?.trim() || crypto.randomUUID();
		const cfRay = extractCfRay(request);
		const url = new URL(request.url);
		const pathname = url.pathname.replace(/\/+$/, "") || "/";
		const adminTokenSecret = (env as unknown as { ADMIN_TOKEN?: string }).ADMIN_TOKEN;

		if (request.method === "OPTIONS") {
			return new Response(null, {
				status: 204,
				headers: {
					"Access-Control-Allow-Origin": "*",
					"Access-Control-Allow-Methods": "GET, POST, OPTIONS",
					"Access-Control-Allow-Headers":
						"Content-Type, Authorization, X-Aggregator-Token, X-Insights-Admin-Token, X-Request-Id",
				},
			});
		}

		if (pathname === "/" || pathname === "/health") {
			return jsonSuccess(
				{
					service: "vts-insights-worker",
					status: "ok",
					persistence: "cloudflare-d1",
					aiModel: env.AI_MODEL || "@cf/meta/llama-3.3-70b-instruct-fp8-fast",
					cron: "*/5 * * * *",
					endpoints: [
						"/api/v1/calendar/events",
						"/api/v1/calendar/events/:eventId/detail",
						"/api/v1/calendar/revisions",
						"/api/v1/news/articles",
						"/api/v1/news/articles/:id",
						"/api/v1/signals",
						"/api/v1/status",
					],
					adapters: {
						calendar: ["fxsstatic", "tradingview-calendar", "forexfactory"],
						news: [
							...OFFICIAL_FEEDS.map((f) => f.adapter),
							"wallstreetcn",
							"wallstreetcn-lives",
							"tradingview-news",
							"cnbc",
							"marketwatch",
							"fxstreet-rss",
						],
						signals: ["tradingview-scanner"],
					},
				},
				{
					selectedAdapter: "health",
					fallbackUsed: false,
					fetchedAt: new Date().toISOString(),
					requestId,
				},
				10,
			);
		}

		const authorized = await verifyBearerOrHeaderToken(request, env.API_TOKEN ?? "");
		if (!authorized) {
			logError("unauthorized_request", {
				requestId,
				cfRay,
				path: pathname,
				method: request.method,
			});
			return jsonError(
				401,
				"UNAUTHORIZED",
				"Invalid or missing aggregator token",
				requestId,
				cfRay,
			);
		}

		// Optional manual ingest trigger (POST /api/v1/ingest/run) — protected by WAF + ADMIN_TOKEN
		if (request.method === "POST" && pathname === "/api/v1/ingest/run") {
			const adminOk = await verifyAdminToken(request, adminTokenSecret);
			if (!adminOk) {
				logError("admin_unauthorized_request", {
					requestId,
					cfRay,
					path: pathname,
					method: request.method,
				});
				return jsonError(
					401,
					"UNAUTHORIZED",
					"Invalid or missing admin token",
					requestId,
					cfRay,
				);
			}
			try {
				const summary = await runScheduledIngest("on_demand");
				return jsonSuccess(
					summary,
					{
						selectedAdapter: "d1-ingest",
						fallbackUsed: false,
						fetchedAt: new Date().toISOString(),
						requestId,
						storage: "d1",
					},
					0,
				);
			} catch (err) {
				const message = err instanceof Error ? err.message : String(err);
				logError("manual_ingest_failed", { requestId, cfRay, error: message });
				return jsonError(500, "INGEST_FAILED", message, requestId, cfRay);
			}
		}

		if (request.method !== "GET") {
			logError("method_not_allowed", {
				requestId,
				cfRay,
				path: pathname,
				method: request.method,
			});
			return jsonError(405, "METHOD_NOT_ALLOWED", "Only GET is supported", requestId, cfRay);
		}

		const timeoutMs = parsePositiveInt(env.UPSTREAM_TIMEOUT_MS, 12000, 2000, 28000);
		const lang = url.searchParams.get("lang")?.trim() || "zh-CN";
		const flagContext = buildRequestFlagContext(request, pathname, lang);
		logInfo("incoming_request", { requestId, cfRay, path: pathname, lang });

		try {
			// 0. D1 ingestion status, storage metrics, and live Flagship feature flag states (WAF + ADMIN_TOKEN)
			if (pathname === "/api/v1/status") {
				const adminOk = await verifyAdminToken(request, adminTokenSecret);
				if (!adminOk) {
					logError("admin_unauthorized_request", {
						requestId,
						cfRay,
						path: pathname,
						method: request.method,
					});
					return jsonError(
						401,
						"UNAUTHORIZED",
						"Invalid or missing admin token",
						requestId,
						cfRay,
					);
				}
				const [summary, flags] = await Promise.all([
					getD1StatusSummary(env.DB),
					evaluateFlagsSnapshot(env.FLAGS, env.AI_MODEL, flagContext),
				]);
				return jsonSuccess(
					{ ...summary, flags },
					{
						selectedAdapter: "d1-status",
						fallbackUsed: false,
						fetchedAt: new Date().toISOString(),
						requestId,
						storage: "d1",
					},
					15,
				);
			}

			// 1. Economic Calendar events list (D1-first zero-jitter read, falls back to live + D1 upsert)
			if (pathname === "/api/v1/calendar/events") {
				const fallbackWindow = defaultDateWindow();
				const fromUtc = url.searchParams.get("from")?.trim() || fallbackWindow.fromUtc;
				const toUtc = url.searchParams.get("to")?.trim() || fallbackWindow.toUtc;
				const liveOnly = url.searchParams.get("live") === "1";
				const ttl = parsePositiveInt(env.CACHE_TTL_CALENDAR_SECONDS, 60, 10, 3600);

				return await withEdgeCache(request, ctx, ttl, requestId, async () => {
					if (!liveOnly) {
						try {
							const stored = await queryCalendarFromD1(env.DB, fromUtc, toUtc, lang);
							if (
								stored.items.length > 0 &&
								Date.now() - stored.latestUpdatedAt < D1_FRESHNESS_MS
							) {
								return {
									adapter: "d1-snapshot",
									fallbackUsed: false,
									storage: "d1",
									data: stored.items,
								};
							}
						} catch (err) {
							logError("d1_calendar_read_failed", { error: String(err) });
						}
					}
					const usePrimaryFxsstatic = await resolveCalendarPrimaryFlag(
						env.FLAGS,
						flagContext,
					);
					const live = await aggregateCalendarEvents(fromUtc, toUtc, lang, timeoutMs, {
						usePrimaryFxsstatic,
					});
					ctx.waitUntil(
						upsertCalendarEventsWithRevisions(env.DB, lang, live.adapter, live.data, {
							fromUtc,
							toUtc,
						}).catch((err) =>
							logError("d1_calendar_write_failed", { error: String(err) }),
						),
					);
					return { ...live, storage: "live" };
				});
			}

			// 1b. Economic Calendar revisions audit log
			if (pathname === "/api/v1/calendar/revisions") {
				const eventId = url.searchParams.get("eventId")?.trim() || null;
				const limit = parsePositiveInt(
					url.searchParams.get("limit") ?? undefined,
					50,
					1,
					200,
				);
				const revisions = await queryCalendarRevisionsFromD1(env.DB, eventId, limit);
				return jsonSuccess(
					revisions,
					{
						selectedAdapter: "d1-revisions",
						fallbackUsed: false,
						fetchedAt: new Date().toISOString(),
						requestId,
						storage: "d1",
					},
					30,
				);
			}

			// 2. Economic Calendar event detail + multi-year history
			const calDetailMatch = pathname.match(/^\/api\/v1\/calendar\/events\/([^/]+)\/detail$/);
			if (calDetailMatch) {
				const eventId = decodeURIComponent(calDetailMatch[1]);
				const eventDateId = url.searchParams.get("eventDateId")?.trim() || null;
				const ttl = parsePositiveInt(env.CACHE_TTL_CALENDAR_DETAIL_SECONDS, 300, 30, 86400);
				return await withEdgeCache(request, ctx, ttl, requestId, () =>
					aggregateCalendarDetail(eventId, eventDateId, lang, timeoutMs),
				);
			}

			// 3. Market News list (D1-first with historical search, keyword q, tag, sentiment, tier)
			if (pathname === "/api/v1/news/articles") {
				const keyword = url.searchParams.get("q")?.trim() || undefined;
				const tag = url.searchParams.get("tag")?.trim() || undefined;
				const sentiment =
					url.searchParams.get("sentiment")?.trim().toLowerCase() || undefined;
				const tier = url.searchParams.get("tier")?.trim().toLowerCase() || undefined;
				const limit = parsePositiveInt(
					url.searchParams.get("limit") ?? undefined,
					80,
					1,
					200,
				);
				const fromTsRaw = url.searchParams.get("fromTs");
				const toTsRaw = url.searchParams.get("toTs");
				const fromTs = fromTsRaw ? Number(fromTsRaw) : undefined;
				const toTs = toTsRaw ? Number(toTsRaw) : undefined;
				const liveOnly = url.searchParams.get("live") === "1";
				const hasHistoryFilter = Boolean(keyword || sentiment || tier || fromTs || toTs);
				const liveTier: SourceTier | undefined =
					tier === "official" || tier === "wire" || tier === "market" ? tier : undefined;
				const ttl = parsePositiveInt(env.CACHE_TTL_NEWS_SECONDS, 60, 10, 3600);

				return await withEdgeCache(request, ctx, ttl, requestId, async () => {
					if (!liveOnly) {
						try {
							const stored = await queryNewsFromD1(env.DB, {
								lang,
								keyword,
								tag,
								sentiment,
								tier,
								fromTs,
								toTs,
								limit,
							});
							const isFresh = Date.now() - stored.latestUpdatedAt < D1_FRESHNESS_MS;
							if (
								(stored.items.length > 0 && (isFresh || hasHistoryFilter)) ||
								(stored.items.length === 0 && hasHistoryFilter && !liveTier)
							) {
								return {
									adapter: "d1-snapshot",
									fallbackUsed: false,
									storage: "d1",
									data: stored.items,
								};
							}
						} catch (err) {
							logError("d1_news_read_failed", { error: String(err) });
						}
					}

					const disabledAdapters = await resolveDisabledNewsAdaptersFlag(
						env.FLAGS,
						flagContext,
					);
					const live = await aggregateNewsList(lang, timeoutMs, liveTier, {
						excludeAdapters: disabledAdapters.size > 0 ? disabledAdapters : undefined,
					});
					ctx.waitUntil(
						upsertNewsArticles(env.DB, lang, live.data).catch((err) =>
							logError("d1_news_write_failed", { error: String(err) }),
						),
					);
					return { ...live, storage: "live" };
				});
			}

			// 4. Market News detail (D1 cache hit for full content, else live fetch + D1 backfill)
			const newsDetailMatch = pathname.match(/^\/api\/v1\/news\/articles\/([^/]+)$/);
			if (newsDetailMatch) {
				const encodedId = decodeURIComponent(newsDetailMatch[1]);
				const ttl = parsePositiveInt(env.CACHE_TTL_NEWS_DETAIL_SECONDS, 300, 30, 86400);
				return await withEdgeCache(request, ctx, ttl, requestId, async () => {
					try {
						const cached = await getNewsDetailFromD1(env.DB, encodedId, lang);
						if (
							cached &&
							cached.content.length > Math.max(cached.title.length + 40, 200)
						) {
							return {
								adapter: cached.sourceAdapter || "d1-snapshot",
								fallbackUsed: false,
								storage: "d1",
								data: cached,
							};
						}
					} catch (err) {
						logError("d1_news_detail_read_failed", { error: String(err) });
					}
					const live = await aggregateNewsDetail(encodedId, lang, timeoutMs);
					if (live.data) {
						ctx.waitUntil(
							upsertNewsArticles(env.DB, lang, [live.data]).catch((err) =>
								logError("d1_news_detail_write_failed", { error: String(err) }),
							),
						);
					}
					return live;
				});
			}

			// 5. Trading Signals
			if (pathname === "/api/v1/signals") {
				const category = url.searchParams.get("category")?.trim() || "all";
				const ttl = parsePositiveInt(env.CACHE_TTL_SIGNALS_SECONDS, 120, 15, 3600);
				return await withEdgeCache(request, ctx, ttl, requestId, () =>
					aggregateTradingSignals(category, lang, timeoutMs),
				);
			}

			return jsonError(404, "NOT_FOUND", `Route not found: ${pathname}`, requestId, cfRay);
		} catch (err) {
			const message = err instanceof Error ? err.message : String(err);
			logError("request_failed", { requestId, cfRay, path: pathname, error: message });
			return jsonError(502, "UPSTREAM_UNAVAILABLE", message, requestId, cfRay);
		}
	},
} satisfies ExportedHandler;
