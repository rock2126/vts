import type { ApiErrorEnvelope, ApiSuccessEnvelope, AggregatorMeta } from "../types.ts";

const MAX_RESPONSE_BYTES = 10 * 1024 * 1024; // 10 MiB hard ceiling

export const DEFAULT_USER_AGENT =
	"Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";

export function parsePositiveInt(
	raw: string | undefined,
	fallback: number,
	min: number,
	max: number,
): number {
	if (!raw) return fallback;
	const parsed = Number.parseInt(raw, 10);
	if (!Number.isFinite(parsed)) return fallback;
	return Math.max(min, Math.min(max, parsed));
}

async function constantTimeEquals(expected: string, candidate: string): Promise<boolean> {
	const encoder = new TextEncoder();
	const [expectedDigest, candidateDigest] = await Promise.all([
		crypto.subtle.digest("SHA-256", encoder.encode(expected)),
		crypto.subtle.digest("SHA-256", encoder.encode(candidate)),
	]);
	const a = new Uint8Array(expectedDigest);
	const b = new Uint8Array(candidateDigest);
	if (a.length !== b.length) return false;
	let diff = 0;
	for (let i = 0; i < a.length; i += 1) {
		diff |= a[i] ^ b[i];
	}
	return diff === 0;
}

export function extractCfRay(request: Request): string | null {
	return request.headers.get("cf-ray")?.trim() || null;
}

export async function verifyBearerOrHeaderToken(
	request: Request,
	expectedToken: string,
): Promise<boolean> {
	const trimmedExpected = expectedToken.trim();
	if (!trimmedExpected) {
		return true;
	}
	const headerToken = request.headers.get("X-Aggregator-Token")?.trim();
	const authHeader = request.headers.get("Authorization")?.trim();
	const bearerToken =
		authHeader && authHeader.toLowerCase().startsWith("bearer ")
			? authHeader.slice(7).trim()
			: undefined;
	const candidate = headerToken || bearerToken || "";
	if (!candidate) return false;
	return constantTimeEquals(trimmedExpected, candidate);
}

export async function verifyAdminToken(
	request: Request,
	expectedAdminToken: string | undefined,
): Promise<boolean> {
	const trimmedExpected = (expectedAdminToken ?? "").trim();
	if (!trimmedExpected) {
		return true;
	}
	const candidate = request.headers.get("X-Insights-Admin-Token")?.trim() || "";
	if (!candidate) return false;
	return constantTimeEquals(trimmedExpected, candidate);
}

export async function fetchBoundedText(
	url: string,
	options: {
		method?: "GET" | "POST";
		headers?: Record<string, string>;
		body?: string;
		timeoutMs: number;
		maxBytes?: number;
	},
): Promise<string> {
	const maxBytes = options.maxBytes ?? MAX_RESPONSE_BYTES;
	const response = await fetch(url, {
		method: options.method ?? "GET",
		headers: {
			"User-Agent": DEFAULT_USER_AGENT,
			Accept: "application/json, text/plain, */*",
			...options.headers,
		},
		body: options.body,
		redirect: "follow",
		signal: AbortSignal.timeout(options.timeoutMs),
	});

	if (!response.ok) {
		throw new Error(`Upstream ${url} returned HTTP ${response.status}`);
	}

	const contentLength = response.headers.get("content-length");
	if (contentLength && Number.parseInt(contentLength, 10) > maxBytes) {
		throw new Error(`Upstream ${url} exceeded response byte limit`);
	}

	const reader = response.body?.getReader();
	if (!reader) {
		return "";
	}
	const chunks: Uint8Array[] = [];
	let total = 0;
	while (true) {
		const { done, value } = await reader.read();
		if (done) break;
		if (value) {
			total += value.byteLength;
			if (total > maxBytes) {
				await reader.cancel("Response limit exceeded");
				throw new Error(`Upstream ${url} exceeded streamed response byte limit`);
			}
			chunks.push(value);
		}
	}
	const merged = new Uint8Array(total);
	let offset = 0;
	for (const chunk of chunks) {
		merged.set(chunk, offset);
		offset += chunk.byteLength;
	}
	return new TextDecoder("utf-8").decode(merged);
}

export async function fetchBoundedJson<T>(
	url: string,
	options: {
		method?: "GET" | "POST";
		headers?: Record<string, string>;
		body?: string;
		timeoutMs: number;
		maxBytes?: number;
	},
): Promise<T> {
	const text = await fetchBoundedText(url, options);
	return JSON.parse(text) as T;
}

export function jsonSuccess<T>(data: T, meta: AggregatorMeta, cacheTtlSeconds: number): Response {
	const body: ApiSuccessEnvelope<T> = {
		code: 0,
		msg: "success",
		data,
		meta,
	};
	return new Response(JSON.stringify(body), {
		status: 200,
		headers: {
			"Content-Type": "application/json; charset=utf-8",
			"Cache-Control": `public, max-age=${cacheTtlSeconds}, s-maxage=${cacheTtlSeconds}`,
			"X-Request-Id": meta.requestId,
			"X-Selected-Adapter": meta.selectedAdapter,
			"Access-Control-Allow-Origin": "*",
			"Access-Control-Allow-Methods": "GET, OPTIONS",
			"Access-Control-Allow-Headers":
				"Content-Type, Authorization, X-Aggregator-Token, X-Request-Id",
		},
	});
}

export function jsonError(
	status: number,
	errorCode: string,
	msg: string,
	requestId: string,
	cfRay?: string | null,
): Response {
	const timestamp = new Date().toISOString();
	const body: ApiErrorEnvelope = {
		code: status,
		errorCode,
		msg,
		requestId,
		timestamp,
		...(cfRay ? { cfRay } : {}),
	};
	const headers: Record<string, string> = {
		"Content-Type": "application/json; charset=utf-8",
		"Cache-Control": "no-store",
		"X-Request-Id": requestId,
		"Access-Control-Allow-Origin": "*",
	};
	if (cfRay) {
		headers["X-CF-Ray"] = cfRay;
	}
	return new Response(JSON.stringify(body), {
		status,
		headers,
	});
}

export function stripHtml(input: string | null | undefined): string {
	if (!input) return "";
	return input
		.replace(/<br\s*\/?>/gi, "\n")
		.replace(/<\/p>/gi, "\n\n")
		.replace(/<[^>]+>/g, "")
		.replace(/&nbsp;/gi, " ")
		.replace(/&amp;/gi, "&")
		.replace(/&lt;/gi, "<")
		.replace(/&gt;/gi, ">")
		.replace(/&quot;/gi, '"')
		.replace(/&#39;/gi, "'")
		.replace(/\n{3,}/g, "\n\n")
		.trim();
}

export function toBase64Url(value: string): string {
	const bytes = new TextEncoder().encode(value);
	let binary = "";
	for (const byte of bytes) {
		binary += String.fromCharCode(byte);
	}
	return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/g, "");
}

export function fromBase64Url(encoded: string): string | null {
	try {
		const padded =
			encoded.replace(/-/g, "+").replace(/_/g, "/") + "===".slice((encoded.length + 3) % 4);
		const binary = atob(padded);
		const bytes = new Uint8Array(binary.length);
		for (let i = 0; i < binary.length; i += 1) {
			bytes[i] = binary.charCodeAt(i);
		}
		return new TextDecoder("utf-8").decode(bytes);
	} catch {
		return null;
	}
}

export function logInfo(event: string, fields: Record<string, unknown>): void {
	console.log(
		JSON.stringify({ level: "info", event, timestamp: new Date().toISOString(), ...fields }),
	);
}

export function logError(event: string, fields: Record<string, unknown>): void {
	console.error(
		JSON.stringify({ level: "error", event, timestamp: new Date().toISOString(), ...fields }),
	);
}
