import { logError } from "./http.ts";
import type { NewsArticleItem, SentimentLabel } from "../types.ts";

export interface AiNewsEnrichment {
	id: string;
	sentiment: SentimentLabel;
	sentimentScore: number;
	tagCodes: string[];
	aiImpact: string;
}

interface RawAiItem {
	id?: string;
	sentiment?: string;
	score?: number;
	tagCodes?: string[];
	impactNote?: string;
	impact?: string;
	summary?: string;
}

function extractTextFromAiOutput(output: unknown): string {
	if (typeof output === "string") return output;
	if (output && typeof output === "object") {
		const record = output as Record<string, unknown>;
		if (typeof record.response === "string") return record.response;
		if (Array.isArray(record.choices) && record.choices.length > 0) {
			const first = record.choices[0] as { message?: { content?: string } };
			if (typeof first?.message?.content === "string") return first.message.content;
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
		results.push({
			id: entry.id.trim(),
			sentiment,
			sentimentScore,
			tagCodes,
			aiImpact,
		});
	}
	return results;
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
		'"tagCodes":["<upper tickers like EURUSD,GBPUSD,USDJPY,DXY,XAUUSD,USOIL,BTCUSD,ETHUSD,US500,USTEC,NVDA,AAPL,TSLA,FED,ECB,BOE,BOJ,SEC,BEA>"],' +
		`"impactNote":"<one concise ${zh ? "Simplified Chinese" : "English"} sentence explaining market impact, <= 45 chars>"}.`;

	try {
		const rawOutput = await ai.run(model as Parameters<Ai["run"]>[0], {
			messages: [
				{ role: "system", content: systemPrompt },
				{ role: "user", content: JSON.stringify(compactInput) },
			],
			max_tokens: 1200,
			temperature: 0.1,
		});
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
