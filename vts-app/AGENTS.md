# vts-app guidance

This is the Flutter Android and iOS app. Read `README.md`, `pubspec.yaml`, the target feature, core API/session code, and tests. Keep shared transport and secure session code under `lib/core` and feature behavior under `lib/features`. Preserve `VTS_ORIGIN`, Firebase, deep links, WebSocket cleanup, and generated platform ownership. Validate with Dart format, `flutter analyze`, and focused `flutter test` when available.
