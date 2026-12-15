---
name: security-review
description: Review VTS changes for authentication, authorization, tenant boundaries, secrets, injection, sensitive data, and abuse paths.
---

# VTS security review

Review the actual code, tests, configuration, and operational boundary. Report only actionable findings with severity, absolute file link and line, impact, evidence, and a concrete fix or test. Do not edit files or claim controls that were not verified.

## Review order

1. Check authentication, authorization, tenant/data scope, object ownership, and privileged operations.
2. Check secret exposure, unsafe logs, error leakage, tracked environment files, MCP configuration, CI secrets, and deployment inputs.
3. Check input validation, SQL/XML injection, unsafe URL or file handling, SSRF, path traversal, and browser or mobile token storage.
4. Check money and large-ID precision, replay/idempotency, rate limits, race conditions, transactions, locks, retries, and rollback.
5. Check WebSocket authentication and cleanup, MQ delivery and duplicate handling, exports, deep links, and third-party integrations.
6. Check that tests and runtime evidence cover the abuse path and that the proposed fix is enforced by code, type, lint, test, or CI where practical.

## Agent and MCP boundary

Treat local agent configuration as security-sensitive code. Production MCP servers must be read-only by default, use least-privilege identities, keep credentials outside tracked files and shared prompts, and require human approval for writes, deployments, destructive commands, and external side effects. Never enable unattended approval for a financial workspace with network access.

If a credential appears in a local configuration, do not print it or copy it into the repository. Recommend immediate rotation and migration to environment injection, a system keychain, or a local wrapper that emits credentials only to the child process.
