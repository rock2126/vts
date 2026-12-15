# VTS project instructions

VTS is a financial trading platform monorepo. It contains Java 17 BladeX services, UmiJS web apps, Flutter, TradingView, a Cloudflare Worker, Python and Node tests, and Docker Compose operations.

## Default workflow

1. Read the nearest `AGENTS.md`, `.github/copilot-instructions.md`, matching `.github/instructions/*.instructions.md`, and the relevant README or build file.
2. For non-trivial work, restate the goal, scope, constraints, and completion evidence before editing. Resolve only consequential ambiguity.
3. Inspect the real implementation, data shapes, callers, tests, and configuration. Prefer the smallest root-cause change.
4. Verify with deterministic checks and, when relevant, runtime or user-visible evidence. Never claim a check ran when it did not.
5. If the same correction repeats, promote it into a type, lint, test, hook, or skill instead of adding another reminder.

## Safety

Use macOS `zsh`. Prefer `pnpm` for Node and the repository `Makefile` for Java. Never expose or commit credentials, tokens, private keys, production values, or customer data. Do not force-push, reset shared history, delete data, tear down environments, deploy, or rotate credentials without explicit instruction.

Treat auth, tenant scope, accounts, money movement, KYC, copy trading, market data, WebSockets, MQ, and deployment as high-impact. Check authorization, ownership, precision, transactions, idempotency, locking, retries, errors, sensitive logging, and rollback.

## Enforcement map

| Rule | Primary enforcement |
| --- | --- |
| Java/API contracts | `.github/instructions/java.instructions.md`, backend skill, focused `make` target |
| Web contracts | `.github/instructions/web.instructions.md`, web skill, package lint/typecheck |
| Flutter contracts | `.github/instructions/flutter.instructions.md`, Flutter skill, analyze/tests |
| Worker/ops/test safety | `.github/instructions/tests-and-ops.instructions.md`, operations/testing skills |
| Destructive shell commands | `.github/hooks/safety-checks.json` and zsh script |
| Changed behavior | focused tests, `verify-change` skill, independent review |

## Validation

Use the smallest applicable check first. Common commands are `make <target>`, `make test`, `make test-integration`, `pnpm run lint`, `pnpm run check`, `flutter analyze`, `flutter test`, `pytest tests/unit -v`, focused Node tests, and `git diff --check`.

## Git

Do not commit or push unless requested. Before a requested commit, inspect status, staged files, the diff, whitespace, secrets, and generated artifacts. Use a conventional message and include the Copilot co-author trailer.

## Agent and MCP security

Treat `~/.codex/config.toml`, `~/.gemini/`, MCP launchers, and local keychain lookups as security-sensitive configuration. Never commit or paste their contents into project files. Keep production MCP identities read-only and least-privileged. Require human approval for writes, deployments, credential changes, destructive commands, and external side effects. Do not run a financial workspace with unattended approval and network access. Rotate any credential that appears in a config, log, prompt, or transcript.

## Shared customizations

VS Code uses `.github/`. Codex and Antigravity use `AGENTS.md`, `GEMINI.md`, and `.agents/skills/`. Keep shared skills concise, progressive, and synchronized. Validate them with `python3 .github/scripts/validate-agent-config.py`.
