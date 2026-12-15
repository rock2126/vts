---
name: agent-workflow
description: Apply a rigorous, evidence-first workflow to non-trivial VTS work across Copilot, Codex, and Antigravity.
---

# VTS agent workflow

Use this skill for feature work, bug fixes, refactors, reviews, migrations, and multi-step operations.

## Align

Before editing, restate the requested outcome, underlying problem, scope, constraints, and observable completion evidence. Ask one consequential question at a time only when the answer changes the implementation. For a clear request, state the working assumption and proceed.

## Understand

Read the nearest project rules, actual entry point, data shapes, callers, configuration, tests, and build scripts. Use read-only exploration first. Identify the smallest boundary that can own the behavior. Do not design from a generic template.

## Execute

Implement the root cause with existing abstractions. Keep one owner per change. Parallelize only independent, bounded work. Treat prototypes as experiments and keep them out of production unless selected by evidence. Avoid speculative dependencies and unrelated cleanup.

## Prove

Run the smallest deterministic check first. Add runtime, API, UI, or user-point-of-view evidence when a compile or unit test cannot prove the behavior. Reproduce bugs before fixing them when possible. A green command is evidence for that command only.

## Improve

If a correction is repeated, promote it to the strongest practical layer in this order: architecture or primitive, type or lint, deterministic test, runtime check, then concise prose. Keep rules short and remove contradictory or obsolete instructions.

## Report

Return a concise handoff with changed areas, evidence, decisions that remain with the user, and unverified risks. Do not claim work, tests, or runtime behavior that was not observed.

This is a project adaptation of publicly documented evidence-first agent workflow principles associated with Lauren Tan's `@poteto` and the open `pstack` project. It does not reproduce source prompts.
