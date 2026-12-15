---
name: write-mybatis-query
description: Add or review a VTS MyBatis Plus query with safe SQL, pagination, tenant rules, and focused validation.
argument-hint: service, entity or table, query behavior, filters, ordering, and result shape
agent: VTS Implementer
---

Implement the requested data-layer change after reading the entity, Mapper, XML namespace, service, schema or migration, neighboring queries, and tests.

Use lambda wrappers for simple CRUD. Use Mapper XML for complex joins, projections, aggregation, or pagination. Parameterize user values with `#{}`. Use `${}` only for controlled identifiers. Preserve tenant and soft-delete semantics, deterministic ordering, bounded pagination, indexes, money precision, and large-ID handling.

Add focused tests for filters, empty or null inputs, authorization scope, ordering, and duplicate or state-sensitive behavior. Run the smallest relevant module test or build and report exact results. Do not commit or push.
