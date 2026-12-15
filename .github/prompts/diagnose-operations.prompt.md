---
name: diagnose-operations
description: Diagnose a VTS Docker Compose, Nacos, dependency, image, or CI problem with safe zsh checks.
argument-hint: service or workflow, environment, and observed error
agent: VTS Operations
---

Diagnose the named VTS service or workflow.

Read the relevant Compose file, selected environment template, Makefile target, Dockerfile, workflow, and service configuration. Use safe zsh checks for status, health, logs, dependencies, registration, configuration identifiers, and image versions. Redact secrets.

Do not teardown environments, mutate databases, prune images, deploy, or rotate credentials without explicit instruction. Return evidence, likely root cause, safe next steps, and unavailable checks.
