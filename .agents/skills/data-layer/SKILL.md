---
name: data-layer
description: Design and implement VTS MyBatis Plus, Redis, MQ, transaction, locking, and data-integrity changes.
---

# VTS data layer

Use this skill for Mapper interfaces, Mapper XML, persistence services, caches, message producers or consumers, locks, and database transactions.

1. Inspect the target entity, table or migration, Mapper, XML, service, configuration, and tests.
2. Use MyBatis Plus lambda wrappers for simple CRUD. Use XML for complex joins, projections, aggregation, or vendor-specific SQL.
3. Parameterize values with `#{}`. Use `${}` only for a controlled identifier that cannot come from user input. Keep tenant and soft-delete predicates explicit when the local implementation requires them.
4. Use `BigDecimal` for money, preserve large IDs, avoid N+1 queries, add deterministic ordering, and keep paged queries bounded.
5. Add rollback rules to multi-write operations. Make callbacks and consumers idempotent. Use existing Redis key, TTL, MQ, and lock abstractions.
6. Add focused tests for null updates, permissions, duplicate delivery, state transitions, and rollback paths.
7. Run the smallest module build and tests. Inspect `git diff --check`.

Never log secrets, tokens, bank details, identity documents, or raw customer payloads.
