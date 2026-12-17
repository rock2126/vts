import { bindings, defineConfig, triggers } from "cf/config";
import * as entrypoint from "./src/index.ts" with { type: "cf-worker" };

export default defineConfig({
	worker: {
		name: "vts-insights-worker",
		compatibilityDate: "2026-12-08",
		compatibilityFlags: ["nodejs_compat"],
		domains: ["insights.vtstrade.com"],
		triggers: [triggers.scheduled({ schedule: "*/5 * * * *" })],
		observability: {
			enabled: true,
			logs: {
				enabled: true,
				headSamplingRate: 1,
			},
			traces: {
				enabled: true,
				headSamplingRate: 0.1,
			},
		},
		entrypoint,
		env: {
			DB: bindings.d1({
				id: "b1581d5b-2770-453b-a507-41053a8c804d",
				name: "vts-insights-db",
			}),
			AI: bindings.ai(),
			FLAGS: bindings.flagship({
				id: "511ec62f-07eb-49a4-bee9-590bd3eb9a67",
			}),
			AI_MODEL: bindings.text("@cf/meta/llama-3.3-70b-instruct-fp8-fast"),
			CACHE_TTL_CALENDAR_SECONDS: bindings.text("60"),
			CACHE_TTL_CALENDAR_DETAIL_SECONDS: bindings.text("300"),
			CACHE_TTL_NEWS_SECONDS: bindings.text("60"),
			CACHE_TTL_NEWS_DETAIL_SECONDS: bindings.text("300"),
			CACHE_TTL_SIGNALS_SECONDS: bindings.text("120"),
			UPSTREAM_TIMEOUT_MS: bindings.text("12000"),
			API_TOKEN: bindings.text(""),
		},
	},
});
