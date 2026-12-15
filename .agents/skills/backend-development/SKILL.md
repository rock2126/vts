---
name: backend-development
description: Implement or review VTS Java BladeX backend work across controllers, services, MyBatis, Feign, MQ, transactions, and tests.
---

# VTS backend development

Use this skill for Java changes in `blade-service`, `trade-service`, shared APIs, framework modules, or quote adapters.

1. Identify the module, package, service entry point, local instructions, and build target.
2. Read a nearby implementation and the affected entity, DTO, VO, Mapper, XML, client, configuration, and tests.
3. Trace the actual request or event path. Keep controllers thin, services responsible for business rules, and complex SQL in Mapper XML.
4. Preserve `R<T>`, auth, tenant/data scope, audit fields, soft delete, `BigDecimal`, large-ID handling, error codes, transaction rollback, idempotency, and locking.
5. Use `#{}` for values and controlled identifiers only for `${}`. Avoid N+1 queries and unbounded lists.
6. Add focused tests for new behavior and failure paths. Run the smallest relevant Make target or Maven test.
7. Inspect `git diff --check` and report validation.

Never expose secrets or customer data. Do not modify unrelated code or commit without an explicit request.
