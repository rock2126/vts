---
name: feature-development
description: Add a complete VTS feature or REST endpoint using the existing backend, web, Flutter, worker, and test architecture.
---

# VTS feature development

Use this skill when the request adds a feature, endpoint, screen, API integration, worker behavior, or a cross-layer flow.

1. Identify the owning application, service, user-facing contract, and acceptance behavior.
2. Read the closest instructions, package scripts or Makefile target, analogous implementation, models, request wrapper, route configuration, and tests.
3. Design the smallest compatible change. Do not create a parallel abstraction or assume a generic folder layout.
4. For Java, trace API/controller → service → mapper/client/entity and preserve `R<T>`, auth, tenant/data scope, transactions, precision, and idempotency.
5. For web, trace route → page/component → service/request wrapper → API and preserve permissions, state, exports, errors, and WebSocket cleanup.
6. For Flutter, trace screen → feature state/API client → typed model and preserve secure sessions, deep links, and platform boundaries.
7. Add focused tests for success, validation, authorization, failure, and duplicate or retry behavior introduced by the change.
8. Run focused validation, inspect `git diff --check`, and report changed files and limitations.

Use `zsh` on macOS. Do not add dependencies, migrations, infrastructure, commits, or pushes unless requested.
