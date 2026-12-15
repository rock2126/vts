---
name: security-review
description: Review VTS changes for authentication, authorization, tenant boundaries, secrets, injection, sensitive data, and abuse paths.
---

# VTS security review

Review the actual code and tests. Check authentication and authorization, tenant/data scope, object ownership, input validation, SQL/XML injection, unsafe URL or file handling, secret exposure, sensitive logs, error leakage, rate limits, replay/idempotency, and dependency or deployment configuration.

For web and mobile clients, check token storage, deep links, WebSocket auth, exported files, and environment values. For payment, KYC, account, and copy-trading flows, consider replay, race, precision, and auditability.

Report only actionable findings with severity, absolute file link and line, impact, evidence, and fix. Do not edit files or claim controls that were not verified.
