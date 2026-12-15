---
description: VTS Java and BladeX backend conventions
applyTo: '**/*.java,**/*.xml'
---

# Java backend rules

- Use the real package and module structure. Platform modules normally use `org.springblade.*`. Trading modules normally use `org.trade.*`.
- Read the target service's nearby controller, service, mapper, entity, DTO, VO, configuration, and tests before changing code.
- Preserve BladeX `R<T>`, tenant/data-scope, auth, audit, soft-delete, and exception conventions.
- Keep controllers thin. Put business rules and multi-write transactions in services. Put complex SQL in Mapper XML.
- Use `BigDecimal` for money and preserve large identifiers at JSON boundaries.
- Use `IPage<T>` and the local pagination helper. Keep query filters parameterized with `#{}`.
- Use `FieldStrategy.ALWAYS` when nullable updates must be written. Never add `FieldStrategy.IGNORED`.
- Add transaction rollback rules to multi-write operations. Check idempotency and locking for callbacks and consumers.
- Use `@Tag`, `@Operation`, and `@ApiOperationSupport`. Do not introduce Springfox annotations or `@ApiIgnore`.
- Use `cn.idev.excel.*` for FastExcel code already supported by the repository.
- Never log secrets, tokens, payment credentials, identity documents, bank details, or raw customer payloads.
- For Java type lookup and known-file outlines, use the Java LSP tools before text search when available.
