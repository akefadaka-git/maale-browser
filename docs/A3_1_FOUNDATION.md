# A3.1 — Android foundation

**Status:** Initial foundation committed; build/runtime verification pending.  
**Specification:** `docs/PRODUCT_SPECIFICATION_A1_A2_FROZEN.md`  
**Implementation branch:** `main`

## Scope delivered

- Added a Kotlin/Jetpack Compose Android application module.
- Set `minSdk = 26`, `compileSdk = 37`, and `targetSdk = 37`.
- Added a minimal MAALE Browser launch screen and address-entry field.
- Added a pure Kotlin, engine-neutral browser contract module.
- Pinned Android Gradle Plugin 9.5.3, Kotlin 2.4.21, Gradle 9.9.3, and Compose BOM 2026.11.01 using stable versions identified from official release documentation.
- Added Gradle wrapper distribution properties and SHA-256 verification value.

## Deliberate non-claims

- No Gradle wrapper scripts/JAR have been generated yet.
- No build, dependency resolution, unit test, instrumentation test, APK, or device runtime result is claimed.
- GeckoView is not integrated yet.
- No social-media extraction or chat transport implementation has been added.
- The initial screen is a foundation placeholder, not a working browser.

## Next A3.1 work

1. Generate and commit the Gradle wrapper using the pinned Gradle distribution.
2. Run the first clean Gradle configuration/build and resolve only evidenced issues.
3. Add unit tests for the engine-neutral contract and app startup.
4. Implement GeckoView adapter behind the contract after artifact/license/checksum reconciliation.
5. Keep local chat and authorized media-download prototypes separately scoped and tested.

## Dependency references

- Android Gradle Plugin 9.5.3 and Gradle compatibility: https://developer.android.com/build/releases/agp-9-5-0-release-notes
- Kotlin stable release history: https://kotlinlang.org/docs/releases.html
- Gradle 9.9.3 and distribution checksum: https://gradle.org/releases/
- Compose BOM 2026.11.01: https://developer.android.com/develop/ui/compose/bom
