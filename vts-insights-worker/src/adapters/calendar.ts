import { normalizeLangKey } from "../lib/locale.ts";
import { fetchBoundedJson, logError, stripHtml } from "../lib/http.ts";
import type {
	AdapterResult,
	CalendarDetailPayload,
	CalendarEventItem,
	CalendarHistoryPoint,
} from "../types.ts";

interface FxsEventDateRaw {
	id?: string;
	eventId?: string;
	dateUtc?: string;
	periodDateUtc?: string;
	periodType?: string;
	actual?: number | null;
	revised?: number | null;
	consensus?: number | null;
	previous?: number | null;
	name?: string;
	countryCode?: string;
	currencyCode?: string;
	unit?: string | null;
	potency?: string | null;
	volatility?: string | null;
	isAllDay?: boolean;
	isReport?: boolean;
	isSpeech?: boolean;
	hasHistorical?: boolean;
	description?: string | null;
	source?: string | null;
}

interface FxsHistoricalRaw {
	id?: string;
	dateUtc?: string;
	periodDateUtc?: string;
	actual?: number | null;
	consensus?: number | null;
	previous?: number | null;
	revised?: number | null;
}

interface TvCalendarResponse {
	status?: string;
	result?: TvCalendarEventRaw[];
}

interface TvCalendarEventRaw {
	id?: string;
	title?: string;
	country?: string;
	indicator?: string;
	comment?: string;
	date?: string;
	period?: string;
	importance?: number;
	actual?: number | null;
	forecast?: number | null;
	previous?: number | null;
	unit?: string | null;
	currency?: string | null;
	source?: string | null;
}

interface ForexFactoryEventRaw {
	title?: string;
	country?: string;
	date?: string;
	impact?: string;
	forecast?: string;
	previous?: string;
}

const CURRENCY_TO_COUNTRY: Record<string, string> = {
	USD: "US",
	EUR: "EA",
	GBP: "GB",
	JPY: "JP",
	CNY: "CN",
	AUD: "AU",
	NZD: "NZ",
	CAD: "CA",
	CHF: "CH",
};

const COUNTRY_NAMES_ZH: Record<string, string> = {
	US: "美国",
	GB: "英国",
	EA: "欧元区",
	DE: "德国",
	FR: "法国",
	IT: "意大利",
	ES: "西班牙",
	CN: "中国",
	JP: "日本",
	CA: "加拿大",
	AU: "澳大利亚",
	NZ: "新西兰",
	CH: "瑞士",
	KR: "韩国",
	IN: "印度",
	HK: "中国香港",
	SG: "新加坡",
	BR: "巴西",
	MX: "墨西哥",
	ZA: "南非",
	SE: "瑞典",
	NO: "挪威",
	PL: "波兰",
	TR: "土耳其",
	RU: "俄罗斯",
};

const COUNTRY_NAMES_EN: Record<string, string> = {
	US: "United States",
	GB: "United Kingdom",
	EA: "Euro Area",
	DE: "Germany",
	FR: "France",
	IT: "Italy",
	ES: "Spain",
	CN: "China",
	JP: "Japan",
	CA: "Canada",
	AU: "Australia",
	NZ: "New Zealand",
	CH: "Switzerland",
	KR: "South Korea",
	IN: "India",
	HK: "Hong Kong",
	SG: "Singapore",
	BR: "Brazil",
	MX: "Mexico",
	ZA: "South Africa",
	SE: "Sweden",
	NO: "Norway",
	PL: "Poland",
	TR: "Turkey",
	RU: "Russia",
};

function isChineseLang(lang: string): boolean {
	return lang.toLowerCase().startsWith("zh");
}

export function mapFxsCulture(lang: string): { culture: string; origin: string } {
	const lower = lang.trim().toLowerCase();
	const origin = "https://www.fxstreet.com";
	// calendar-api.fxsstatic.com rejects Origin https://www.fxstreet.cn and culture zh-tw/zh-hk with HTTP 403.
	if (lower.startsWith("zh")) return { culture: "zh-cn", origin };
	if (lower.startsWith("ja")) return { culture: "ja", origin };
	if (lower.startsWith("es")) return { culture: "es", origin };
	if (lower.startsWith("de")) return { culture: "de", origin };
	if (lower.startsWith("fr")) return { culture: "fr", origin };
	if (lower.startsWith("vi")) return { culture: "vi", origin };
	return { culture: "en", origin };
}

function normalizeCountryCode(raw: string | undefined | null): string {
	const code = (raw ?? "").trim().toUpperCase();
	if (code === "UK") return "GB";
	if (code === "EMU" || code === "EU") return "EA";
	return code || "US";
}

function resolveCountryName(code: string, lang: string): string {
	const locale = normalizeLangKey(lang);
	if (locale !== "en-US" && locale !== "zh-CN") {
		if (code === "EA")
			return {
				"zh-TW": "歐元區",
				"id-ID": "Zona Euro",
				"ja-JP": "ユーロ圏",
				"ms-MY": "Zon Euro",
				"th-TH": "ยูโรโซน",
				"vi-VN": "Khu vực đồng euro",
			}[locale];
		if (/^[A-Z]{2}$/.test(code))
			return new Intl.DisplayNames(locale, { type: "region" }).of(code) ?? code;
	}
	const map = isChineseLang(lang) ? COUNTRY_NAMES_ZH : COUNTRY_NAMES_EN;
	return map[code] ?? code;
}

function resolvePotencySuffix(potency: string | null | undefined): string {
	const p = (potency ?? "").toUpperCase();
	if (p === "K") return "K";
	if (p === "M") return "M";
	if (p === "B") return "B";
	if (p === "T") return "T";
	return "";
}

function resolveUnit(unit: string | null | undefined, potency: string | null | undefined): string {
	const cleanUnit = (unit ?? "").trim();
	const pot = resolvePotencySuffix(potency);
	if (cleanUnit === "%") return "%";
	if (cleanUnit && pot && !cleanUnit.endsWith(pot)) return `${cleanUnit}${pot}`;
	return cleanUnit || pot;
}

function formatNumericValue(value: number | null | undefined, unit: string): string | null {
	if (value === null || value === undefined || !Number.isFinite(value)) {
		return null;
	}
	const formatted = Number.isInteger(value) ? String(value) : String(Number(value.toFixed(4)));
	if (!unit) return formatted;
	if (unit === "%" || unit === "K" || unit === "M" || unit === "B" || unit === "T") {
		return `${formatted}${unit}`;
	}
	return `${formatted} ${unit}`;
}

function formatPeriod(
	periodDateUtc: string | undefined,
	periodType: string | undefined,
	lang: string,
): string {
	if (!periodDateUtc) return "";
	const date = new Date(periodDateUtc);
	if (Number.isNaN(date.getTime())) return "";
	const month = date.getUTCMonth() + 1;
	const type = (periodType ?? "").toUpperCase();
	const locale = normalizeLangKey(lang);
	if (type === "QUARTER") return "Q" + (Math.floor((month - 1) / 3) + 1);
	if (type === "YEAR") return String(date.getUTCFullYear());
	const withDay = type === "WEEK" || type === "DAY";
	return date.toLocaleDateString(locale, {
		calendar: "gregory",
		timeZone: "UTC",
		month: "short",
		day: withDay ? "numeric" : undefined,
	});
}

function mapFxsVolatility(volatility: string | null | undefined): number {
	const v = (volatility ?? "").toUpperCase();
	if (v === "HIGH") return 3;
	if (v === "MEDIUM") return 2;
	return 1;
}

function normalizeFxsEvent(raw: FxsEventDateRaw, lang: string): CalendarEventItem {
	const countryCode = normalizeCountryCode(raw.countryCode);
	const unit = resolveUnit(raw.unit, raw.potency);
	const dateUtc = raw.dateUtc ?? new Date().toISOString();
	const ts = Date.parse(dateUtc);
	const name = (raw.name ?? "").trim();
	const isHoliday =
		Boolean(raw.isAllDay) &&
		raw.actual === null &&
		raw.consensus === null &&
		raw.previous === null &&
		/holiday|休市|假日|节|假期|bank holiday/i.test(name);

	return {
		id: raw.id ?? raw.eventId ?? crypto.randomUUID(),
		eventId: raw.eventId ?? raw.id ?? crypto.randomUUID(),
		name,
		period: formatPeriod(raw.periodDateUtc, raw.periodType, lang),
		countryCode,
		countryName: resolveCountryName(countryCode, lang),
		currencyCode: (raw.currencyCode ?? "").trim().toUpperCase(),
		dateUtc,
		timestamp: Number.isFinite(ts) ? ts : Date.now(),
		impact: mapFxsVolatility(raw.volatility),
		eventType: isHoliday ? "holiday" : "economic",
		actual: formatNumericValue(raw.actual, unit),
		forecast: formatNumericValue(raw.consensus, unit),
		previous: formatNumericValue(raw.previous, unit),
		actualNum: typeof raw.actual === "number" ? raw.actual : null,
		forecastNum: typeof raw.consensus === "number" ? raw.consensus : null,
		previousNum: typeof raw.previous === "number" ? raw.previous : null,
		unit,
		description: raw.description ? stripHtml(raw.description) : null,
		source: raw.source ?? null,
		hasHistory: raw.hasHistorical !== false && !isHoliday && !raw.isSpeech,
	};
}

async function fetchFromFxsStatic(
	fromUtc: string,
	toUtc: string,
	lang: string,
	timeoutMs: number,
): Promise<CalendarEventItem[]> {
	const { culture, origin } = mapFxsCulture(lang);
	const url =
		`https://calendar-api.fxsstatic.com/${culture}/api/v1/eventDates/` +
		`${encodeURIComponent(fromUtc)}/${encodeURIComponent(toUtc)}` +
		`?volatilities=NONE&volatilities=LOW&volatilities=MEDIUM&volatilities=HIGH`;
	const rows = await fetchBoundedJson<FxsEventDateRaw[]>(url, {
		headers: {
			Origin: origin,
			Referer: `${origin}/`,
		},
		timeoutMs,
	});
	if (!Array.isArray(rows)) {
		throw new Error("fxsstatic calendar response was not an array");
	}
	return rows
		.map((row) => normalizeFxsEvent(row, lang))
		.sort((a, b) => a.timestamp - b.timestamp);
}

async function fetchFromTradingViewCalendar(
	fromUtc: string,
	toUtc: string,
	lang: string,
	timeoutMs: number,
): Promise<CalendarEventItem[]> {
	const url =
		`https://economic-calendar.tradingview.com/events?from=${encodeURIComponent(fromUtc)}` +
		`&to=${encodeURIComponent(toUtc)}`;
	const payload = await fetchBoundedJson<TvCalendarResponse>(url, {
		headers: {
			Origin: "https://www.tradingview.com",
			Referer: "https://www.tradingview.com/",
		},
		timeoutMs,
	});
	const rows = Array.isArray(payload.result) ? payload.result : [];
	return rows
		.map((raw): CalendarEventItem => {
			const countryCode = normalizeCountryCode(raw.country);
			const unit = (raw.unit ?? "").trim();
			const dateUtc = raw.date ?? new Date().toISOString();
			const ts = Date.parse(dateUtc);
			const rawImpact = raw.importance ?? 0;
			const impact = rawImpact >= 1 ? 3 : rawImpact === 0 ? 2 : 1;
			return {
				id: String(raw.id ?? crypto.randomUUID()),
				eventId: String(raw.id ?? crypto.randomUUID()),
				name: (raw.title ?? raw.indicator ?? "").trim(),
				period: (raw.period ?? "").trim(),
				countryCode,
				countryName: resolveCountryName(countryCode, lang),
				currencyCode: (raw.currency ?? "").trim().toUpperCase(),
				dateUtc,
				timestamp: Number.isFinite(ts) ? ts : Date.now(),
				impact,
				eventType: "economic",
				actual: formatNumericValue(raw.actual, unit),
				forecast: formatNumericValue(raw.forecast, unit),
				previous: formatNumericValue(raw.previous, unit),
				actualNum: typeof raw.actual === "number" ? raw.actual : null,
				forecastNum: typeof raw.forecast === "number" ? raw.forecast : null,
				previousNum: typeof raw.previous === "number" ? raw.previous : null,
				unit,
				description: raw.comment ? stripHtml(raw.comment) : null,
				source: raw.source ?? null,
				hasHistory: false,
			};
		})
		.sort((a, b) => a.timestamp - b.timestamp);
}

async function fetchFromForexFactory(
	fromUtc: string,
	toUtc: string,
	lang: string,
	timeoutMs: number,
): Promise<CalendarEventItem[]> {
	const rows = await fetchBoundedJson<ForexFactoryEventRaw[]>(
		"https://nfs.faireconomy.media/ff_calendar_thisweek.json",
		{ timeoutMs },
	);
	if (!Array.isArray(rows)) throw new Error("ForexFactory feed was not an array");
	const fromMs = Date.parse(fromUtc);
	const toMs = Date.parse(toUtc);

	return rows
		.map((raw, idx): CalendarEventItem | null => {
			const ts = raw.date ? Date.parse(raw.date) : Number.NaN;
			if (!Number.isFinite(ts)) return null;
			if (Number.isFinite(fromMs) && ts < fromMs) return null;
			if (Number.isFinite(toMs) && ts > toMs) return null;
			const currency = (raw.country ?? "").trim().toUpperCase();
			const countryCode = CURRENCY_TO_COUNTRY[currency] ?? "US";
			const rawImpact = (raw.impact ?? "").toLowerCase();
			const impact = rawImpact === "high" ? 3 : rawImpact === "medium" ? 2 : 1;
			const isHoliday = rawImpact === "holiday";
			return {
				id: `ff-${ts}-${idx}`,
				eventId: `ff-${ts}-${idx}`,
				name: (raw.title ?? "").trim(),
				period: "",
				countryCode,
				countryName: resolveCountryName(countryCode, lang),
				currencyCode: currency,
				dateUtc: new Date(ts).toISOString(),
				timestamp: ts,
				impact,
				eventType: isHoliday ? "holiday" : "economic",
				actual: null,
				forecast: raw.forecast?.trim() || null,
				previous: raw.previous?.trim() || null,
				actualNum: null,
				forecastNum: null,
				previousNum: null,
				unit: "",
				description: null,
				source: "ForexFactory",
				hasHistory: false,
			};
		})
		.filter((item): item is CalendarEventItem => item !== null)
		.sort((a, b) => a.timestamp - b.timestamp);
}

export async function aggregateCalendarEvents(
	fromUtc: string,
	toUtc: string,
	lang: string,
	timeoutMs: number,
	options?: { usePrimaryFxsstatic?: boolean },
): Promise<AdapterResult<CalendarEventItem[]>> {
	const usePrimaryFxsstatic = options?.usePrimaryFxsstatic ?? true;

	if (usePrimaryFxsstatic) {
		try {
			const data = await fetchFromFxsStatic(fromUtc, toUtc, lang, timeoutMs);
			return {
				adapter: "fxsstatic",
				fallbackUsed: false,
				data,
				sources: [{ adapter: "fxsstatic", tier: "market", count: data.length, ok: true }],
			};
		} catch (err) {
			logError("calendar_primary_failed", {
				adapter: "fxsstatic",
				error: err instanceof Error ? err.message : String(err),
			});
		}
	}

	try {
		const tvData = await fetchFromTradingViewCalendar(fromUtc, toUtc, lang, timeoutMs);
		const sources: NonNullable<AdapterResult<CalendarEventItem[]>["sources"]> =
			usePrimaryFxsstatic
				? [
						{ adapter: "fxsstatic", tier: "market", count: 0, ok: false },
						{
							adapter: "tradingview-calendar",
							tier: "market",
							count: tvData.length,
							ok: true,
						},
					]
				: [
						{
							adapter: "tradingview-calendar",
							tier: "market",
							count: tvData.length,
							ok: true,
						},
					];
		return {
			adapter: "tradingview-calendar",
			fallbackUsed: usePrimaryFxsstatic,
			data: tvData,
			sources,
		};
	} catch (err) {
		logError("calendar_secondary_failed", {
			adapter: "tradingview-calendar",
			error: err instanceof Error ? err.message : String(err),
		});
	}

	const ffData = await fetchFromForexFactory(fromUtc, toUtc, lang, timeoutMs);
	const ffSources: NonNullable<AdapterResult<CalendarEventItem[]>["sources"]> =
		usePrimaryFxsstatic
			? [
					{ adapter: "fxsstatic", tier: "market", count: 0, ok: false },
					{ adapter: "tradingview-calendar", tier: "market", count: 0, ok: false },
					{ adapter: "forexfactory", tier: "market", count: ffData.length, ok: true },
				]
			: [
					{ adapter: "tradingview-calendar", tier: "market", count: 0, ok: false },
					{ adapter: "forexfactory", tier: "market", count: ffData.length, ok: true },
				];
	return {
		adapter: "forexfactory",
		fallbackUsed: true,
		data: ffData,
		sources: ffSources,
	};
}

export async function aggregateCalendarDetail(
	eventId: string,
	eventDateId: string | null,
	lang: string,
	timeoutMs: number,
): Promise<AdapterResult<CalendarDetailPayload>> {
	const { culture, origin } = mapFxsCulture(lang);
	const headers = { Origin: origin, Referer: `${origin}/` };

	const detailUrl = eventDateId
		? `https://calendar-api.fxsstatic.com/${culture}/api/v1/eventDates/${encodeURIComponent(eventDateId)}`
		: `https://calendar-api.fxsstatic.com/${culture}/api/v1/events/${encodeURIComponent(eventId)}`;
	const historyUrl = `https://calendar-api.fxsstatic.com/${culture}/api/v1/events/${encodeURIComponent(eventId)}/historical`;

	const [detailRes, historyRes] = await Promise.allSettled([
		fetchBoundedJson<FxsEventDateRaw>(detailUrl, { headers, timeoutMs }),
		fetchBoundedJson<FxsHistoricalRaw[]>(historyUrl, { headers, timeoutMs }),
	]);

	let eventDetailRaw: FxsEventDateRaw | null =
		detailRes.status === "fulfilled" ? detailRes.value : null;

	// If culture-specific detail failed (e.g. non-en missing), retry in English
	if (!eventDetailRaw && culture !== "en") {
		try {
			const fallbackUrl = eventDateId
				? `https://calendar-api.fxsstatic.com/en/api/v1/eventDates/${encodeURIComponent(eventDateId)}`
				: `https://calendar-api.fxsstatic.com/en/api/v1/events/${encodeURIComponent(eventId)}`;
			eventDetailRaw = await fetchBoundedJson<FxsEventDateRaw>(fallbackUrl, {
				headers: {
					Origin: "https://www.fxstreet.com",
					Referer: "https://www.fxstreet.com/",
				},
				timeoutMs,
			});
		} catch {
			eventDetailRaw = null;
		}
	}

	const normalizedEvent = eventDetailRaw ? normalizeFxsEvent(eventDetailRaw, lang) : null;
	const unit = normalizedEvent?.unit ?? "";
	const rawHistory =
		historyRes.status === "fulfilled" && Array.isArray(historyRes.value)
			? historyRes.value
			: [];

	const history: CalendarHistoryPoint[] = rawHistory
		.filter((point) => point.dateUtc && (point.actual !== null || point.consensus !== null))
		.map((point): CalendarHistoryPoint => {
			const dateUtc = point.dateUtc ?? "";
			const ts = Date.parse(dateUtc);
			return {
				id: point.id ?? `${eventId}-${dateUtc}`,
				dateUtc,
				timestamp: Number.isFinite(ts) ? ts : 0,
				actual: typeof point.actual === "number" ? point.actual : null,
				forecast: typeof point.consensus === "number" ? point.consensus : null,
				previous: typeof point.previous === "number" ? point.previous : null,
				displayActual: formatNumericValue(point.actual, unit),
				displayForecast: formatNumericValue(point.consensus, unit),
				displayPrevious: formatNumericValue(point.previous, unit),
				unit,
				period: formatPeriod(
					point.periodDateUtc ?? point.dateUtc,
					eventDetailRaw?.periodType,
					lang,
				),
			};
		})
		.filter((p) => p.timestamp > 0)
		.sort((a, b) => a.timestamp - b.timestamp)
		.slice(-60);

	return {
		adapter: "fxsstatic",
		fallbackUsed: false,
		data: {
			event: normalizedEvent,
			description: normalizedEvent?.description ?? "",
			source: normalizedEvent?.source ?? "",
			unit,
			history,
		},
	};
}
