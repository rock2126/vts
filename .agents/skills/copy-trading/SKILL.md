---
name: copy-trading
description: Develop and review VTS copy-trading and signal-source flows in trade-service/trade-social.
---

# VTS copy trading

Use this skill for follow, unfollow, signal-source, subscription, copy-order, and social-trading work.

Read the existing `api/`, `client/`, `service/`, `mapper/`, `entity/`, `dto/`, `vo/`, `constants/`, `task/`, configuration, and tests before editing. Confirm whether the flow is client-facing, admin-facing, scheduled, or event-driven.

Protect account ownership, follow and unfollow state transitions, subscription limits, monetary precision, signal-source statistics, duplicate requests, concurrent operations, and cross-service consistency. Preserve existing market, payment, account, user, Redis, lock, and MQ boundaries. Keep scheduled tasks and constants in the locations established by the local service.

Add focused tests for authorization, duplicate operations, invalid state transitions, concurrency, and rollback paths. Validate with `make trade-social` or the smallest relevant test target. Use zsh and never expose customer or trading credentials.
