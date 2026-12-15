# Flutter release validation — 2026-12-15

Validation checkout: `codex/firebase-validation`, Flutter 3.24.5 / Dart 3.5.4.

| Check | Evidence |
| --- | --- |
| Dart formatting | 42 files, 0 changes, exit 0 |
| Flutter analyzer | No issues found, exit 0 |
| Flutter tests | 5 passed, including risk disclosure acknowledgement gating |
| Firebase configuration | Both configs installed; project/application IDs validated; repeat install succeeded |
| Xcode project format | `plutil -lint ios/Runner.xcodeproj/project.pbxproj`: OK |
| Android debug build | Passed after pinning app_links 6.3.2; app-debug.apk generated (88 MB) |
| iOS unsigned debug build | Failed locally (`Application not configured for iOS`); full Xcode is absent |
| Hosted CI | Run 49264154718: neither job started; GitHub billing/spending restriction |

Firebase project `vts-trading` has registered Android and iOS applications and
FCM HTTP v1 enabled. Client configuration secrets are installed in GitHub.
No development/production APNs keys or certificates are present. Device-token
backend registration, token lifecycle, server delivery authorization, release
signing and real-device acceptance remain release blockers.

The existing frontend pre-commit hook could not run in this checkout because
`vts-client/.husky/_/husky.sh` is absent. The Flutter checks above were run directly.

Android build exposed an incompatible app_links 6.4.1 Gradle template. The
dependency is now pinned to 6.3.2 and locked; Android platform configuration
sets compileSdk 35 for the lifecycle plugin. Existing Android SDK licenses
were recognized during automatic installation of missing build tools/platforms.
