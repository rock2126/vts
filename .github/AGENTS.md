# Agent customization guidance

This directory contains the shared VS Code Copilot configuration. The same portable project rules and skills are also consumed by Codex and Antigravity through the repository root `AGENTS.md`, root `GEMINI.md`, and `.agents/skills/`.

## File types

- `copilot-instructions.md` contains repository-wide Copilot guidance.
- `instructions/*.instructions.md` contains file-scoped rules selected by `applyTo` globs.
- `agents/*.agent.md` contains focused VS Code custom agents with YAML front matter.
- `prompts/*.prompt.md` contains Local-harness slash prompts. New reusable workflows belong in `skills/`.
- `skills/<name>/SKILL.md` contains portable Agent Skills. Each directory name and front matter `name` must match.
- `hooks/*.json` uses Copilot Hook schema version 1. Hook commands must emit exactly one JSON result and must not print diagnostics to stdout.

## Editing rules

Keep names lowercase and descriptive. Keep front matter valid and concise. Use `zsh` commands for macOS. Do not put secrets, credentials, customer data, or generated logs in this directory. Update matching `.agents/skills/` copies when a shared skill changes.

Review discovery and syntax after editing. Check JSON with `jq`, shell scripts with `zsh -n`, front matter delimiters and required fields, and whitespace with `git diff --check`.
