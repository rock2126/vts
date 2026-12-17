import { logError } from "./http.ts";
import type { NewsArticleItem, SentimentLabel } from "../types.ts";

export const VALID_COVER_VARIANTS = new Set([
	"gold",
	"crypto",
	"rates",
	"macro",
	"forex",
	"tech",
	"equities",
	"speaker",
	"policy",
	"industry",
]);

export interface AiNewsEnrichment {
	id: string;
	sentiment: SentimentLabel;
	sentimentScore: number;
	tagCodes: string[];
	aiImpact: string;
	coverVariant?: string;
}

interface RawAiItem {
	id?: string;
	sentiment?: string;
	score?: number;
	tagCodes?: string[];
	impactNote?: string;
	impact?: string;
	summary?: string;
	coverVariant?: string;
}

export function extractTextFromAiOutput(output: unknown): string {
	if (typeof output === "string") return output;
	if (output && typeof output === "object") {
		const record = output as Record<string, unknown>;
		if (typeof record.response === "string") return record.response;
		if (Array.isArray(record.choices) && record.choices.length > 0) {
			const first = record.choices[0] as { message?: { content?: string } };
			if (typeof first?.message?.content === "string") return first.message.content;
		}
		// OpenAI Responses API shape (used by @cf/openai/gpt-oss-120b and gpt-oss-20b)
		if (Array.isArray(record.output)) {
			const parts: string[] = [];
			for (const entry of record.output) {
				if (!entry || typeof entry !== "object") continue;
				const item = entry as {
					type?: string;
					content?: Array<{ type?: string; text?: string }>;
				};
				if (item.type !== "message" || !Array.isArray(item.content)) continue;
				for (const part of item.content) {
					if (typeof part?.text === "string") {
						parts.push(part.text);
					}
				}
			}
			if (parts.length > 0) return parts.join("\n");
		}
	}
	return "";
}

export function parseAiEnrichmentJson(rawText: string): AiNewsEnrichment[] {
	const cleaned = rawText
		.replace(/^```(?:json)?\s*/i, "")
		.replace(/\s*```$/i, "")
		.trim();
	const startIdx = cleaned.indexOf("[");
	const endIdx = cleaned.lastIndexOf("]");
	if (startIdx < 0 || endIdx <= startIdx) return [];

	const parsed: unknown = JSON.parse(cleaned.slice(startIdx, endIdx + 1));
	if (!Array.isArray(parsed)) return [];

	const results: AiNewsEnrichment[] = [];
	for (const entry of parsed as RawAiItem[]) {
		if (!entry || typeof entry.id !== "string" || !entry.id.trim()) continue;
		const rawSentiment = (entry.sentiment ?? "neutral").toLowerCase();
		const sentiment: SentimentLabel =
			rawSentiment === "bullish" || rawSentiment === "bearish" ? rawSentiment : "neutral";
		const rawScore =
			typeof entry.score === "number" && Number.isFinite(entry.score) ? entry.score : 0;
		const sentimentScore = Number(Math.max(-1, Math.min(1, rawScore)).toFixed(2));
		const tagCodes = Array.isArray(entry.tagCodes)
			? entry.tagCodes
					.filter(
						(c): c is string =>
							typeof c === "string" && /^[A-Za-z0-9]{2,12}$/.test(c.trim()),
					)
					.map((c) => c.trim().toUpperCase())
					.slice(0, 6)
			: [];
		const rawImpact = entry.impactNote ?? entry.impact ?? entry.summary ?? "";
		const aiImpact = typeof rawImpact === "string" ? rawImpact.trim().slice(0, 180) : "";
		const rawCover =
			typeof entry.coverVariant === "string" ? entry.coverVariant.trim().toLowerCase() : "";
		const coverVariant = VALID_COVER_VARIANTS.has(rawCover) ? rawCover : undefined;
		results.push({
			id: entry.id.trim(),
			sentiment,
			sentimentScore,
			tagCodes,
			aiImpact,
			...(coverVariant ? { coverVariant } : {}),
		});
	}
	return results;
}

export function buildAiEnrichmentRequest(
	model: string,
	systemPrompt: string,
	compactInput: unknown[],
): Record<string, unknown> {
	const lower = model.trim().toLowerCase();
	const messages = [
		{ role: "system", content: systemPrompt },
		{ role: "user", content: JSON.stringify(compactInput) },
	];

	// OpenAI gpt-oss models use the Responses API schema (`input` + `reasoning.effort`).
	if (lower.includes("gpt-oss")) {
		return {
			input: messages,
			reasoning: { effort: "low" },
			max_output_tokens: 1600,
		};
	}

	const payload: Record<string, unknown> = {
		messages,
		max_tokens: 1200,
		temperature: 0.1,
	};
	// DeepSeek V4.1 Flash defaults to reasoning_effort="high", which exhausts max_tokens on thinking.
	if (lower.includes("deepseek")) {
		payload.reasoning_effort = "none";
	} else if (
		lower.includes("glm-4.7") ||
		lower.includes("glm-5") ||
		lower.includes("gemma-4") ||
		lower.includes("qwen3")
	) {
		// GLM 4.7/5, Gemma 4, and Qwen 3 disable thinking via chat_template_kwargs.
		payload.chat_template_kwargs = { enable_thinking: false };
	}
	return payload;
}

export async function enrichNewsBatchWithWorkersAi(
	ai: Ai,
	model: string,
	articles: NewsArticleItem[],
	lang: string,
): Promise<AiNewsEnrichment[]> {
	if (articles.length === 0) return [];
	const zh = lang.trim().toLowerCase().startsWith("zh");
	const compactInput = articles.slice(0, 12).map((a) => ({
		id: a.id,
		author: a.author,
		title: a.title.slice(0, 160),
		summary: (a.summary || "").slice(0, 200),
	}));

	const systemPrompt =
		"You are an institutional financial markets NLP classifier. " +
		"For each news item, return a JSON array (ONLY valid JSON, no markdown, no extra text) where each object has: " +
		'{"id":"<same id>","sentiment":"bullish|bearish|neutral","score":<number -1.0 to 1.0>,' +
		'"coverVariant":"gold|crypto|rates|macro|forex|tech|equities|speaker|policy|industry",' +
		'"tagCodes":["<upper tickers like EURUSD,GBPUSD,USDJPY,DXY,XAUUSD,USOIL,BTCUSD,ETHUSD,US500,USTEC,NVDA,AAPL,TSLA,FED,ECB,BOE,BOJ,SEC,BEA>"],' +
		`"impactNote":"<one concise ${zh ? "Simplified Chinese" : "English"} sentence explaining market impact, <= 45 chars>"}.`;

	try {
		const rawOutput = await ai.run(
			model as Parameters<Ai["run"]>[0],
			buildAiEnrichmentRequest(model, systemPrompt, compactInput),
		);
		const text = extractTextFromAiOutput(rawOutput);
		return parseAiEnrichmentJson(text);
	} catch (err) {
		logError("workers_ai_enrichment_failed", {
			model,
			count: compactInput.length,
			error: err instanceof Error ? err.message : String(err),
		});
		return [];
	}
}
