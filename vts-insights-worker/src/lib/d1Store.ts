import { normalizeLangKey } from "./locale.ts";
import { canonicalizeUrl } from "../adapters/news.ts";
import { logError } from "./http.ts";
import type {
	CalendarEventItem,
	CalendarRevisionItem,
	NewsArticleItem,
	SentimentLabel,
	SourceProvenance,
	SourceTier,
} from "../types.ts";

interface NewsRow {
	id: string;
	lang: string;
	title: string;
	summary: string;
	content: string;
	author: string;
	source_adapter: string;
	source_tier: string;
	published_at_utc: string;
	published_ts: number;
	image_url: string | null;
	cover_variant: string;
	tags_json: string;
	tag_codes_json: string;
	sentiment: string;
	sentiment_score: number;
	ai_impact: string | null;
	ai_enriched: number;
	breaking: number;
	source_url: string | null;
}

interface CalendarRow {
	id: string;
	lang: string;
	event_id: string;
	name: string;
	period: string;
	country_code: string;
	country_name: string;
	currency_code: string;
	date_utc: string;
	timestamp: number;
	impact: number;
	event_type: string;
	actual: string | null;
	forecast: string | null;
	previous: string | null;
	actual_num: number | null;
	forecast_num: number | null;
	previous_num: number | null;
	unit: string;
	description: string | null;
	source: string | null;
	has_history: number;
	source_adapter: string;
	revision_count: number;
	updated_at: number;
}

interface RevisionRow {
	revision_id: number;
	event_date_id: string;
	event_id: string;
	lang: string;
	event_name: string;
	country_code: string;
	field_name: string;
	old_value: string | null;
	new_value: string | null;
	detected_at: number;
}

// D1 has a single-column primary key. Keep upstream IDs stable in the public API
// and reuse legacy rows of the same language without a destructive migration.
function storageId(locale: string, id: string): string {
	return `locale:${locale}:${id}`;
}

function parseJsonStringArray(raw: string | null | undefined): string[] {
	if (!raw) return [];
	try {
		const parsed: unknown = JSON.parse(raw);
		return Array.isArray(parsed)
			? parsed.filter((v): v is string => typeof v === "string")
			: [];
	} catch {
		return [];
	}
}

function rowToNewsItem(row: NewsRow): NewsArticleItem {
	return {
		id: row.id.startsWith(storageId(row.lang, ""))
			? row.id.slice(storageId(row.lang, "").length)
			: row.id,
		title: row.title,
		summary: row.summary,
		content: row.content,
		author: row.author,
		sourceAdapter: row.source_adapter,
		sourceTier: (row.source_tier as SourceTier) || "wire",
		sentiment: (row.sentiment as SentimentLabel) || "neutral",
		sentimentScore: Number(row.sentiment_score ?? 0),
		aiImpact: row.ai_impact ?? null,
		aiEnriched: row.ai_enriched === 1,
		publishedAtUtc: row.published_at_utc,
		publishedTimestamp: Number(row.published_ts),
		imageUrl: row.image_url,
		coverVariant: row.cover_variant || "forex",
		tags: parseJsonStringArray(row.tags_json),
		tagCodes: parseJsonStringArray(row.tag_codes_json),
		breaking: row.breaking === 1,
		sourceUrl: row.source_url,
	};
}

function rowToCalendarEvent(row: CalendarRow): CalendarEventItem {
	return {
		id: row.id,
		eventId: row.event_id,
		name: row.name,
		period: row.period,
		countryCode: row.country_code,
		countryName: row.country_name,
		currencyCode: row.currency_code,
		dateUtc: row.date_utc,
		timestamp: Number(row.timestamp),
		impact: Number(row.impact),
		eventType: row.event_type === "holiday" ? "holiday" : "economic",
		actual: row.actual,
		forecast: row.forecast,
		previous: row.previous,
		actualNum: row.actual_num,
		forecastNum: row.forecast_num,
		previousNum: row.previous_num,
		unit: row.unit,
		description: row.description,
		source: row.source,
		hasHistory: row.has_history === 1,
		revisionCount: Number(row.revision_count ?? 0),
	};
}

export async function upsertNewsArticles(
	db: D1Database,
	lang: string,
	items: NewsArticleItem[],
): Promise<{ inserted: number; updated: number }> {
	if (items.length === 0) return { inserted: 0, updated: 0 };
	const langKey = normalizeLangKey(lang);
	const now = Date.now();

	const stmt = db.prepare(
		`INSERT INTO news_articles (
			id, lang, title, summary, content, author, source_adapter, source_tier,
			published_at_utc, published_ts, image_url, cover_variant,
			tags_json, tag_codes_json, sentiment, sentiment_score, breaking,
			source_url, canonical_url, first_seen_at, updated_at
		) VALUES (COALESCE((SELECT id FROM news_articles WHERE id=? AND lang=?), ?), ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET
			title = excluded.title,
			summary = CASE WHEN length(excluded.summary) > length(news_articles.summary) THEN excluded.summary ELSE news_articles.summary END,
			content = CASE WHEN length(excluded.content) > length(news_articles.content) THEN excluded.content ELSE news_articles.content END,
			source_tier = excluded.source_tier,
			image_url = COALESCE(excluded.image_url, news_articles.image_url),
			cover_variant = CASE WHEN news_articles.ai_enriched = 1 THEN news_articles.cover_variant ELSE excluded.cover_variant END,
			tags_json = excluded.tags_json,
			tag_codes_json = excluded.tag_codes_json,
			sentiment = excluded.sentiment,
			sentiment_score = excluded.sentiment_score,
			breaking = MAX(news_articles.breaking, excluded.breaking),
			updated_at = excluded.updated_at`,
	);

	const batches = items.map((item) =>
		stmt.bind(
			item.id,
			langKey,
			storageId(langKey, item.id),
			langKey,
			item.title,
			item.summary || item.title,
			item.content || item.summary || item.title,
			item.author || "Market Wire",
			item.sourceAdapter || "multi-news",
			item.sourceTier || "wire",
			item.publishedAtUtc,
			item.publishedTimestamp,
			item.imageUrl,
			item.coverVariant || "forex",
			JSON.stringify(item.tags ?? []),
			JSON.stringify(item.tagCodes ?? []),
			item.sentiment || "neutral",
			item.sentimentScore ?? 0,
			item.breaking ? 1 : 0,
			item.sourceUrl,
			canonicalizeUrl(item.sourceUrl),
			now,
			now,
		),
	);

	const results = await db.batch(batches);
	let changed = 0;
	for (const r of results) {
		changed += r.meta?.changes ?? 0;
	}
	return { inserted: changed, updated: Math.max(0, items.length - changed) };
}

export async function queryNewsFromD1(
	db: D1Database,
	options: {
		lang: string;
		keyword?: string;
		tag?: string;
		sentiment?: string;
		tier?: string;
		fromTs?: number;
		toTs?: number;
		limit: number;
	},
): Promise<{ items: NewsArticleItem[]; latestUpdatedAt: number }> {
	const langKey = normalizeLangKey(options.lang);
	const conditions = ["lang = ?"];
	const params: unknown[] = [langKey];

	if (options.sentiment && ["bullish", "bearish", "neutral"].includes(options.sentiment)) {
		conditions.push("sentiment = ?");
		params.push(options.sentiment);
	}
	if (options.tier && ["official", "wire", "market"].includes(options.tier)) {
		conditions.push("source_tier = ?");
		params.push(options.tier);
	}
	if (options.keyword) {
		const like = `%${options.keyword}%`;
		conditions.push("(title LIKE ? OR summary LIKE ? OR tags_json LIKE ? OR author LIKE ?)");
		params.push(like, like, like, like);
	}
	if (options.tag) {
		const like = `%${options.tag}%`;
		conditions.push("(tags_json LIKE ? OR tag_codes_json LIKE ? OR title LIKE ?)");
		params.push(like, like, like);
	}
	if (typeof options.fromTs === "number" && Number.isFinite(options.fromTs)) {
		conditions.push("published_ts >= ?");
		params.push(options.fromTs);
	}
	if (typeof options.toTs === "number" && Number.isFinite(options.toTs)) {
		conditions.push("published_ts <= ?");
		params.push(options.toTs);
	}

	const limit = Math.max(1, Math.min(200, options.limit));
	const sql = `SELECT id, lang, title, summary, content, author, source_adapter, source_tier,
		published_at_utc, published_ts, image_url, cover_variant, tags_json, tag_codes_json,
		sentiment, sentiment_score, ai_impact, ai_enriched, breaking, source_url, updated_at
		FROM news_articles
		WHERE ${conditions.join(" AND ")}
		ORDER BY published_ts DESC
		LIMIT ?`;
	params.push(limit);

	const { results } = await db
		.prepare(sql)
		.bind(...params)
		.all<NewsRow & { updated_at: number }>();

	let latestUpdatedAt = 0;
	const items = (results ?? []).map((row) => {
		if (row.updated_at > latestUpdatedAt) latestUpdatedAt = row.updated_at;
		return rowToNewsItem(row);
	});
	return { items, latestUpdatedAt };
}

export async function getNewsDetailFromD1(
	db: D1Database,
	id: string,
	lang: string,
): Promise<NewsArticleItem | null> {
	const locale = normalizeLangKey(lang);
	const row = await db
		.prepare(
			`SELECT id, lang, title, summary, content, author, source_adapter, source_tier,
			published_at_utc, published_ts, image_url, cover_variant, tags_json, tag_codes_json,
			sentiment, sentiment_score, ai_impact, ai_enriched, breaking, source_url
			FROM news_articles WHERE lang = ? AND id IN (?, ?) LIMIT 1`,
		)
		.bind(locale, id, storageId(locale, id))
		.first<NewsRow>();
	return row ? rowToNewsItem(row) : null;
}

export async function selectUnenrichedNewsFromD1(
	db: D1Database,
	lang: string,
	limit: number,
): Promise<NewsArticleItem[]> {
	const langKey = normalizeLangKey(lang);
	const { results } = await db
		.prepare(
			`SELECT id, lang, title, summary, content, author, source_adapter, source_tier,
			published_at_utc, published_ts, image_url, cover_variant, tags_json, tag_codes_json,
			sentiment, sentiment_score, ai_impact, ai_enriched, breaking, source_url
			FROM news_articles
			WHERE lang = ? AND ai_enriched = 0
			ORDER BY published_ts DESC
			LIMIT ?`,
		)
		.bind(langKey, Math.max(1, Math.min(20, limit)))
		.all<NewsRow>();
	return (results ?? []).map(rowToNewsItem);
}

export async function applyAiEnrichmentsToD1(
	db: D1Database,
	enrichments: Array<{
		id: string;
		sentiment: SentimentLabel;
		sentimentScore: number;
		tagCodes: string[];
		aiImpact: string;
		coverVariant?: string;
	}>,
	existingById: Map<string, NewsArticleItem>,
	lang: string,
): Promise<number> {
	if (enrichments.length === 0) return 0;
	const now = Date.now();
	const stmt = db.prepare(
		`UPDATE news_articles
		 SET sentiment = ?, sentiment_score = ?, tag_codes_json = ?, ai_impact = ?,
		     cover_variant = COALESCE(?, cover_variant), ai_enriched = 1, updated_at = ?
		 WHERE lang = ? AND id IN (?, ?)`,
	);
	const stmts: D1PreparedStatement[] = [];
	for (const item of enrichments) {
		const existing = existingById.get(item.id);
		const mergedCodes = Array.from(
			new Set([...(existing?.tagCodes ?? []), ...item.tagCodes]),
		).slice(0, 8);
		stmts.push(
			stmt.bind(
				item.sentiment,
				item.sentimentScore,
				JSON.stringify(mergedCodes),
				item.aiImpact || null,
				item.coverVariant ?? null,
				now,
				normalizeLangKey(lang),
				item.id,
				storageId(normalizeLangKey(lang), item.id),
			),
		);
	}
	const results = await db.batch(stmts);
	return results.reduce((acc, r) => acc + (r.meta?.changes ?? 0), 0);
}

const PRIMARY_CALENDAR_ADAPTER = "fxsstatic";
const ADAPTER_FRESHNESS_TOLERANCE_MS = 10 * 60 * 1000;

export function selectPrimaryCalendarAdapter(
	stats: ReadonlyArray<{ source_adapter: string; latest_updated_at: number }>,
	freshnessToleranceMs = ADAPTER_FRESHNESS_TOLERANCE_MS,
): string | null {
	if (stats.length === 0) return null;
	let overallMax = 0;
	let primaryMax: number | null = null;
	for (const row of stats) {
		const ts = Number(row.latest_updated_at ?? 0);
		if (ts > overallMax) overallMax = ts;
		if (row.source_adapter === PRIMARY_CALENDAR_ADAPTER) {
			primaryMax = primaryMax === null ? ts : Math.max(primaryMax, ts);
		}
	}
	if (primaryMax !== null && overallMax - primaryMax <= freshnessToleranceMs) {
		return PRIMARY_CALENDAR_ADAPTER;
	}
	let best = stats[0];
	for (let i = 1; i < stats.length; i += 1) {
		const candidate = stats[i];
		const bestTs = Number(best.latest_updated_at ?? 0);
		const candidateTs = Number(candidate.latest_updated_at ?? 0);
		if (
			candidateTs > bestTs ||
			(candidateTs === bestTs && candidate.source_adapter === PRIMARY_CALENDAR_ADAPTER)
		) {
			best = candidate;
		}
	}
	return best.source_adapter;
}

export async function upsertCalendarEventsWithRevisions(
	db: D1Database,
	lang: string,
	adapter: string,
	events: CalendarEventItem[],
	options?: { fromUtc?: string; toUtc?: string; nowMs?: number },
): Promise<{ upserted: number; revisions: number; pruned: number }> {
	if (events.length === 0) return { upserted: 0, revisions: 0, pruned: 0 };
	const langKey = normalizeLangKey(lang);
	const now = options?.nowMs ?? Date.now();

	// Load existing rows in this time span to detect real actual/forecast/previous revisions
	let minTs = Number.POSITIVE_INFINITY;
	let maxTs = Number.NEGATIVE_INFINITY;
	for (const ev of events) {
		if (ev.timestamp < minTs) minTs = ev.timestamp;
		if (ev.timestamp > maxTs) maxTs = ev.timestamp;
	}

	const existingMap = new Map<
		string,
		{
			actual: string | null;
			forecast: string | null;
			previous: string | null;
			revisionCount: number;
		}
	>();
	if (Number.isFinite(minTs) && Number.isFinite(maxTs)) {
		const { results } = await db
			.prepare(
				`SELECT id, actual, forecast, previous, revision_count
				 FROM calendar_events
				 WHERE lang = ? AND timestamp >= ? AND timestamp <= ?`,
			)
			.bind(langKey, minTs - 60_000, maxTs + 60_000)
			.all<{
				id: string;
				actual: string | null;
				forecast: string | null;
				previous: string | null;
				revision_count: number;
			}>();
		for (const row of results ?? []) {
			existingMap.set(row.id, {
				actual: row.actual,
				forecast: row.forecast,
				previous: row.previous,
				revisionCount: Number(row.revision_count ?? 0),
			});
		}
	}

	const revisionStmts: D1PreparedStatement[] = [];
	const revInsert = db.prepare(
		`INSERT INTO calendar_revisions (
			event_date_id, event_id, lang, event_name, country_code,
			field_name, old_value, new_value, detected_at
		) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`,
	);

	const upsertStmt = db.prepare(
		`INSERT INTO calendar_events (
			id, lang, event_id, name, period, country_code, country_name, currency_code,
			date_utc, timestamp, impact, event_type,
			actual, forecast, previous, actual_num, forecast_num, previous_num,
			unit, description, source, has_history, source_adapter, revision_count,
			first_seen_at, updated_at
		) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
		ON CONFLICT(id, lang) DO UPDATE SET
			name = excluded.name,
			period = excluded.period,
			date_utc = excluded.date_utc,
			timestamp = excluded.timestamp,
			impact = excluded.impact,
			actual = excluded.actual,
			forecast = excluded.forecast,
			previous = excluded.previous,
			actual_num = excluded.actual_num,
			forecast_num = excluded.forecast_num,
			previous_num = excluded.previous_num,
			unit = excluded.unit,
			description = COALESCE(excluded.description, calendar_events.description),
			source = COALESCE(excluded.source, calendar_events.source),
			source_adapter = excluded.source_adapter,
			revision_count = excluded.revision_count,
			updated_at = excluded.updated_at`,
	);

	const eventStmts: D1PreparedStatement[] = [];
	for (const ev of events) {
		const prev = existingMap.get(ev.id);
		let newRevCount = prev?.revisionCount ?? 0;

		if (prev) {
			const checks: Array<{
				field: "actual" | "forecast" | "previous";
				oldVal: string | null;
				newVal: string | null;
			}> = [
				{ field: "actual", oldVal: prev.actual, newVal: ev.actual },
				{ field: "forecast", oldVal: prev.forecast, newVal: ev.forecast },
				{ field: "previous", oldVal: prev.previous, newVal: ev.previous },
			];
			for (const check of checks) {
				if ((check.oldVal ?? "") !== (check.newVal ?? "") && check.newVal !== null) {
					newRevCount += 1;
					revisionStmts.push(
						revInsert.bind(
							ev.id,
							ev.eventId,
							langKey,
							ev.name,
							ev.countryCode,
							check.field,
							check.oldVal,
							check.newVal,
							now,
						),
					);
				}
			}
		}

		eventStmts.push(
			upsertStmt.bind(
				ev.id,
				langKey,
				ev.eventId,
				ev.name,
				ev.period,
				ev.countryCode,
				ev.countryName,
				ev.currencyCode,
				ev.dateUtc,
				ev.timestamp,
				ev.impact,
				ev.eventType,
				ev.actual,
				ev.forecast,
				ev.previous,
				ev.actualNum,
				ev.forecastNum,
				ev.previousNum,
				ev.unit,
				ev.description,
				ev.source,
				ev.hasHistory ? 1 : 0,
				adapter,
				newRevCount,
				now,
				now,
			),
		);
	}

	// Execute in chunks of 80 statements to stay well within D1 batch limits
	const allStmts = [...eventStmts, ...revisionStmts];
	for (let i = 0; i < allStmts.length; i += 80) {
		await db.batch(allStmts.slice(i, i + 80));
	}

	let pruned = 0;
	const windowFromMs = options?.fromUtc ? Date.parse(options.fromUtc) : Number.NaN;
	const windowToMs = options?.toUtc ? Date.parse(options.toUtc) : Number.NaN;
	if (Number.isFinite(windowFromMs) && Number.isFinite(windowToMs) && windowFromMs < windowToMs) {
		const pruneResult =
			adapter === PRIMARY_CALENDAR_ADAPTER
				? await db
						.prepare(
							`DELETE FROM calendar_events
							 WHERE lang = ? AND timestamp >= ? AND timestamp <= ?
							   AND (source_adapter != ? OR updated_at < ?)`,
						)
						.bind(langKey, windowFromMs, windowToMs, adapter, now)
						.run()
				: await db
						.prepare(
							`DELETE FROM calendar_events
							 WHERE lang = ? AND source_adapter = ? AND timestamp >= ? AND timestamp <= ?
							   AND updated_at < ?`,
						)
						.bind(langKey, adapter, windowFromMs, windowToMs, now)
						.run();
		pruned = pruneResult.meta?.changes ?? 0;
	}

	return { upserted: events.length, revisions: revisionStmts.length, pruned };
}

export async function queryCalendarFromD1(
	db: D1Database,
	fromUtc: string,
	toUtc: string,
	lang: string,
): Promise<{ items: CalendarEventItem[]; latestUpdatedAt: number; adapter: string | null }> {
	const langKey = normalizeLangKey(lang);
	const fromMs = Date.parse(fromUtc);
	const toMs = Date.parse(toUtc);
	if (!Number.isFinite(fromMs) || !Number.isFinite(toMs)) {
		return { items: [], latestUpdatedAt: 0, adapter: null };
	}

	const { results: adapterStats } = await db
		.prepare(
			`SELECT source_adapter, MAX(updated_at) AS latest_updated_at
			 FROM calendar_events
			 WHERE lang = ? AND timestamp >= ? AND timestamp <= ?
			 GROUP BY source_adapter`,
		)
		.bind(langKey, fromMs, toMs)
		.all<{ source_adapter: string; latest_updated_at: number }>();

	const selectedAdapter = selectPrimaryCalendarAdapter(adapterStats ?? []);
	if (!selectedAdapter) {
		return { items: [], latestUpdatedAt: 0, adapter: null };
	}

	const { results } = await db
		.prepare(
			`SELECT * FROM calendar_events
			 WHERE lang = ? AND source_adapter = ? AND timestamp >= ? AND timestamp <= ?
			 ORDER BY timestamp ASC
			 LIMIT 500`,
		)
		.bind(langKey, selectedAdapter, fromMs, toMs)
		.all<CalendarRow>();

	let latestUpdatedAt = 0;
	const items = (results ?? []).map((row) => {
		if (row.updated_at > latestUpdatedAt) latestUpdatedAt = row.updated_at;
		return rowToCalendarEvent(row);
	});
	return { items, latestUpdatedAt, adapter: selectedAdapter };
}

export async function queryCalendarRevisionsFromD1(
	db: D1Database,
	eventId: string | null,
	limit: number,
): Promise<CalendarRevisionItem[]> {
	const safeLimit = Math.max(1, Math.min(200, limit));
	const { results } = eventId
		? await db
				.prepare(
					`SELECT * FROM calendar_revisions WHERE event_id = ? ORDER BY detected_at DESC LIMIT ?`,
				)
				.bind(eventId, safeLimit)
				.all<RevisionRow>()
		: await db
				.prepare(`SELECT * FROM calendar_revisions ORDER BY detected_at DESC LIMIT ?`)
				.bind(safeLimit)
				.all<RevisionRow>();

	return (results ?? []).map((row) => ({
		revisionId: Number(row.revision_id),
		eventDateId: row.event_date_id,
		eventId: row.event_id,
		lang: row.lang,
		eventName: row.event_name,
		countryCode: row.country_code,
		fieldName: (row.field_name as CalendarRevisionItem["fieldName"]) || "actual",
		oldValue: row.old_value,
		newValue: row.new_value,
		detectedAt: new Date(row.detected_at).toISOString(),
	}));
}

export async function recordIngestRun(
	db: D1Database,
	run: {
		module: string;
		triggerType: "cron" | "on_demand";
		status: "ok" | "partial" | "error";
		insertedCount: number;
		updatedCount: number;
		revisionsCount: number;
		sources?: SourceProvenance[];
		durationMs: number;
		errorMsg?: string;
	},
): Promise<void> {
	try {
		await db
			.prepare(
				`INSERT INTO ingest_runs (
					run_id, module, trigger_type, status,
					inserted_count, updated_count, revisions_count,
					sources_json, duration_ms, error_msg, started_at
				) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`,
			)
			.bind(
				crypto.randomUUID(),
				run.module,
				run.triggerType,
				run.status,
				run.insertedCount,
				run.updatedCount,
				run.revisionsCount,
				run.sources ? JSON.stringify(run.sources) : null,
				run.durationMs,
				run.errorMsg ?? null,
				Date.now(),
			)
			.run();
	} catch (err) {
		logError("record_ingest_run_failed", {
			error: err instanceof Error ? err.message : String(err),
		});
	}
}

export async function getD1StatusSummary(db: D1Database): Promise<{
	counts: {
		news: number;
		aiEnrichedNews: number;
		calendarEvents: number;
		calendarRevisions: number;
		ingestRuns: number;
	};
	recentRuns: Array<Record<string, unknown>>;
}> {
	const [newsCount, aiEnrichedCount, calCount, revCount, runCount, recentRuns] =
		await Promise.all([
			db.prepare("SELECT COUNT(*) AS cnt FROM news_articles").first<{ cnt: number }>(),
			db
				.prepare("SELECT COUNT(*) AS cnt FROM news_articles WHERE ai_enriched = 1")
				.first<{ cnt: number }>(),
			db.prepare("SELECT COUNT(*) AS cnt FROM calendar_events").first<{ cnt: number }>(),
			db.prepare("SELECT COUNT(*) AS cnt FROM calendar_revisions").first<{ cnt: number }>(),
			db.prepare("SELECT COUNT(*) AS cnt FROM ingest_runs").first<{ cnt: number }>(),
			db
				.prepare(
					`SELECT run_id, module, trigger_type, status, inserted_count, updated_count,
				 revisions_count, duration_ms, error_msg, started_at
				 FROM ingest_runs ORDER BY started_at DESC LIMIT 10`,
				)
				.all<Record<string, unknown>>(),
		]);

	return {
		counts: {
			news: Number(newsCount?.cnt ?? 0),
			aiEnrichedNews: Number(aiEnrichedCount?.cnt ?? 0),
			calendarEvents: Number(calCount?.cnt ?? 0),
			calendarRevisions: Number(revCount?.cnt ?? 0),
			ingestRuns: Number(runCount?.cnt ?? 0),
		},
		recentRuns: recentRuns.results ?? [],
	};
}
