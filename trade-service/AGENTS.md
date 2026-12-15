# Trading service guidance

Use Java 17 and the `org.trade.*` package conventions. Read the target service's API/client, service, Mapper, entity, Feign/MQ, configuration, and tests before editing. Preserve account ownership, monetary precision, state transitions, idempotency, locks, transactions, and tenant behavior. Use `make trade-<service>` for focused validation and `make trade-services` for cross-service changes.
