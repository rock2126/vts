---
name: prepare-commit
description: Inspect a completed VTS change and prepare a conventional commit without pushing.
argument-hint: optional commit scope or message intent
agent: agent
---

Inspect the current Git status and diff. Check for secrets, generated artifacts, unrelated files, whitespace errors, and missing focused validation. Run `git diff --check` and the narrowest relevant validation that has not already been run.

Suggest a conventional commit message and show the staged file list. Do not stage, commit, or push unless the user explicitly asks in the same request.
