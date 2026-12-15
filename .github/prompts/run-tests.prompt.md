---
name: run-tests
description: Select and run the smallest relevant VTS validation for the current change.
argument-hint: optional changed files or subsystem
agent: agent
---

Identify the changed subsystem from the current request or diff. Read the relevant package scripts, Makefile target, pytest configuration, README, and CI workflow. Select the smallest command that covers the change, run it with macOS zsh, and escalate only when needed.

Do not modify source code or dependencies. Report exact commands, pass/fail results, skipped checks, and the reason for each limitation. Never print credentials or environment-file secrets.
