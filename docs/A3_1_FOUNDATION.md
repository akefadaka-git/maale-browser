# A3.1 — Android foundation

**Status:** Android foundation builds; executable JVM unit and engine-contract coverage added.  
**Implementation branch:** `main`

## Scope delivered

- Kotlin/Jetpack Compose Android application module.
- `minSdk = 26`, `compileSdk = 37`, and `targetSdk = 37`.
- MAALE Browser launch screen and address-entry field.
- Engine-neutral `BrowserEngine` / `BrowserSession` interfaces.
- Pure Kotlin address-input resolution separated from Compose UI.
- App unit tests for blank input, domain normalization, explicit HTTP(S), search input, malformed/non-web schemes, credential-bearing URLs, and localhost.
- Consumer-side engine-contract tests for session creation, navigation command forwarding, lifecycle operations, and unavailable back/forward navigation.
- CI artifact collection for APK, JUnit XML test results, and HTML test reports.

## Test boundary

The engine-contract suite uses a recording fake. It verifies that consumers can exercise the declared interface and that the contract's expected operations are represented. It does not claim to verify a production browser-engine adapter; no adapter exists yet. Instrumentation/UI tests and real-device runtime validation remain future work.

## Deliberate non-claims

- GeckoView is not integrated.
- No browser engine adapter or production navigation implementation is claimed.
- No social-media extraction or chat transport implementation has been added.
- No deployment or production change has occurred.

## Verification gate

Run a clean build, app JVM unit tests, and engine-contract JVM tests against the exact resulting `main` SHA. Confirm both test tasks execute tests (not `NO-SOURCE`), inspect XML/HTML reports, and retain the APK and reports as a workflow artifact before proceeding to engine integration.
