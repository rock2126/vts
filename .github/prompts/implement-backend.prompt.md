---
name: implement-backend
description: Implement a scoped VTS Java backend change with the actual BladeX layering and focused validation.
argument-hint: service, behavior, endpoint or event, and known constraints
agent: VTS Implementer
---

Implement the requested backend change in the named VTS module.

Before editing, inspect the module's package, one analogous endpoint, service, mapper/entity, configuration, tests, and the relevant Makefile target. Follow the actual module structure rather than a generic template. Preserve `R<T>`, auth, tenant/data scope, transactions, idempotency, precision, error codes, Feign/MQ contracts, and soft delete behavior.

Add or update focused tests when the behavior has a test seam. Run the narrowest formatter, test, or `make <target>` validation that covers the change. Finish with changed files, validation results, and limitations. Do not commit or push.
