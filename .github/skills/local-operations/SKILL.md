---
name: local-operations
description: Diagnose and operate VTS Docker Compose, Nacos, dependencies, images, CI, and deployment configuration safely.
---

# VTS local operations

Use this skill for local Docker Compose, Nacos, service startup, image, CI, and deployment configuration work.

Read the selected Compose file, environment template, Makefile target, Dockerfile, workflow, and service configuration first. Use macOS `zsh` and start with safe checks.

```zsh
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml ps
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml logs --tail=100 <service>
curl -fsS http://localhost:8848/nacos/actuator/health
```

Check dependency readiness, Nacos registration, image tags, recent logs, and configuration identifiers. Never print environment-file values or credentials.

Require explicit instruction before Compose teardown, database changes, image pruning, force push, deployment, or credential rotation. Prefer reversible diagnostics or a targeted service restart. Use Makefile targets for builds and image operations.
