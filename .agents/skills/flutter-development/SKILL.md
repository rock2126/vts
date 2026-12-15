---
name: flutter-development
description: Implement or review VTS Flutter features, API clients, secure sessions, tests, and platform configuration.
---

# VTS Flutter development

1. Read `vts-app/README.md`, `pubspec.yaml`, the target feature, core API/session code, and nearby tests.
2. Keep feature code under `lib/features` and shared transport, configuration, models, and session code under `lib/core`.
3. Preserve typed models, secure storage, token refresh, `VTS_ORIGIN`, WebSocket lifecycle, Firebase, deep links, and platform scripts.
4. Avoid editing generated `ios/` and `android/` output when Flutter or repository scripts own it.
5. Run `dart format --output=none --set-exit-if-changed lib test`, `flutter analyze`, and focused `flutter test` when available.
6. Report unavailable SDK or platform validation clearly.
