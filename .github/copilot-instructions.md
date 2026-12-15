# VTS Copilot instructions

VTS is a financial trading platform monorepo with Java 17 BladeX services, UmiJS React applications, Flutter, TradingView, a Cloudflare Worker, Python and Node tests, and Docker Compose operations.

## Working method

- Read the nearest instructions, real implementation, data shapes, callers, tests, configuration, and build scripts before editing.
- For non-trivial or ambiguous work, restate the goal, scope, constraints, and observable completion evidence before mutation.
- Prefer the smallest root-cause change. Preserve existing contracts and avoid unrelated cleanup.
- Verify with deterministic checks and runtime or user-visible evidence when relevant. Report exact commands and unverified areas.
- Promote repeated corrections into types, lints, tests, hooks, or skills.
- Use macOS `zsh`, `pnpm` for Node, and Makefile targets for Java. Do not expose secrets, tokens, private keys, production values, or customer data.
- Do not force-push, reset shared history, delete data, tear down environments, deploy, or rotate credentials without explicit instruction.

## High-impact review bar

Check authorization, tenant and object ownership, validation, SQL safety, money and large-ID precision, transaction boundaries, idempotency, locks, retries, error propagation, sensitive logs, pagination, WebSocket cleanup, MQ behavior, and rollback. Treat accounts, payments, KYC, copy trading, market data, auth, and deployment as high-impact.

## Repository map

- Java platform: `bladex-framework/`, `blade-common/`, `blade-service/`, `blade-service-api/` with `org.springblade.*` packages.
- Java trading: `trade-service/`, `trade-service-api/`, `trade-quote-adapter/` with `org.trade.*` packages.
- Web: `vts-client/`, `vts-crm-manager/`, `vts-agent-client` using UmiJS, React, Ant Design, Pro Components, MobX, and `pnpm`.
- Mobile and edge: `vts-app/`, `vts-tradingview/`, `vts-insights-worker/`.
- Tests and operations: `tests/`, `deploy/docker-compose/`, `.github/workflows/`, and `Makefile`.

## Enforcement

Detailed file-scoped rules live in `.github/instructions/`. Reusable workflows live in `.github/skills/`. Review-only and implementation roles live in `.github/agents/`. The zsh safety hook is `.github/hooks/safety-checks.json`.

For non-trivial work, use the `agent-workflow` and `verify-change` skills. Do not claim a build, test, or runtime check passed unless it actually ran.
