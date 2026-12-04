# MAALE Browser — Product Assessment (A1 Draft)

**Status:** Working assessment; not yet frozen  
**Product:** MAALE Browser  
**Platform:** Android only  
**Repository:** https://github.com/akefadaka-git/maale-browser  
**Repository policy:** Public during development and deployment; make private after deployment  
**Cost policy:** No paid dependencies, paid APIs, mandatory subscriptions, or required cloud services

## 1. Product vision

MAALE Browser is an intelligent, privacy-first, offline-first Android browser inspired by Ethiopian heritage and designed for African and global use.

**Positioning:** A next-generation Android browser combining a modern web engine, strong user-controlled privacy, local-first knowledge tools, and deeply integrated IROKA intelligence.

**Slogan:** Explore beyond boundaries.

IROKA is an internal intelligence layer and must not be presented as a separate consumer product or exposed as the browser's brand.

## 2. Product principles

1. Privacy by default; collect and transmit the minimum data necessary.
2. Offline-first operation; core browsing, bookmarks, history, downloads, saved pages, and local notes must remain useful without an account or network connection.
3. Local AI first; cloud inference is optional, off by default, and only available through an explicitly authorized provider route.
4. No paid-service dependency; use open-source and platform capabilities where practical, and document any optional service costs before adoption.
5. Security boundaries are independent of AI; IROKA cannot override browser security policy.
6. User control; permissions, automation, sync, data retention, and personalization must be visible and revocable.
7. Accessibility, low-resource performance, and multilingual readiness are first-class requirements.
8. Never claim anonymity or perfect protection; document threat-model limits and residual risks.

## 3. Target users and outcomes

- Everyday mobile users who need a fast, dependable browser.
- Researchers, students, and professionals who organize information across websites.
- Users with intermittent or expensive connectivity who need offline access.
- Privacy-conscious users who want meaningful control over tracking, permissions, and local data.
- Multilingual users who need translation and page comprehension assistance.

Success means users can browse reliably, protect their data, save and retrieve knowledge offline, and invoke AI assistance without surrendering control of their browser or credentials.

## 4. Functional scope

### Browser foundation
- URL and search entry, navigation history, reload/stop, page loading state, downloads, external intent handling.
- Multi-tab browsing, tab groups/workspaces, restoreable sessions, pinned tabs, tab search.
- Desktop-site mode, reader mode, find-in-page, share, print/export where supported.
- Website permissions and origin-specific settings.

### Privacy and protection
- Private sessions with clear data-lifetime semantics.
- Tracking and content blocking with transparent, updateable rules.
- Cookie/site-data controls, per-site permissions, referrer and network policy controls where technically supported.
- HTTPS/TLS validation without unsafe certificate bypasses.
- Phishing/malware warnings using a documented local or optional lookup strategy.
- Clear browsing-data controls and privacy diagnostics.

### Intelligence and research
- Page explanation, summarization, structured extraction, question answering, and translation.
- Research collections that connect saved pages, notes, and citations.
- Context-aware tab and navigation assistance.
- User-approved form assistance and bounded browser automation.
- IROKA agent registry with explicit capabilities, scopes, limits, risk ceilings, and a global kill switch.

### Offline knowledge and productivity
- Bookmarks, tags, reading list, notes, highlights, and saved-page library.
- Download manager with pause/resume where supported, integrity checks, and safe-open handling.
- Offline access to user-selected content, with storage controls and clear freshness indicators.
- Local search across browser-owned saved content.

### Identity and customization
- Android Credential Manager/passkey integration where supported.
- Secure credential storage using platform-backed protection; never invent a custom cryptographic scheme.
- Optional biometric app lock and protected private areas.
- Themes, layout density, toolbar configuration, gestures, and accessible display settings.

### Advanced capabilities
- Extension support is a desired capability, not yet a committed compatibility promise. Engine API, permission model, review model, and resource cost must be validated first.
- Sync is optional and not required for first use. Any sync design must be end-to-end encrypted, opt-in, and usable without vendor lock-in.
- Media playback, picture-in-picture, background behavior, and download handling must follow Android platform policies and be tested across device classes.

## 5. Non-functional requirements

- Security: documented threat model, least privilege, secure defaults, dependency review, and repeatable security testing.
- Privacy: data inventory, purpose limitation, local-first defaults, clear retention/deletion behavior, and network disclosure.
- Reliability: process-death recovery, crash-safe persistence, bounded background work, and graceful handling of engine failures.
- Performance: measure cold/warm startup, memory, battery, scrolling smoothness, page load, and low-memory behavior on representative devices before setting release claims.
- Accessibility: TalkBack semantics, scalable text, contrast, touch targets, keyboard/switch compatibility where relevant.
- Localization: architecture must support Amharic, English, and additional languages without hard-coded UI strings. Maale-language UI terminology must be validated by fluent speakers; do not invent translations.
- Maintainability: modular boundaries, automated tests, dependency pinning, reproducible builds, and documented upgrade policy.

## 6. Proposed Android architecture

- Language/UI: Kotlin and Jetpack Compose.
- Architecture: modular Clean Architecture with explicit interfaces between UI, browser engine, storage, privacy policy, and intelligence.
- Persistence: Room/SQLite for structured local data; DataStore for preferences; Android Keystore for key protection.
- Background tasks: WorkManager for deferrable, user-visible background work.
- Identity: Android Credential Manager and BiometricPrompt where supported.
- Browser engine: evaluate GeckoView as the leading candidate against Android WebView and any other viable maintained engine. Do not finalize the engine until a proof-of-concept compares compatibility, security updates, memory, startup, licensing, API coverage, extension feasibility, and maintenance burden.
- Intelligence: IROKA adapter and provider-neutral model gateway. Local inference must be optional by hardware capability; no embedded provider secrets or mandatory remote model endpoint.

## 7. IROKA safety and authority model

- L0 Observe: inspect only explicitly supplied/authorized page context.
- L1 Explain: summarize, translate, explain, and recommend without acting.
- L2 Prepare: prepare a draft or proposed action for user review.
- L3 Bounded execution: execute only a clearly approved, scoped, reversible action.
- L4 Prohibited: autonomous payment, credential disclosure, security-policy weakening, permission escalation, or other high-impact actions.

All webpage content is untrusted input. Defend against prompt injection, cross-origin data leakage, malicious downloads, and tool misuse. Retrieval must be permission-aware and scoped. Browser security decisions remain in deterministic browser policy code, not AI output. Require explicit confirmation for consequential actions. Provide a global intelligence disable switch.

## 8. Proposed repository modules

```
app/
core/
  common/
  design-system/
  security/
  privacy/
  database/
  networking/
  engine-contract/
browser/
  engine-gecko/
  engine-webview/
  navigation/
  tabs/
  workspaces/
  sessions/
  permissions/
intelligence/
  iroka-adapter/
  model-gateway/
  agent-registry/
  retrieval/
  page-understanding/
  automation/
protection/
  tracker-blocking/
  phishing/
  certificate-policy/
  download-scanner/
productivity/
  bookmarks/
  history/
  downloads/
  reader/
  notes/
  offline-library/
identity/
  credentials/
  passkeys/
  biometric/
testing/
  unit/
  integration/
  security/
  performance/
docs/
```

This is a proposed logical decomposition, not a mandate to create every Gradle module immediately. A2 should validate the smallest useful module boundaries before implementation.

## 9. Initial acceptance criteria

1. A clean Android build can be reproduced from documented instructions using free tooling.
2. A user can browse a standards-compliant site, navigate, reload, open tabs, and recover a session.
3. Core browser functions remain usable with network disconnected where their data is local.
4. Site permissions are origin-scoped, inspectable, and revocable.
5. Private-session data is not retained after the documented close/cleanup lifecycle.
6. AI features are disabled or unavailable without explicit enablement; the browser remains fully usable without AI.
7. Webpage prompt injection cannot grant new capabilities or access unrelated local data.
8. No credentials or secrets are sent to webpage content or unapproved providers.
9. User data export and deletion behavior is documented and tested.
10. Performance and security release gates are based on measured results, not estimates.

## 10. Open decisions — block formal A1 freeze

- Engine choice and supported extension model.
- Minimum Android API level and supported CPU/ABI matrix.
- Local model strategy, model licensing, package size, RAM and battery budgets.
- Optional cloud inference and sync threat models, providers, and cost controls.
- Phishing/malware intelligence source and offline update strategy.
- Credential/passkey scope and protected-area UX.
- Backup/export format and encryption/key recovery semantics.
- Release distribution route and applicable store policies.
- Brand clearance: this assessment is not trademark, company-name, domain, or app-store clearance. Search results show an existing unrelated app named “Maale with English”; this requires careful confusion review, not an automatic conclusion that the browser name is unavailable.
- Maale-language naming and terminology review by fluent speakers.

## 11. A1/A2/A3 gates

- A1: resolve product requirements and decision owners; record accepted decisions and explicitly list deferred decisions; freeze only when critical blockers are closed or consciously accepted.
- A2: read-only repository, dependency, build, engine, security, licensing, and compatibility reconciliation. No implementation changes during A2.
- A3: implementation begins only after A1 baseline and A2 findings are reconciled. Build on the existing authorized branch; do not introduce paid services.
- A4: exact-SHA build, unit/integration/security/performance verification and evidence.
- A5: deployment only after separate authorization. Public repository remains public through deployment; visibility changes to private only after deployment is complete.

## 12. Current evidence

- Repository: https://github.com/akefadaka-git/maale-browser
- Existing default branch: main
- Initial commit observed: 87f0791aac01abd67e80e44b84dfc2bf1398d222
- Initial commit contains only README.md with the product tagline.
- No Android project, Gradle build, CI workflow, tests, APK, or deployment artifact has been verified.
