# VTS Insights Worker

Self-hosted Cloudflare Worker aggregator providing **Economic Calendar**, **Market News**, and **Trading Signals** for `trade-service/trade-market`, backed by **Cloudflare D1**, **5-minute Cron Triggers**, and **Cloudflare Workers AI**.

Live custom domain: `https://insights.vtstrade.com`

## Endpoints

- `GET /health`
- `GET /api/v1/status` — D1 table counts, AI-enriched count, and recent ingest runs
- `POST /api/v1/ingest/run` — Manual trigger for the same ingest + AI enrichment pipeline used by Cron
- `GET /api/v1/calendar/events?from=<ISO>&to=<ISO>&lang=zh-CN`
- `GET /api/v1/calendar/events/:eventId/detail?eventDateId=<id>&lang=zh-CN`
- `GET /api/v1/calendar/revisions?limit=30` — Historical economic calendar actual/consensus/previous revision log
- `GET /api/v1/news/articles?lang=zh-CN&q=<keyword>&tier=official|wire|market&sentiment=bullish|bearish|neutral`
- `GET /api/v1/news/articles/:id?lang=zh-CN`
- `GET /api/v1/signals?category=forex|crypto|stocks|indices|commodities|all&lang=zh-CN`

## Upstream Sources & Enrichment

- **Economic Calendar**: `fxsstatic` (primary, localized + multi-year history) -> `tradingview-calendar` -> `forexfactory` (3-layer fallback), persisted in D1 with revision tracking (`calendar_revisions`).
- **Market News**:
  - **Tier-1 Official Central Bank & Macro RSS**: Federal Reserve, ECB, Bank of England (BoE), Bank of Japan (BoJ), U.S. SEC, U.S. BEA, BIS.
  - **Wire & Market Feeds**: WallstreetCN (articles & 7×24 lives), TradingView / Reuters wire, CNBC, MarketWatch, FXStreet RSS.
  - Deduplicated by canonical URL and bilingual title similarity, preserving the highest trust tier.
  - **NLP & Workers AI**: Instant bilingual rule-based sentiment/symbol tagging on ingest, upgraded in batches during the 5-minute Cron via Cloudflare Workers AI (`@cf/meta/llama-3.3-70b-instruct-fp8-fast`).
- **Trading Signals**: `tradingview-scanner` 4-timeframe consensus (`30m / 1h / 4h / 1D`), classic pivots, S1/S2/R1/R2, and directional targets across 29 instruments in 5 asset classes.

## Local Development

```bash
pnpm install
pnpm run dev      # listens on http://0.0.0.0:8787
pnpm run check    # cf workers types + lint + typecheck + format check
pnpm run test     # Vitest inside Cloudflare Workers runtime
pnpm run build    # production Worker bundle
```

## Deploy to Cloudflare

```bash
npx cf auth login
pnpm run deploy
```

## Feature Flags (Cloudflare Flagship)

Bound via `env.FLAGS` (`cloudflare.config.ts`, app `vts-insights-worker`, ID `511ec62f-07eb-49a4-bee9-590bd3eb9a67`).

- `ai-enrichment-enabled` (boolean kill switch): toggle Workers AI news enrichment without redeploying
- `ai-enrichment-model` (string): switch Workers AI model dynamically
- `ai-enrichment-batch-size` (number, 1–20): control per-locale AI batch size per Cron run
- `calendar-primary-fxsstatic` (boolean kill switch): route calendar directly to fallback adapters when disabled
- `fxstreet-rss-cron-enabled` (boolean kill switch): mute FXStreet RSS during Cron runs
- `disabled-news-adapters` (object `{ "adapters": string[] }`): circuit-breaker list of news adapters to skip

Inspect live evaluated values via `GET /api/v1/status` (`data.flags`). Seed local dev flags into `.cloudflare/state`:

```bash
npx wrangler flagship flags pull 511ec62f-07eb-49a4-bee9-590bd3eb9a67 --persist-to .cloudflare/state
```

Configure `trade-market` (default `base-url` is already `https://insights.vtstrade.com`):

```bash
INSIGHTS_WORKER_BASE_URL=https://insights.vtstrade.com
INSIGHTS_WORKER_API_TOKEN=<optional-token>
```
