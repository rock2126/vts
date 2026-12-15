---
name: review-code
description: Review a VTS change for actionable correctness, security, data integrity, and missing tests.
argument-hint: optional files, diff, subsystem, or review focus
agent: VTS Reviewer
---

Review the supplied VTS code or current diff. Read related tests, callers, configuration, and analogous code.

Prioritize authentication and tenant boundaries, secrets, SQL safety, money and large-ID precision, state transitions, transactions, idempotency, races, API compatibility, lifecycle cleanup, and missing regression tests. Apply the conventions of the actual Java, web, Flutter, worker, or Python subsystem.

Return only actionable findings. For each include severity, absolute file link with line number, impact, evidence, and a concrete fix or test. State what was not verified. Do not edit or run commands.
