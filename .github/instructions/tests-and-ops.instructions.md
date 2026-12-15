---
description: VTS tests, workers, Compose, and CI conventions
applyTo: 'tests/**/*,vts-insights-worker/**/*,.github/workflows/**/*,deploy/docker-compose/**/*,Dockerfile*,Makefile'
---

# Tests and operations rules

- Prefer repository scripts and `Makefile` targets over invented commands.
- Use macOS `zsh` for terminal commands and prefer `pnpm` for Node projects.
- Keep unit tests independent of external services. Mark integration, fuzz, stress, and slow tests according to the existing pytest setup.
- For `vts-insights-worker`, preserve Cloudflare bindings and run the package's `check` or focused Vitest command.
- For Compose, inspect the selected environment file and use status, health, and logs before any restart or teardown.
- Never print secrets from environment files or Nacos. Do not commit generated credentials or deployment artifacts.
- Validate workflow changes with YAML parsing and the smallest relevant local command where possible.
