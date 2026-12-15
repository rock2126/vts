---
description: VTS Flutter mobile application conventions
applyTo: 'vts-app/**/*.dart'
---

# Flutter rules

- Read `vts-app/README.md`, `pubspec.yaml`, the target feature, and nearby tests before editing.
- Keep transport, session, configuration, models, and shared UI under the established `lib/core` boundaries.
- Keep feature behavior under `lib/features/<feature>` and reuse the secure session and API clients.
- Preserve `VTS_ORIGIN`, Firebase configuration, deep links, platform setup scripts, and generated project ownership.
- Do not manually edit generated iOS or Android output when Flutter or repository scripts own it.
- Use `dart format --output=none --set-exit-if-changed lib test`, `flutter analyze`, and focused `flutter test` when available.
- Never log access tokens, identity documents, payment credentials, or user secrets.
