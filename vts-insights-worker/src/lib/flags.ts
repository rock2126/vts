import { logError } from "./http.ts";

export const DEFAULT_AI_MODEL = "@cf/meta/llama-3.3-70b-instruct-fp8-fast";

export const FLAG_KEYS = {
	AI_ENRICHMENT_ENABLED: "ai-enrichment-enabled",
	AI_ENRICHMENT_MODEL: "ai-enrichment-model",
	AI_ENRICHMENT_BATCH_SIZE: "ai-enrichment-batch-size",
	CALENDAR_PRIMARY_FXSSTATIC: "calendar-primary-fxsstatic",
	FXSTREET_RSS_CRON_ENABLED: "fxstreet-rss-cron-enabled",
	DISABLED_NEWS_ADAPTERS: "disabled-news-adapters",
} as const;

export interface DisabledNewsAdaptersPayload {
	adapters?: string[];
}

export interface FlagshipLike {
	getBooleanDetails(
		flagKey: string,
		defaultValue: boolean,
		context?: FlagshipEvaluationContext,
	): Promise<FlagshipEvaluationDetails<boolean>>;
	getStringDetails(
		flagKey: string,
		defaultValue: string,
		context?: FlagshipEvaluationContext,
	): Promise<FlagshipEvaluationDetails<string>>;
	getNumberDetails(
		flagKey: string,
		defaultValue: number,
		context?: FlagshipEvaluationContext,
	): Promise<FlagshipEvaluationDetails<number>>;
	getObjectDetails<T extends object>(
		flagKey: string,
		defaultValue: T,
		context?: FlagshipEvaluationContext,
	): Promise<FlagshipEvaluationDetails<T>>;
}

export interface FlagStatusEntry<T = unknown> {
	value: T;
	variant?: string;
	reason?: string;
	errorCode?: string;
}

export interface ResolvedIngestFlags {
	aiEnrichmentEnabled: boolean;
	aiEnrichmentModel: string;
	aiEnrichmentBatchSize: number;
	calendarPrimaryFxsstatic: boolean;
	fxstreetRssCronEnabled: boolean;
	disabledNewsAdapters: ReadonlySet<string>;
}

function clampBatchSize(raw: number, fallback: number): number {
	if (!Number.isFinite(raw)) return fallback;
	return Math.max(1, Math.min(20, Math.round(raw)));
}

function normalizeDisabledAdapters(
	payload: DisabledNewsAdaptersPayload | null | undefined,
): string[] {
	if (!payload || !Array.isArray(payload.adapters)) return [];
	return Array.from(
		new Set(
			payload.adapters
				.filter((item): item is string => typeof item === "string")
				.map((item) => item.trim().toLowerCase())
				.filter(Boolean),
		),
	);
}

async function safeBooleanDetails(
	flags: FlagshipLike | undefined,
	flagKey: string,
	defaultValue: boolean,
	context?: FlagshipEvaluationContext,
): Promise<FlagshipEvaluationDetails<boolean>> {
	if (!flags) {
		return { flagKey, value: defaultValue, reason: "DEFAULT" };
	}
	try {
		return await flags.getBooleanDetails(flagKey, defaultValue, context);
	} catch (err) {
		logError("flagship_eval_failed", {
			flagKey,
			error: err instanceof Error ? err.message : String(err),
		});
		return { flagKey, value: defaultValue, reason: "ERROR", errorCode: "RUNTIME_ERROR" };
	}
}

async function safeStringDetails(
	flags: FlagshipLike | undefined,
	flagKey: string,
	defaultValue: string,
	context?: FlagshipEvaluationContext,
): Promise<FlagshipEvaluationDetails<string>> {
	if (!flags) {
		return { flagKey, value: defaultValue, reason: "DEFAULT" };
	}
	try {
		return await flags.getStringDetails(flagKey, defaultValue, context);
	} catch (err) {
		logError("flagship_eval_failed", {
			flagKey,
			error: err instanceof Error ? err.message : String(err),
		});
		return { flagKey, value: defaultValue, reason: "ERROR", errorCode: "RUNTIME_ERROR" };
	}
}

async function safeNumberDetails(
	flags: FlagshipLike | undefined,
	flagKey: string,
	defaultValue: number,
	context?: FlagshipEvaluationContext,
): Promise<FlagshipEvaluationDetails<number>> {
	if (!flags) {
		return { flagKey, value: defaultValue, reason: "DEFAULT" };
	}
	try {
		return await flags.getNumberDetails(flagKey, defaultValue, context);
	} catch (err) {
		logError("flagship_eval_failed", {
			flagKey,
			error: err instanceof Error ? err.message : String(err),
		});
		return { flagKey, value: defaultValue, reason: "ERROR", errorCode: "RUNTIME_ERROR" };
	}
}

async function safeObjectDetails<T extends object>(
	flags: FlagshipLike | undefined,
	flagKey: string,
	defaultValue: T,
	context?: FlagshipEvaluationContext,
): Promise<FlagshipEvaluationDetails<T>> {
	if (!flags) {
		return { flagKey, value: defaultValue, reason: "DEFAULT" };
	}
	try {
		return await flags.getObjectDetails<T>(flagKey, defaultValue, context);
	} catch (err) {
		logError("flagship_eval_failed", {
			flagKey,
			error: err instanceof Error ? err.message : String(err),
		});
		return { flagKey, value: defaultValue, reason: "ERROR", errorCode: "RUNTIME_ERROR" };
	}
}

export function buildRequestFlagContext(
	request: Request,
	pathname: string,
	lang: string,
): FlagshipEvaluationContext {
	const tenantId = request.headers.get("X-Tenant-Id")?.trim();
	const clientId = request.headers.get("X-Client-Id")?.trim();
	const targetingKey = tenantId || clientId || lang;
	const context: FlagshipEvaluationContext = {
		targetingKey,
		lang,
		path: pathname,
		service: "vts-insights-worker",
	};
	if (tenantId) context.tenantId = tenantId;
	return context;
}

export async function resolveIngestFlags(
	flags: FlagshipLike | undefined,
	fallbackAiModel: string | undefined,
	context: FlagshipEvaluationContext,
): Promise<ResolvedIngestFlags> {
	const defaultModel = fallbackAiModel?.trim() || DEFAULT_AI_MODEL;
	const [aiEnabled, aiModel, aiBatchSize, calPrimary, fxsRssCron, disabledAdapters] =
		await Promise.all([
			safeBooleanDetails(flags, FLAG_KEYS.AI_ENRICHMENT_ENABLED, true, context),
			safeStringDetails(flags, FLAG_KEYS.AI_ENRICHMENT_MODEL, defaultModel, context),
			safeNumberDetails(flags, FLAG_KEYS.AI_ENRICHMENT_BATCH_SIZE, 10, context),
			safeBooleanDetails(flags, FLAG_KEYS.CALENDAR_PRIMARY_FXSSTATIC, true, context),
			safeBooleanDetails(flags, FLAG_KEYS.FXSTREET_RSS_CRON_ENABLED, true, context),
			safeObjectDetails<DisabledNewsAdaptersPayload>(
				flags,
				FLAG_KEYS.DISABLED_NEWS_ADAPTERS,
				{ adapters: [] },
				context,
			),
		]);

	return {
		aiEnrichmentEnabled: aiEnabled.value,
		aiEnrichmentModel: aiModel.value.trim() || defaultModel,
		aiEnrichmentBatchSize: clampBatchSize(aiBatchSize.value, 10),
		calendarPrimaryFxsstatic: calPrimary.value,
		fxstreetRssCronEnabled: fxsRssCron.value,
		disabledNewsAdapters: new Set(normalizeDisabledAdapters(disabledAdapters.value)),
	};
}

export async function resolveCalendarPrimaryFlag(
	flags: FlagshipLike | undefined,
	context: FlagshipEvaluationContext,
): Promise<boolean> {
	const res = await safeBooleanDetails(
		flags,
		FLAG_KEYS.CALENDAR_PRIMARY_FXSSTATIC,
		true,
		context,
	);
	return res.value;
}

export async function resolveDisabledNewsAdaptersFlag(
	flags: FlagshipLike | undefined,
	context: FlagshipEvaluationContext,
): Promise<ReadonlySet<string>> {
	const res = await safeObjectDetails<DisabledNewsAdaptersPayload>(
		flags,
		FLAG_KEYS.DISABLED_NEWS_ADAPTERS,
		{ adapters: [] },
		context,
	);
	return new Set(normalizeDisabledAdapters(res.value));
}

function toStatusEntry<T>(details: FlagshipEvaluationDetails<T>): FlagStatusEntry<T> {
	const entry: FlagStatusEntry<T> = { value: details.value };
	if (details.variant) entry.variant = details.variant;
	if (details.reason) entry.reason = details.reason;
	if (details.errorCode) entry.errorCode = details.errorCode;
	return entry;
}

export async function evaluateFlagsSnapshot(
	flags: FlagshipLike | undefined,
	fallbackAiModel: string | undefined,
	context: FlagshipEvaluationContext,
): Promise<Record<string, FlagStatusEntry>> {
	const defaultModel = fallbackAiModel?.trim() || DEFAULT_AI_MODEL;
	const [aiEnabled, aiModel, aiBatchSize, calPrimary, fxsRssCron, disabledAdapters] =
		await Promise.all([
			safeBooleanDetails(flags, FLAG_KEYS.AI_ENRICHMENT_ENABLED, true, context),
			safeStringDetails(flags, FLAG_KEYS.AI_ENRICHMENT_MODEL, defaultModel, context),
			safeNumberDetails(flags, FLAG_KEYS.AI_ENRICHMENT_BATCH_SIZE, 10, context),
			safeBooleanDetails(flags, FLAG_KEYS.CALENDAR_PRIMARY_FXSSTATIC, true, context),
			safeBooleanDetails(flags, FLAG_KEYS.FXSTREET_RSS_CRON_ENABLED, true, context),
			safeObjectDetails<DisabledNewsAdaptersPayload>(
				flags,
				FLAG_KEYS.DISABLED_NEWS_ADAPTERS,
				{ adapters: [] },
				context,
			),
		]);

	return {
		[FLAG_KEYS.AI_ENRICHMENT_ENABLED]: toStatusEntry(aiEnabled),
		[FLAG_KEYS.AI_ENRICHMENT_MODEL]: toStatusEntry({
			...aiModel,
			value: aiModel.value.trim() || defaultModel,
		}),
		[FLAG_KEYS.AI_ENRICHMENT_BATCH_SIZE]: toStatusEntry({
			...aiBatchSize,
			value: clampBatchSize(aiBatchSize.value, 10),
		}),
		[FLAG_KEYS.CALENDAR_PRIMARY_FXSSTATIC]: toStatusEntry(calPrimary),
		[FLAG_KEYS.FXSTREET_RSS_CRON_ENABLED]: toStatusEntry(fxsRssCron),
		[FLAG_KEYS.DISABLED_NEWS_ADAPTERS]: toStatusEntry({
			...disabledAdapters,
			value: normalizeDisabledAdapters(disabledAdapters.value),
		}),
	};
}
