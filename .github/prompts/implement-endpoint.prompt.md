---
name: implement-endpoint
description: Add a scoped VTS REST endpoint using the actual module conventions and focused tests.
argument-hint: service, endpoint behavior, HTTP method, inputs, outputs, and authorization rules
agent: VTS Implementer
---

Implement the requested endpoint in the named VTS service.

Inspect the service package, route prefix, analogous controller, DTO/VO, entity, service, Mapper/XML, Feign contracts, configuration, and tests. Determine the real layering from the repository. Preserve `R<T>`, validation, auth, tenant/data scope, pagination, money precision, transactions, idempotency, error codes, and API documentation annotations.

Add focused tests for validation, authorization, success, failure, and duplicate or retry behavior when applicable. Run the narrowest module build or test command. Report changed files and exact validation results. Do not commit or push.
