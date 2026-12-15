---
name: testing-validation
description: Select and run focused validation for VTS Java, web, Flutter, worker, Python, and integration changes.
---

# VTS testing and validation

1. Identify changed files and the owning module.
2. Read the module package scripts, Makefile target, pytest configuration, README, and CI workflow.
3. Run the narrowest relevant check first.
4. Use `make test` or `make test-integration` for backend-wide validation when the change crosses services.
5. Use `pnpm run lint`, `pnpm run check`, focused Vitest, `flutter analyze`, `flutter test`, or `pytest tests/unit -v` according to the changed subsystem.
6. Run integration, fuzz, stress, Docker, or deployment checks only when the environment and change require them.
7. Report exact commands and distinguish passed, failed, skipped, and unavailable checks.

Use zsh on macOS and never print secret values.
