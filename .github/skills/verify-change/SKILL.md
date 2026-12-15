---
name: verify-change
description: Prove a VTS change with layered deterministic, runtime, and independent evidence before reporting completion.
---

# VTS verification

Use this skill after implementation or when reviewing a claimed fix.

1. **Launch**. Identify the owning app, service, command, environment, and required dependencies.
2. **Doctor**. Confirm the relevant SDKs, package state, configuration identifiers, service health, and test prerequisites without printing secrets.
3. **Drive**. Run the smallest focused formatter, typecheck, lint, unit test, integration test, or build that covers the changed behavior.
4. **Observe**. When applicable, exercise the actual API, UI, Flutter flow, WebSocket, worker, or Compose service and capture the relevant result.
5. **Compare**. Check the observed result against the original goal, edge cases, permissions, money/ID precision, error behavior, and rollback or cleanup expectations.
6. **Review**. For high-impact or cross-layer changes, perform an independent read-only review of the diff and tests.
7. **Clean up**. Stop temporary services, remove scratch output, and leave generated files owned by their generator.

Report each check as passed, failed, skipped, or unavailable with the exact command or evidence. Do not replace runtime proof with a build claim. Do not mark a task complete while a change-induced failure remains unresolved.
