# GeckoView Runtime Acceptance Gate

Status: defined; not yet executed.
Gate type: manual, device-runtime acceptance only.
Scope: validate the existing GeckoView adapter on an ARM64 Android runtime after ABI-specific APK packaging is verified.

## Isolation from the foundation build

- The normal `android-foundation.yml` workflow remains a clean build, JVM tests, and ABI-package audit only.
- This gate runs from a separate workflow, `.github/workflows/android-geckoview-runtime.yml`.
- The runtime workflow is `workflow_dispatch` only. It does not run on every push and is not a deployment or release workflow.
- Runtime results must identify the exact triggering commit SHA and uploaded APK/test-report artifacts.

## Runtime environment

- GitHub-hosted Ubuntu runner with Android emulator.
- Android API 35, Google APIs image, ARM64 ABI (`arm64-v8a`).
- Java 17 and the repository-pinned Gradle wrapper.
- Install and exercise the ARM64 split APK; do not use an x86 emulator or a universal APK.
- Emulator boot must complete and the connected device ABI must report `arm64-v8a`.

## Required acceptance checks

1. Emulator boot and ADB connectivity complete successfully.
2. The installed app package resolves to `com.maale.browser` and the installed native payload contains ARM64 GeckoView `libxul.so`.
3. `GeckoViewBrowserEngine` reports engine ID `geckoview`.
4. GeckoRuntime is created and a GeckoSession opens without process crash or native linker error.
5. The session attaches to a GeckoView and loads a deterministic loopback HTTP page served by the test process.
6. The local server receives the request and GeckoView reports a successful page-load completion within the test timeout.
7. A disallowed `file://` navigation is rejected by the adapter.
8. Session/view cleanup completes without a test failure or leaked emulator process.
9. The complete Android instrumentation test task exits successfully; retain XML/HTML test reports and emulator logcat for diagnosis.

## Explicit non-goals

This gate does not certify production browsing quality, arbitrary public-network reachability, TLS/certificate policy, downloads, media playback, DRM behavior, private browsing, tracking protection, process recovery, memory/performance, battery use, or compatibility across every Android version/device. Those require separate acceptance coverage.

It does not merge, release, publish, deploy, or mutate production systems.

## Pass criteria

Pass only when the emulator is confirmed ARM64, all required runtime checks pass on one exact SHA, the instrumentation report shows zero failures/errors/skips, and the APK/native payload evidence is retained. A successful JVM build alone is not a runtime pass.

## Failure handling

If emulator boot, ABI verification, native loading, page-load completion, or cleanup fails, mark the gate failed and retain the complete job log, logcat, APK, and test reports. Do not weaken assertions or silently switch to x86_64. Fix the identified cause, then rerun the gate against the resulting exact SHA.
