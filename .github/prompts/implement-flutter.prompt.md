---
name: implement-flutter
description: Implement a VTS Flutter feature while preserving API, session, platform, and generated-file boundaries.
argument-hint: feature, screen or API behavior, and target platforms
agent: VTS Implementer
---

Implement the requested change in `vts-app`.

Read `README.md`, `pubspec.yaml`, the target feature, the API client, models, session handling, and nearby tests. Preserve secure storage, typed models, `VTS_ORIGIN`, WebSocket lifecycle, Firebase, deep links, and platform generation scripts. Do not hand-edit generated platform output unless the request targets a source-owned configuration.

Run formatting, `flutter analyze`, and focused tests when the SDK is available. Report unavailable SDK or platform checks explicitly. Do not commit or push.
