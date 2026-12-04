# MAALE Browser — Frozen Product and Technical Specification

**Document:** Consolidated A1/A2 Baseline  
**Version:** 1.0  
**Status:** FROZEN — owner-authorized project specification  
**Freeze date:** 2026-12-04  
**Product:** MAALE Browser  
**Platform:** Android only  
**Repository:** https://github.com/akefadaka-git/maale-browser  
**Baseline branch:** `main`  
**Baseline parent SHA:** `45302b3555ffee37f8823fef24b2baf504fb966f`

This document supersedes the working A1 assessment draft as the authoritative product and technical baseline. It records accepted scope, constraints, architecture direction, technical findings, deferred decisions, and phase gates. A3 implementation is authorized to begin only after this specification has been committed and verified on the existing `main` branch. This freeze does not authorize deployment or production operations.

## 1. Product definition and identity

MAALE Browser is an independent, next-generation Android browser designed around privacy, offline-first use, intelligent research, user control, and deep customization.

- **Slogan:** “Explore beyond boundaries.”
- **GitHub tagline:** “An intelligent, privacy-first, offline-first Android browser powered by IROKA.”
- **GitHub About:** “MAALE Browser — A next-generation Android browser featuring integrated AI, advanced privacy, offline-first browsing, intelligent research, secure identity and a radically customizable experience.”
- Brand direction: Maale-first, rooted in Ethiopian context and African identity, with African and global ambitions.
- IROKA is the internal intelligence backbone. It must remain invisible as a separate consumer brand and must not displace MAALE Browser as the product identity.

## 2. Non-negotiable product principles

1. Privacy by default; minimize collection, retention, and transmission.
2. Offline-first: core browsing and locally stored user content remain useful without an account, cloud service, or AI provider.
3. Local-first intelligence; remote inference is optional, off by default, and explicitly authorized.
4. No paid dependencies, paid APIs, mandatory subscriptions, top-ups, or required cloud infrastructure.
5. Security policy is deterministic and independent of AI output.
6. User control: permissions, automation, sync, data retention, and personalization are visible and revocable.
7. Accessibility, low-resource performance, and multilingual readiness are first-class requirements.
8. No unsupported claims of anonymity, complete malware protection, or perfect security.
9. Use maintained open-source components and platform capabilities where practical; review licenses, transitive dependencies, provenance, and costs before adoption.

## 3. Functional product scope

### 3.1 Browser foundation

- URL/search entry, navigation, back/forward, reload/stop, loading state, external intent handling.
- Multi-tab browsing, tab search, pinned tabs, workspaces/groups, session restoration, and crash recovery.
- Desktop-site mode, reader mode, find-in-page, share, and print/export where supported.
- Site-specific settings and origin-scoped permissions.
- Media playback and Android-compatible background behavior, subject to platform restrictions and device testing.

### 3.2 Privacy and protection

- Private browsing with an explicit lifecycle and cleanup semantics.
- Tracking/content blocking with transparent, updateable rules.
- Cookie and site-data controls, per-site permissions, privacy diagnostics, and clear-data controls.
- HTTPS/TLS validation without unsafe certificate bypasses.
- Phishing/malware warning strategy based on documented local or optional lookup sources.
- No paid threat-intelligence dependency. Do not claim comprehensive protection without evidence.

### 3.3 Media and social-media downloads

MAALE Browser will include a user-visible media download/save experience, including video and other media content from social-media sites where technically and legally supported.

Requirements:
- Provide ordinary browser downloads for directly downloadable files and media.
- Allow user-initiated saving of content the user owns, has permission to download, or is otherwise lawfully entitled to retain.
- Provide clear progress, pause/resume where supported, destination/storage controls, integrity checks, safe-open handling, and download history.
- Where a site exposes a supported download mechanism or downloadable media URL, integrate without weakening the site's security model.
- Treat platform compatibility as a per-site capability matrix; do not promise universal downloading across every social network or content format.
- Do not bypass DRM, encryption, paywalls, authentication controls, access restrictions, or technical protection measures. Do not defeat platform restrictions or automate extraction in violation of applicable terms or law.
- If content is not lawfully or technically downloadable, provide supported alternatives such as opening the platform's own save/share function or saving an allowed link for later.
- Protect downloaded files from unsafe automatic execution and disclose storage/network behavior.

This capability is in the product scope. Specific social platforms, formats, and compatibility remain subject to A3 feasibility work and legal/platform-policy review before release claims.

### 3.4 Intelligence and research

- Page explanation, summarization, structured extraction, question answering, and translation.
- Research collections linking saved pages, notes, highlights, and citations.
- Context-aware tab/navigation assistance.
- User-approved form assistance and bounded browser automation.
- IROKA agent registry with explicit capabilities, scopes, limits, risk ceilings, auditability, and a global kill switch.
- AI features are disabled by default; the browser remains fully functional without AI.

### 3.5 Offline knowledge and productivity

- Bookmarks, tags/folders, reading list, notes, highlights, and saved-page library.
- Local search across browser-owned saved content.
- User-selected offline pages with storage controls and freshness indicators.
- Download manager with pause/resume where supported.

### 3.6 In-app chat — serverless-first requirement

MAALE Browser will include an in-app chat capability designed to work without requiring MAALE-operated dedicated application servers or a centralized chat database for its baseline modes.

Supported design targets:
- **Local/nearby chat:** direct communication over available local connectivity (for example, same-network Wi-Fi or Bluetooth/nearby transport where supported). Messages are exchanged between participating devices; no MAALE cloud database is required.
- **Direct peer-to-peer internet chat:** investigate WebRTC data channels or an equivalent direct transport. Messages can travel peer-to-peer with end-to-end encryption and need not be stored by a central MAALE service.
- **Connection establishment:** peer-to-peer internet connections still require peers to exchange connection metadata. Prefer QR-code, link, or manual invite exchange as a serverless signaling option. Optional STUN may assist NAT traversal. Some network conditions require a TURN relay; such relay infrastructure is not guaranteed to be free or serverless.
- **No mandatory account:** local/peer chat must not require a MAALE account.
- **No mandatory central history:** local chat history is stored on participating devices only when the user chooses to retain it. Provide clear deletion and retention controls.
- **Security:** authenticated peer identity, end-to-end encryption using established reviewed protocols/libraries, replay protection, safe key verification, spam controls, and explicit contact/invite consent are required. Never invent cryptography.
- **Limitations:** fully serverless internet chat cannot be guaranteed across all NATs, firewalls, carrier networks, offline states, or changing device addresses. Explain connection limitations honestly. Do not silently introduce a paid relay or mandatory backend.
- **Future optional infrastructure:** any optional rendezvous, relay, push notification, or encrypted synchronization service requires separate architecture, privacy, cost, and threat-model review; core browser operation and local chat must not depend on it.

A3 must begin with a small feasibility spike for local chat and a separate peer-to-peer internet prototype. No dedicated MAALE chat server or database is authorized as a prerequisite.

### 3.7 Identity and customization

- Android Credential Manager/passkey integration where supported.
- Use platform-backed credential protection; no custom password vault in the initial release.
- Optional biometric app lock/protected areas only after threat-model and lifecycle review.
- Themes, layout density, toolbar configuration, gestures, and accessible display settings.

### 3.8 Deferred advanced capabilities

- General extension marketplace/support is deferred until API compatibility, permissions, origin isolation, messaging security, review, and resource costs are validated.
- Cloud sync, accounts, remote AI, and centralized chat relay are optional future capabilities, not first-use requirements.
- Built-in password vault is excluded from initial release.
- Unbounded autonomous browsing/automation is excluded.
- Paid threat intelligence and mandatory cloud infrastructure are excluded.

## 4. Platform and browser engine baseline

### 4.1 Android platform

- Android-only product.
- Minimum Android API target: **API 26 / Android 8.0** as the proposed product minimum, aligned with current GeckoView requirements.
- Java 17 compatibility for the GeckoView integration toolchain.
- Confirm actual minSdk and runtime compatibility in the first Android build and on representative physical devices.

### 4.2 GeckoView technical decision

GeckoView is the leading engine selected for the initial proof of concept (POC), not yet an irrevocably pinned production dependency.

- Stable Maven version verified: `161.0.20261130185826`.
- Group: `org.mozilla.geckoview`.
- Primary ARM64 artifact: `org.mozilla.geckoview:geckoview-arm64-v8a:161.0.20261130185826`.
- Architecture-specific artifact families verified: `geckoview-armeabi-v7a`, `geckoview-arm64-v8a`, and `geckoview-x86_64`.
- Current GeckoView target ABI set: `armeabi-v7a`, `arm64-v8a`, `x86_64`; 32-bit `x86` is not in the current target list.
- Prefer architecture-specific AARs and ABI splits rather than shipping all architectures in every package.
- GeckoView is MPL-2.0; review all transitive dependency licenses separately.
- GeckoView architecture: one GeckoRuntime per app process and a separate GeckoSession per tab.
- Maintain an engine-neutral `BrowserEngine` contract so product features do not depend directly on GeckoView APIs.
- Android WebView remains a comparison/fallback candidate only; it is not automatically included in the shipped app.

Before final dependency pinning, A3/A4 must revalidate the selected stable release, artifact checksums/provenance, transitive dependency versions and licenses, security advisories, package size, and runtime compatibility. The stable version above is the research baseline, not proof of a successfully built or tested application.

### 4.3 ABI and packaging policy

- Primary deployment ABI: `arm64-v8a`.
- Compatibility target: `armeabi-v7a`, subject to memory/performance and engine support tests.
- Development/testing target: `x86_64`.
- No current commitment to 32-bit `x86`.
- Validate APK/AAB split contents and device compatibility from actual build artifacts before release.

## 5. Architecture baseline

Use Kotlin and Jetpack Compose with modular boundaries and explicit contracts. Proposed initial modules:

1. `:app`
2. `:core:common`
3. `:core:database`
4. `:core:security`
5. `:browser:engine-contract`
6. `:browser:engine-gecko`
7. `:browser:feature`
8. `:productivity:feature`
9. `:intelligence:iroka-adapter`

Do not split every product capability into a separate Gradle module at the outset. Expand module boundaries only when justified by dependency isolation, testing, or build needs.

Core interfaces:
- `BrowserEngine`
- `BrowserSession`
- `BrowserEvent`
- `BrowserPermissionHandler`
- `BrowserDownloadHandler`
- `BrowserRecoveryHandler`

Persistence and platform services:
- Room/SQLite for structured local data.
- DataStore for preferences.
- Android Keystore for key protection.
- WorkManager for deferrable, user-visible background work.
- Android Credential Manager and BiometricPrompt where supported.
- No embedded provider secrets or mandatory remote model endpoint.

### 5.1 Initial local data model

Candidate entities:
- `Workspace`
- `BrowserTab`
- `BrowserSession`
- `NavigationEntry`
- `Bookmark`
- `BookmarkFolder`
- `SitePermission`
- `Download`
- `SavedPage`
- `Note`
- `Highlight`
- `PrivacySetting`
- `AIConsent`
- `AIActivityAudit`
- `ChatPeer` and `ChatMessage` for device-local chat state, only as needed by the selected protocol.
- `ExtensionRecord` reserved for future use.

Use stable identifiers, UTC timestamps, appropriate indexes, explicit migrations, export/delete policies, and retention limits. Private browsing history must not be persisted. Never put secrets in session-restore metadata. Engine runtime/session objects are disposable and must be reconstructable from safe browser-owned state. Chat message retention is user-controlled and device-local by default.

## 6. Security, privacy, and authority

- Default-deny, origin-scoped website permissions; visible, inspectable, revocable.
- Separate private-browsing lifecycle and cleanup.
- Android Keystore-backed keys and established cryptographic protocols only.
- No unrestricted JavaScript/native bridge.
- Web content is untrusted. Defend against prompt injection, cross-origin leakage, malicious downloads, certificate-policy weakening, and bridge abuse.
- Chat requires authenticated peers and end-to-end encryption; serverless transport does not remove the need for identity, key verification, abuse prevention, and secure protocol design.
- Downloaded files are untrusted input and require safe handling.
- No credential or page-context disclosure to unapproved providers.

### 6.1 IROKA authority levels

- **L0 Observe:** inspect only explicitly supplied/authorized context.
- **L1 Explain:** summarize, translate, explain, and recommend without acting.
- **L2 Prepare:** prepare drafts or proposed actions for user review.
- **L3 Bounded execution:** execute only a clearly approved, scoped, reversible action.
- **L4 Prohibited:** autonomous payments, credential disclosure, permission escalation, security-policy weakening, and other high-impact actions.

AI must never override deterministic browser security policy. Consequential actions require explicit user confirmation. Provide a global intelligence disable switch.

## 7. Local AI, cloud services, backup, and sync

- Local AI is preferred but model selection is deferred until hardware capability, model license, storage, RAM, thermal behavior, and battery evidence are available.
- Cloud AI is off by default and deferred; any provider integration requires explicit opt-in, data-flow disclosure, provider-neutral routing, and cost controls.
- No account is required for core browsing.
- User-initiated encrypted export may be implemented after format and recovery semantics are specified and tested.
- Recovery material remains user-controlled; no vendor recovery key or operator recovery path.
- No automatic cloud backup.
- Cloud sync is deferred; any future implementation must be opt-in, end-to-end encrypted, and not create vendor lock-in.
- No cloud database is required for the baseline browser or local chat.

## 8. Protection and extensions

- No paid phishing/malware lookup.
- Evaluate a local updateable protection list only after provenance, licensing, freshness, integrity, and update distribution are validated.
- Do not claim comprehensive phishing/malware protection without test evidence.
- Extensions remain deferred until origin isolation, permission scopes, extension messaging, review model, and resource limits are proven.

## 9. Localization, branding, and distribution

- Initial UI languages: English and Amharic.
- Maale-language terms require fluent-speaker review; do not invent translations.
- Trademark, company-name, domain, and app-store brand clearance remains a pre-release blocker.
- Repository stays **public during development and deployment**; change to private only after deployment.
- Continue on existing `main`; no new branches unless explicitly authorized.
- No paid services or dependencies.
- Initial distribution candidate: free signed APK through GitHub Releases.
- Google Play distribution is deferred pending policy, account-cost, and release review.
- Protect and securely back up signing keys; verify release integrity.

## 10. POC and release acceptance gates

The first implementation/POC must demonstrate:

1. GeckoView initialization and HTTPS page rendering.
2. URL navigation, reload, stop, back, and forward.
3. Multiple tabs with independent sessions.
4. Browser-owned state survives process death and restores safely.
5. Origin-scoped permissions are inspectable and revocable.
6. Renderer failure is detected and recovered safely.
7. No unrestricted native calls are reachable from web content.
8. Download flow handles ordinary permitted files safely.
9. Media saving works only for supported, authorized content and rejects prohibited/bypassing paths.
10. Local chat works between participating devices without a MAALE server/database.
11. Peer-to-peer internet chat feasibility, signaling, NAT limitations, encryption, and failure behavior are documented before committing to broad availability claims.
12. Saved pages can be read offline.
13. APK size, startup, memory, scrolling, battery, and low-memory behavior are measured.
14. AI is disabled by default and core browsing works without AI.
15. Data export/deletion and private-session cleanup are documented and tested.

Initial physical-device test target includes Samsung SM-A165F/DS, but this device must not be the only compatibility target.

## 11. Deferred decision register and release blockers

| Decision / area | Baseline disposition | Closure evidence required |
|---|---|---|
| GeckoView | Selected as leading POC engine; version 161.0.20261130185826 is research baseline | Verify artifact checksum/provenance, transitive licenses, security, build/runtime |
| Minimum Android | API 26 proposed | Actual Gradle minSdk and physical-device verification |
| ABI | ARM64 primary; ARMv7 compatibility; x86_64 test | Inspect built package splits and run device tests |
| Local AI model | Deferred | Hardware, license, RAM, storage, thermal and battery evaluation |
| Social media downloads | Included with lawful/platform-compliant constraints | Per-platform capability and policy matrix; safe-download tests |
| In-app chat | Included; serverless-first | Local peer prototype; separate P2P internet feasibility and threat model |
| P2P signaling/relay | QR/manual signaling preferred; optional STUN; TURN not guaranteed serverless/free | NAT traversal matrix, cost review, no mandatory paid relay |
| Phishing intelligence | Deferred | Free source, licensing, provenance, update integrity |
| Cloud AI/sync | Deferred and off by default | Separate privacy, security, provider and cost review |
| Password vault | Excluded from initial scope | New explicit product decision and security review |
| Backup/export | User-controlled encrypted export candidate | Format, recovery, deletion, and interoperability tests |
| Extensions | Deferred | Isolation, permissions, messaging, review, and performance evidence |
| Brand clearance | Pre-release blocker | Documented clearance review |
| Maale terminology | Pre-localization blocker | Fluent-speaker validation |
| Distribution | Free GitHub Releases APK candidate | Signing, reproducibility, integrity, and release-policy validation |

A deferred decision is not a blocker to starting bounded A3 work unless the implementation depends on it. It remains a blocker to shipping the affected capability or making a release claim.

## 12. Phase governance and authorization

- **A1 — Product specification:** product vision, requirements, scope, non-functional requirements, decisions, and deferrals. This document closes and freezes A1.
- **A2 — Read-only reconciliation:** repository, dependency, build, engine, security, licensing, and compatibility findings. This document records the current A2 baseline and evidence. No implementation changes were made during A2.
- **A3 — Implementation:** may begin only after this frozen specification is committed and verified. Work on existing `main` only. Start with A3.1 foundation and bounded POCs for GeckoView, media download safety, and local chat; do not silently expand scope or add paid services.
- **A4 — Exact-SHA verification:** reproducible build, unit/integration/security/performance evidence, dependency and package inspection. Verification must identify the exact source SHA.
- **A5 — Deployment:** separate explicit authorization after A4 evidence. Do not combine implementation, verification, merge, and deployment into one operation.

No independent reviewer is required during A2, A3, or A4. Any independent review, if needed, belongs immediately before deployment and must not be inserted into earlier phases.

This freeze authorizes the specification and the start of A3.1 only after the Git commit is verified. It does not authorize A5 deployment, production mutation, repository visibility change, paid service adoption, or mandatory cloud infrastructure.

## 13. Evidence and current implementation status at freeze

- Repository: `akefadaka-git/maale-browser`
- Default branch: `main`
- Visibility: public
- Pre-freeze main SHA: `45302b3555ffee37f8823fef24b2baf504fb966f`
- Pre-freeze tree: `c542ec3c5cc138a7049fcdf2bf2d806940941efa`
- GeckoView stable research baseline: `161.0.20261130185826`
- No Android application source, Gradle project, CI workflow, test suite, APK, or deployment artifact had been verified at the time of freeze preparation.
- No build, test, runtime POC, or deployment success is claimed by this document.
- The repository's previous `docs/PRODUCT_ASSESSMENT_A1_DRAFT.md` remains historical working material; this frozen specification is authoritative where they differ.
