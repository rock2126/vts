# Blade service guidance

Use Java 17 and the `org.springblade.*` package conventions. Read the target service's controller, service, Mapper, entity, configuration, and tests before editing. Preserve BladeX `R<T>`, auth, tenant/data scope, audit and soft-delete behavior. Use `make <service>` for focused validation and `make blade-services` for cross-service changes. Keep complex SQL parameterized in Mapper XML.
