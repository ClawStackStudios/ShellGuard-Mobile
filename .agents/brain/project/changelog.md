# Changelog

All notable changes to the ShellGuard Mobile project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [0.0.0.0] - 2026-09-24

### Added
- Complete architectural blueprint and specification suite in `/project/`:
  - `architecture.md`: System role, boundaries, topology, and 10 core invariants.
  - `crypto-and-keystore.md`: ShellCryptionEngine, KeyStore biometrics, AAD registry, `KeyPermanentlyInvalidatedException` recovery state machine, sensitive clipboard masking (`EXTRA_IS_SENSITIVE`), and password history binding.
  - `room-storage-schema.md`: SQLCipher Room database, 7 entities, DAOs, Hybrid File-System Vault, and per-item `reprompt` flag for Claw Re-Prompt.
  - `routes-and-contracts.md`: Complete Ktor client contracts across 4 vault domains.
  - `ui-ux-design-system.md`: Reef Modernist theme tokens, Gateway, Master-Detail UI, Claw Re-Prompt UX, and URI Match Mode selectors.
  - `autofill-service-spec.md`: Android Autofill Framework, Credential Manager, 5 `UriMatchMode` algorithms, and Android 11+ `InlinePresentation` keyboard suggestion chips.
  - `totp-engine-spec.md`: RFC 6238 TOTP, Steam Guard, and CameraX ML Kit scanning.
  - `sync-and-offline-engine-spec.md`: Bitwarden-model Read-Only Offline Vault Caching, `ConnectivityMonitor` NetworkCallback reconnect, and mutation guards.
  - `import-export-and-migration-spec.md`: Bitwarden JSON intake, `.sgvault.bak`, and deduplication.
  - `widgets-and-quick-tiles-spec.md`: Android Quick Settings TileService and Jetpack Compose Glance widgets.
  - `verification-gates.md`: Android verification gates, Robolectric harness, and release grammar.
  - `16kb-page-size-alignment-guide.md`: Android 15/16 16 KB ELF alignment guide.
  - `app-icon-and-splash.md`: Adaptive launcher icon and Android 12+ SplashScreen.
  - `meta-prompt-ai-studio.md`: Master Google AI Studio execution prompt.
- Initialized root `ROADMAP.md` mapping 6 phases and 12 paired tasks for the MVP build.
- Initialized complete `.agents/brain/` suite (`projectBrief.md`, `productContext.md`, `activeContext.md`, `systemPatterns.md`, `techContext.md`, `progress.md`, `changelog.md`, `decision-log.md`).

## [0.0.0.1] - 2026-09-25

### Added
- Root `DESIGN.md` establishing Reef Modernist Mobile design system with flat 1dp Material 3 cards, 6 dynamic theme accents, and adaptive 3-pane master-detail layout achieving 1:1 visual continuity with ShellGuard Web and TOTP.
- Hardened `app/proguard-rules.pro` specification in `verification-gates.md` §7 protecting SQLCipher JNI, Kotlinx Serialization, and Room DAOs.
- Bitwarden parity expansion in `ui-ux-design-system.md` §10: 6 dedicated Settings sub-screens (Vault Timeout options, Timeout Action, Sensitive Clipboard timer, Screen Capture toggle, and Auto-Copy TOTP on Autofill).
- Auto-Copy TOTP on Autofill feature in `autofill-service-spec.md` §3.1.


### Changed
- Reoriented `.agents/rules/android-development.md` and `.agents/AGENTS.md` to full mobile vault client (bidirectional sync, Hybrid File-System vault, Bitwarden offline engine).
- Reoriented `.agents/rules/zero-knowledge-migration.md` and `.agents/workflows/migration-and-ingest.md` to multi-domain polymorphic entity mapping, reversing companion password purge invariant.
- Reoriented `.agents/workflows/play-console-release-workflow.md`, `development-release-cycle.md`, and CI signing skill (`android-headless-signing-ci`) to `com.clawstack.shellguard`.
- Hardened LAN & Tailscale network security configuration (`base-config cleartextTrafficPermitted`) across architecture and Ktor transport specifications.

## [0.0.0.2] - 2026-09-25

### Added
- Stage 0 Android application foundation scaffold:
  - Local git repository initialized on branch `chore/stage-0-initial-scaffold`.
  - Gradle 9.3.1 toolchain, AGP 9.1.1, Kotlin 2.2.10, and sanitized `libs.versions.toml` with zero third-party telemetry SDKs.
  - Android 15/16 16 KB page-size compliance via uncompressed packaging (`packaging.jniLibs.useLegacyPackaging = false`).
  - R8 preservation rules for SQLCipher JNI (`net.zetetic.**`) and Room DAOs.
  - Home lab and Tailscale CGNAT cleartext transport configuration (`res/xml/network_security_config.xml`).
  - OS cloud backup exclusion rules in `res/xml/data_extraction_rules.xml`.
  - `ShellGuardApp.kt` loading native SQLCipher binaries and exposing frameworkless `AppContainer` lazy DI.
  - `MainActivity.kt` with `FLAG_SECURE` window shielding and Reef Modernist Stage 0 baseline UI.
  - `crypto/ClawCrypto.kt` (SHA-256, format validation, HMAC) and `crypto/AndroidKeyStoreHelper.kt` (AES-256-GCM hardware key management).
  - Passing `ClawCryptoTest` unit test suite.

## [0.0.0.3] - 2026-09-26

### Added
- Phase 1: Cryptographic Engine & SQLCipher Room Architecture:
  - `ShellCryptionEngine.kt`: HKDF-SHA-256 key derivation with salt and `info = "clawchives-shellcryption-v1"`, AES-GCM-256 with 10 AAD domain namespaces, and `@Serializable ShellCryptionEnvelope`.
  - Room 2.7+ SQLCipher encrypted database (`ShellGuardDatabase.kt`) with 7 entities (`VaultPearl`, `SecureNote`, `SshKey`, `SecureAttachment`, `SyncMetadata`, `AuditLog`, `AgentKey`) and reactive DAOs.
  - Hybrid File-System Vault architecture protecting against CWE-400 2MB CursorWindow limits on attachments.
  - Authentic ClawStack Gateway UI & Theme Engine (`GatewayScreen.kt`, `GatewayViewModel.kt`) with 100% brand parity against ShellGuard Web & TOTP:
    - 🐚 gradient brand emblem, `"ShellGuard ©™"` title, and subtitle.
    - Unified 56dp segmented URL bar with interactive protocol selector (`http://` vs `https://`), borderless host input, vertical divider, and animated port input.
    - Dual mode toggles (`Upload File` vs `Paste ClawKey©™`).
    - 110dp `.json` identity file dropzone with tap-to-change and remove actions.
    - Amber warning box and Zero-Knowledge Authentication disclaimer card.
    - Password masking with toggleable eye visibility, paste from clipboard, and valid ClawKey format badge.
  - Passing test suites for `ClawCryptoTest`, `ShellCryptionEngineTest`, and `RoomDatabaseTest` (16/16 tests passing green).
  - Verified live deployment and UI rendering on physical Google Pixel (LineageOS ARM64, FLAG_SECURE active).
- Phase 2: Ktor API Client, Bidirectional Sync, Vault Dashboard & IME Hardening:
  - `ShellGuardClient.kt` & `KtorClientProvider.kt`: Direct network layer communicating with self-hosted API, supporting cleartext HTTP for home labs and Tailscale WireGuard mesh routes.
  - `SyncRepository.kt` & `ConnectivityMonitor.kt`: Bidirectional delta synchronization, timestamp conflict resolution, remote deletion pruning, and Bitwarden-model Read-Only offline caching.
  - `VaultDashboardScreen.kt` & `VaultDashboardViewModel.kt`: Interactive Master-Detail Dashboard with real-time search, Pod category filter chips (`[All]`, `[Passwords]`, `[Notes]`, `[SSH Keys]`), item cards, offline status badge, and mutation-guarded FAB.
  - Base62 Sovereign Identity Key Parity: Upgraded `CLAW_KEY_REGEX` to 67-character Base62 (`hu-[0-9a-zA-Z]{64}`) and added identity JSON UUID extraction.
  - Soft Keyboard IME Hardening: Scoped `FLAG_SECURE` to release builds to prevent Adreno GPU blackout over system IME; isolated root `Scaffold` window insets.
  - Robolectric Target SDK 34 Ceiling: Resolved CI test failure against targetSdk 36 via `robolectric.properties` and `@Config(sdk = [34])`.
  - GitHub Actions automated release pipeline (`.github/workflows/release.yml`) with Python 3 keystore decoding and dual artifact packaging (`.aab` and `.apk`).
  - Pre-flight test suite expanded to 23 tests, passing 100% green. Published live GitHub Release `v0.0.0.3`.

## [0.0.0.4] - 2026-09-26 (Build 4) — Phase 3: Vault Domains, Universal Item Editor & Zero-Knowledge Session Atomicity

### Added
- Phase 3: Vault Domains & Universal Item Editor (Tasks 05 & 06):
  - `CustomField.kt` & `CustomFieldSerializer`: Bitwarden-style custom fields (`TEXT`, `HIDDEN`, `BOOLEAN`, `LINKED`), `@Serializable CustomField`, `@Serializable PasswordHistoryEntry`, resilient JSON parsing.
  - `VaultDomainModels.kt`: Decrypted multi-domain models (`PearlDetail`, `SecureNoteDetail`, `SshKeyDetail`).
  - Remote CRUD APIs in `ShellGuardClient.kt` & `ShellResponse.kt` (`createNote`, `updateNote`, `deleteNote`, `createSshKey`, `updateSshKey`, `deleteSshKey`).
  - `SyncRepository.kt`: Multi-domain getters, encrypted savers with domain AAD namespaces (`vault_*_custom`, `vault_pearls_history`), automatic password history versioning on edits, and `deleteItem`.
  - `CustomFieldDisplayRow.kt` & `ClipboardToastPill.kt`: Reusable custom field rows, animated 30s auto-scrubbing toast pill, and sensitive clipboard masking (`EXTRA_IS_SENSITIVE = true`).
  - `ItemDetailScreen.kt` & `ItemDetailViewModel.kt`: Polymorphic detail views for Passwords, Notes, and SSH keys, collapsible password history, and Claw Re-Prompt gate.
  - `ItemFormScreen.kt` & `ItemFormViewModel.kt`: Universal form with pinned header/footer, domain selector, `.imePadding().verticalScroll()` IME protection, tags chip builder, and dynamic Custom Fields builder.
  - Robolectric test suites `CustomFieldTest` and `SyncRepositoryTest`.
- Zero-Knowledge Session Atomicity & Hardware KeyStore Persistence:
  - `EncryptedDeviceVault.kt`: Persisted derived 32-byte `shellKey` Base64 in Android KeyStore-backed `EncryptedSharedPreferences`, adding lazy key re-hydration across cold starts/process terminations.
  - Atomic session validation: `hasActiveSession()` strictly requires `getInMemoryShellKey() != null`, eliminating unauthenticated split-brain states.
  - `GatewayViewModel.kt`: Added `init` hook pre-filling server connection parameters (`protocol`, `host`, `port`) from stored server URL for frictionless re-entry.
  - `EncryptedDeviceVaultTest.kt`: Added 4 Robolectric unit tests for session key persistence, rehydration, and zeroization.
  - Pre-flight test suite expanded to 32 tests, passing 100% green. Verified on physical Google Pixel hardware with password unmasking and cold-restart survival.

## [0.0.0.5] - 2026-09-27 (Build 5) — Phase 4: Algorithmic TOTP Engine, CameraX Scanner, Password Generator & Biometrics

### Added
- RFC 6238 TOTP Engine & Pure Kotlin RFC 4648 Base32 Decoder:
  - `Base32Decoder.kt`: RFC 4648 Base32 decoding with whitespace, hyphens, and padding sanitization.
  - `TotpEngine.kt`: RFC 6238 TOTP computation supporting HMAC-SHA1/256/512, 6/8 digits, dynamic truncation (RFC 4226 §5.4), and Steam Guard 5-character token generation.
  - `TotpTicker.kt`: Sub-second coroutine Flow emitting `TotpTick(remainingSeconds, progress)` for 60fps countdown animations.
  - `TotpUriParser.kt`: Parser for `otpauth://totp/...` URIs and raw Base32 secret keys.
- CameraX & ML Kit Barcode Scanning:
  - `QrCodeAnalyzer.kt`: ImageAnalysis analyzer binding ML Kit BarcodeScanning to CameraX image proxy with coordinate normalizers.
  - `QrScannerScreen.kt`: Viewfinder with animated pink laser bar, cyan reticle corners, torch toggle, and gallery image picker fallback.
- Password Generator Modal Sheet:
  - `PasswordGenerator.kt`: Cryptographically secure random password generator (sliders for length, character set toggles, ambiguous character exclusion) and Diceware passphrase generator with entropy scoring.
  - `PasswordGeneratorSheet.kt`: ModalBottomSheet with slider controls, regenerate action, and direct injection into `ItemFormScreen`.
- TOTP UI & Sensitive Clipboard Masking:
  - `TotpDisplayCard.kt`: Formatted code display with one-tap copy declaring `ClipDescription.EXTRA_IS_SENSITIVE = true`.
  - `TotpCountdownRing.kt`: Depleting Canvas arc with Cyan -> Amber -> Red color interpolation.
- Biometric Security Lifecycle & Auto-Lock:
  - `BiometricAuthManager.kt`: KeyStore hardware biometric authentication via `BiometricPrompt`.
  - `VaultLockManager.kt`: Background auto-lock timeout manager tracking user inactivity and lifecycle backgrounding.
  - `LockScreen.kt`: Biometric challenge with PIN/Password fallback.
- Agent Framework & Orchestration Fleet:
  - `.agents/agents/`: Converted Google Jules templates into four dedicated native Android engineering sub-agents (Bolt for Performance, Palette for UI/UX, Sentinel for Zero-Knowledge Security, Scribe for Documentation/Memory) mapped to project skills in `.agents/skills/`.
  - `.agents/ORCHESTRATION.md`: Codified dynamic multi-agent interaction topologies (Bundled, Chain, Staggered, Hybrid) with Mermaid diagrams, pre-collapsed delegation protocols, and conflict resolution hierarchies.
  - `.agents/TOOLS.md`: Documented complete Android development toolchain (Gradle wrapper, headless JBR exports, build-tools, physical Pixel wireless ADB, 16 KB ELF alignment verification).
  - `.agents/AGENTS.md`: Integrated Lucas's Core Being token lifespan principles and registered 4 specialized engineering sub-agents.
  - `.agents/rules/android-development.md`: Formally codified splash theme ActionBar suppression and Algorithmic TOTP/CameraX pipeline invariants.



- Agent Cognitive Architecture:
  - **Self vs Environment Split**: Refactored `.agents/brain/` into a root directory for internal agent cognition (Story, Decisions, Dream Logs, Archive) and a `project/` subdirectory for the external world model (Architecture, Tech Stack, Progress).
  - **Neurobiological Cognitive Sub-Processes**: Established `Dreamer` (offline REM hippocampal replay) and `Forgetter` (active molecular dissolution via Rac1/Cofilin) as autonomous sub-agents.
  - **Workflow Alignments**: Injected explicit cognitive mapping into `/memory` (Short-Term Encoding), `/story` (Prefrontal Waking Self), `/wake` (Neocortical Integration), and `/reflect` (Prediction Error Minimization).
  - **Strict Dissolution Boundaries**: Updated `/forget` and Forgetter to require a clean git worktree and a bespoke branch, ensuring that memory dissolution is a deliberate, diff-reviewable, and safe action.

- Brain Architecture & Cross-Repository Portability:
  - **Antigravity Brain Alignment**: Renamed `.agents/memory-bank/` to `.agents/brain/` across the entire codebase to match Google Antigravity harness patterns.
  - **Long-Term Memory Harmonization**: Renamed rule to `long-term-memory.md` and unified references to `decision-log.md` (episodic log) and Long-Term Memory throughout all workflows and agent prompts.
  - **Migration Automation**: Added `.agents/workflows/migrate-to-brain.md` providing scripted, safe cross-repository migration capabilities for other projects.

- Release v0.0.0.5 (Build 5) — Phase 4: TOTP Engine & Biometric Security Lifecycle:
  - **RFC 6238 TOTP Engine**: HMAC-SHA1/256/512 dynamic truncation, 6/8 digits, and Steam Guard support.
  - **Reactive Canvas Arc**: 60fps countdown Canvas timer with Cyan to Amber to Red dynamic interpolation.
  - **CameraX + ML Kit QR Scanner**: Barcode scanning with custom reticle and gallery picker fallback.
  - **Password Generator**: Cryptographic random generator supporting length, character sets, and passphrases.
  - **KeyStore Biometric Lifecycle**: Background auto-lock timeout and hardware biometric authentication challenge.
  - **Splash Theme Parity**: Pre-`super.onCreate()` splash install and ActionBar suppression.

## [0.0.0.6] - 2026-09-27 (Build 6)

### Added
- **System Autofill Framework & Architecture (Phase 5)**:
  - `ShellGuardAutofillService`: System-level AutofillService binding `android.permission.BIND_AUTOFILL_SERVICE` and configuration XML.
  - `AutofillStructureParser`: Resilient 4-tier ranked heuristic parsing of `AssistStructure` with 64-level recursion depth protection.
  - `DomainMatcher` & `UriMatchMode`: eTLD+1 multi-part ccTLD extraction, automatic IP/port home lab isolation, and `androidapp://` package support.
  - `AutofillAuthActivity`: Transparent biometric gate with `BiometricPrompt` and PIN fallback for locked vaults and Claw Re-Prompt items.
  - RemoteViews dropdown suggestions (`autofill_suggestion_item.xml`) and Android 11+ keyboard inline helper (`AutofillInlineHelper.kt`).
  - Bitwarden-parity TOTP auto-copy to sensitive clipboard with 30s background scrubbing timer.
  - Test suites: `DomainMatcherTest` and `AutofillStructureParserTest`.
- **Autofill System Settings Guidance & Smoothing (Phase 5.1)**:
  - `AutofillManagerHelper`: OS-level status queries (`hasEnabledAutofillServices()`) and one-tap deep-link intent generation (`Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE`).
  - `AutofillSettingsDialog`: Reef Modernist dialog with real-time provider status banner and lifecycle observer (`ON_RESUME`) for instant re-checks.
  - Integrated Autofill Settings trigger into `VaultDashboardScreen` top overflow menu.
- **Autofill Security Hardening & AutoSpill Defense (Phase 5.2)**:
  - AutoSpill Defense in `AutofillStructureParser`: Web domain context isolation preventing credential spill from embedded WebViews into hostile native host fields.
  - Multi-stage `CancellationSignal.isCanceled` evaluations across async coroutine boundaries in `ShellGuardAutofillService`.
  - Configured defensive `SaveInfo` generation (`SAVE_DATA_TYPE_PASSWORD`) enabling native form saving prompts on login/registration.
  - Expanded unit tests in `AutofillStructureParserTest` verifying WebView state tracking.

## [0.0.0.7] - 2026-09-27 (Build 7) — Hotfix 5.3: Bidirectional Sync Reconciliation & Dual Adversarial Hardening

### Added
- **Bidirectional Sync Reconciliation (`SyncRepository`)**: Complete push, pull, and reconciliation engine syncing local Room mutations with the central ShellGuard server.
- **Dual Adversarial Audit Pass**: Subjected sync and crypto engines to ruthless critic (`brutal_adversary`) and surgical hacker (`spectre_hacker`) audits, uncovering and hardening 7 critical edge cases.
- **Dedicated Adversarial Test Suite (`SyncReconciliationAdversarialTest`)**: 6 comprehensive unit tests asserting against concurrent sync dropping, health probe failure propagation, conflict-aware pull, tombstone retention, serverId re-key re-encryption, and fail-closed crypto retrieval.
- **Synthesized Meta-Rules (`meta-rules.md`)**: Codified 4 durable cross-session rules (`fail-closed-security-boundaries`, `two-phase-reconciliation-invariants`, `testable-platform-abstraction`, `bounded-sqlite-chunking`).
- **Self-Review Checklist v1 (`self-review-checklist.md`)**: 8-point pre-commit verification checklist.

### Fixed
- **Mutex Serialization**: Replaced `tryLock()` with `withLock` in `SyncRepository` to serialize requests and eliminate dropped syncs.
- **Zombie Item Resurrection**: Retained local tombstones until remote HTTP 200/204 confirmation.
- **Downstream Conflict Protection**: Excluded pending local IDs from downstream remote delta upserts.
- **SQLite 999 Parameter Evading**: Chunked batch pruning in 500-item chunks.
- **Fail-Closed Detail Retrieval**: Detail getters fail closed with `Result.failure`, blocking double-ciphertext corruption.

## [0.0.0.8] - 2026-10-03 (Build 8) — Hotfix 5.4: Web Interoperability & Secure Note Parity

### Added
- **Structural Envelope Validation (`ShellCryptionEngine.isEncryptedEnvelope`)**: Structural verification of JSON envelopes prior to AES-GCM decryption, preventing crashes on unencrypted payloads.
- **Secure Note Masking & Eye-Beside-Copy Cluster (`ItemDetailScreen`)**: Notes load masked by default with monospace bullet glyphs (`••••••••••••••••••••••••••••••••`) and "Tap or click eye to reveal" prompt, equipped with adjacent Eye toggle and Copy action buttons.
- **Biometric Re-Prompt Gating for Notes**: Enforced `state.reprompt` challenges before revealing or copying sensitive note content.
- **Login Item Notes Quick-Copy**: Added one-tap clipboard copy button to login item notes sections.
- **Redline 8 Ratification (`testOracle.md`)**: Formally codified the Masked Secret & Re-prompt Gating Invariant.

### Fixed
- **Web UI Empty JSON Array Deserialization**: Resolved `Unexpected JSON token at offset 0: Expected start of the object '{'. but had '[' instead` exception when loading items minted in the Web UI where `password_history` or `custom_fields` were stored as unencrypted empty JSON arrays (`"[]"`).
- **Detail Getter & Pull Sanitization (`SyncRepository`)**: Gracefully normalizes raw JSON arrays into empty collections while preserving fail-closed cryptographic boundaries.

### Changed
- **Test Oracle & Hardware Verification**: Full suite of 83 unit and Robolectric tests passing 100% green (`BUILD SUCCESSFUL in 3m 6s`), clean `./gradlew assembleDebug` APK generation, and live verified on physical Google Pixel (`sailfish`) hardware.

## [0.0.0.9] - 2026-10-04 (Build 9) — Phase 5: Context-Aware Autofill, Inline Chips & Add-Item Deep Linking

### Added
- **Context-Aware Locked Inline Suggestions (`ShellGuardAutofillService`)**: When the vault is locked and matching pearls exist for the active domain/subdomain, ShellGuard presents the clean domain string inline above the keyboard with a locked shell icon (🔒) and `"Unlock Vault"` subtitle, confirming site recognition without leaking sensitive plaintext titles or usernames.
- **Zero-Match "Add Item" Option Chip**: When 0 matching items exist for the active domain or package, ShellGuard exclusively offers an `"Add Item"` option chip inline.
- **Deep-Linked Item Form Pre-population (`MainActivity`)**: Registered intent-filter for `shellguard://app/form/` deep links; tapping `"Add Item"` launches `MainActivity` with `shellguard://app/form/NEW/PASSWORD/new?url=[encoded_domain]`, pre-filling the target URL and title in `ItemFormViewModel`.
- **Global LockScreen Overlay Architecture (`MainActivity`)**: Lifted `LockScreen` out of `NavHost` into a global top-level Compose overlay, preserving deep-linked backstacks, routes, and pre-populated state across biometric/PIN unlock.
- **Android 14+ Credential Provider Service Baseline (`ShellGuardCredentialProviderService`, `CredentialAuthActivity`)**: Established API 34+ Passkey and Credential Manager dual-stack foundation.

### Fixed
- **Null Boolean HTML Attributes Crash (`AutofillStructureParser`)**: Resolved crash when traversing WebView DOM nodes where boolean HTML attribute value pairs returned null, hardening parser stability on complex web login forms.
- **Autofill Fallback Flash Defect**: Eliminated translucent screen flash and activity drop by replacing generic authentication fallback with direct deep-linked `PendingIntent` execution.

### Changed
- **Test Oracle & Hardware Verification**: All 83 unit and Robolectric tests passing 100% green (`BUILD SUCCESSFUL in 2m 41s`), verified with `./gradlew assembleDebug` and live on-device testing on Google Pixel (`sailfish`) hardware.

## [0.0.0.10] - 2026-10-04 (Build 10) — Phase 6: Settings Hub, Security Controls & Web-Parity Backup Engine

### Added
- **Categorized Settings Architecture (`SettingsHubScreen`, `SettingsViewModel`)**: 6-section navigation hub powered by `androidx.datastore` (`SettingsRepository`) covering Appearance, Security, Sync, Autofill, Backup, and System Diagnostics.
- **Reef Modernist Theme Customization (`SettingsAppearanceScreen`)**: 6 bioluminescent accents (`REEF_DEFAULT`, `CYAN_VENT`, `PURPLE_SHELL`, `EMERALD_TRENCH`, `AMBER_FLARE`, `MONOCHROME`), dynamic Monet color toggles, Dark/Light/System theme modes, website favicon toggles, and compact view mode.
- **Server & Sync Controls (`SettingsSyncScreen`)**: Direct visibility into connected server endpoints, on-demand delta sync trigger with animated progress and status indicators, cellular sync restrictions, and zero-knowledge offline guarantees.
- **Interactive Security & Panic Purge Flow (`SettingsSecurityScreen`, `PanicPurgeCountdownScreen`)**: Granular auto-lock timeouts, dynamic screenshot protection (`FLAG_SECURE`), sensitive clipboard scrub timers, custom `CircularDialPicker` with trigonometric gesture tracking, and a fail-closed 4-step emergency purge cascade with a 3-ring pulsing Canvas countdown.
- **Web-Parity Backup Engine (`VaultBackupEngine.kt`)**: Refactored the backup export schema to use a unified polymorphic `items` JSON array instead of isolated object lists (`pearls`, `notes`, `sshKeys`), enabling 100% data import/export parity with ShellGuard Web's `ImportExportView`.
- **Sovereign ClawKey Backup Authorization (`SettingsBackupScreen`)**: Connected the `hu-` Sovereign ClawKey UI input field for HKDF-SHA256 active-key backup protection, complete with strict Base62 length validation (`^hu-[0-9a-zA-Z]{64}$`) and a fallback toggle for isolated device-only session key exports.
- **Bitwarden Format Ingestion & Deduplication**: Unencrypted Bitwarden JSON intake with pre-DAO fingerprint deduplication, preventing collision anomalies during migration.
- **Autofill Status & System Diagnostics (`SettingsAutofillScreen`, `SettingsAboutScreen`)**: System autofill provider status detection, one-tap Android settings launcher, keyboard inline suggestions toggle, Stage 8 heuristics preview, and complete Android 15/16 16 KB page-size compliance diagnostics.

### Changed
- **Test Oracle & Hardware Verification**: Full suite of 105 unit and Robolectric tests passing 100% green (`BUILD SUCCESSFUL in 3m 32s`), clean `./gradlew assembleDebug` APK generation, and verified test oracle parity across `SettingsRepositoryTest`, `SettingsViewModelTest`, and `VaultBackupEngineTest`.

## [0.0.0.11] - 2026-10-08 (Build 11) — Phase 7: Context-Aware Autofill Expansion & Blast-Radius Containment

### Added
- **5-Tier Confidence-Ranked Autofill Parser (`AutofillStructureParser.kt`)**:
  - Extracted `AutofillNode` interface and `parseNodes` entry point for deterministic JVM unit testing without Android `AssistStructure` IPC mocks.
  - Implemented 5-tier confidence ranking (`RANK_EXPLICIT_HINT = 1` to `RANK_PROXIMITY = 5`), HTML `<input type="email">` / `autocomplete` inspection, Android `InputType` email/web-email variation matching, preceding-editable-input proximity fallback, and negative exclusion filtering (`search`, `url_bar`, `omnibox`, `autocompletetextview`, `otp`, `totp`, `captcha`).
- **Option B Inline Chip Disambiguation (`AutofillInlineHelper.kt`)**:
  - Added `formatUnlockedChipSubtitle`, `maskUsername`, `extractCategoryOrTag`, and `resolveChipIcon` (zero-copy `Icon.createWithResource`) to disambiguate multi-account inline keyboard suggestions (`Work · lu***@company.com`) while preventing shoulder-surfing and Binder IPC bloat.
- **Autofill Structure Parser Unit Test Suite (`AutofillStructureParserTest.kt`)**:
  - Added 12 unit tests verifying confidence-tier precedence, container hijack rejection, password/username mutual exclusion, Co-Presence Gate enforcement, WebView AutoSpill isolation, and Option B subtitle formatting.

### Changed
- **Multi-Field Dataset Binding & 2-Step Login Support (`ShellGuardAutofillService.kt`, `AutofillAuthActivity.kt`)**:
  - Bound both `usernameId` (when non-blank) and `passwordId` across unlocked, locked, and `"Add Item"` datasets for simultaneous 1-tap login completion.
  - Enabled `"Add Item"` fallback and matched datasets on high-confidence Rank 1–3 username/email fields even when `passwordId == null`, supporting 2-step email-first login flows (such as `accounts.google.com`) while suppressing weak Rank 4/5 heuristic matches via the Co-Presence Gate.
- **GNU AGPL v3.0 License Alignment (`SettingsAboutScreen.kt`, `README.md`)**:
  - Updated license attribution in `SettingsAboutScreen.kt` and `README.md` badge to `GNU AGPL v3.0` matching root `LICENSE`.

### Fixed
- **Dynamic Version Footer (`SettingsHubScreen.kt`)**:
  - Replaced hardcoded `"v0.0.0.9 (Build 9)"` footer in `SettingsHubScreen.kt` with dynamic `BuildConfig.VERSION_NAME` and `BuildConfig.VERSION_CODE`.
- **Container Hijack & Omnibox Exclusion (`AutofillStructureParser.kt`)**:
  - Enforced `isEditableInputNode` and `isExcludedNonCredentialInput` (`autocompletetextview`, `url_bar`, `omnibox`) so parent `<form>`/`<div>`/`ViewGroup` layout containers and browser URL bars never hijack `usernameId`.
- **Password/Username Mutual Exclusion (`AutofillStructureParser.kt`)**:
  - Prevented password fields with composite identifiers (e.g., `id="login_password"`, `hint="User Password"`) from falling through into username heuristics and overwriting `usernameId` with `passwordId`.

### Security
- **Zero-Knowledge Inline Subtitle Masking (`AutofillInlineHelper.kt`)**: Eliminated raw plaintext username exposure on Android 11+ IME chips via Option B partial masking (`lu***@gmail.com`).
- **WebView AutoSpill & Host-Hijack Isolation (`AutofillStructureParser.kt`)**: Cleared outer native host view fields when entering a `webDomain` subtree so native host containers cannot siphon web credentials.

## [0.0.0.12] - 2026-10-12 (Build 12) — Stage 1: Server Parity (Encrypted Attachments & Multi-URI Bridge) & Stage 1.5 (In-Place Re-Auth)

### Added
- **Automated GitHub Actions Cloud CI & Verification (`.github/workflows/ci.yml`, `scripts/audit_docs_drift.py`)**: Headless Zulu JDK 17 cloud CI runner offloading 121 unit tests, documentation drift auditing, and debug APK compilation, eliminating local machine resource exhaustion.
- **Streaming Ktor Attachment Client**: High-throughput multipart upload and chunked streaming download endpoints for encrypted file attachments, bypassing memory buffering.
- **Hybrid File-System Vault Architecture (`AttachmentVaultManager`)**: Decoupled SQLite metadata storage from multi-megabyte ciphertext blobs, streaming encrypted files to `filesDir/vault_attachments/{id}.enc` to eliminate CWE-400 2MB `CursorWindow` crashes.
- **Dynamic Multi-URI Editor & Detail Display (`ItemFormScreen`, `ItemDetailScreen`)**: Multi-URI dynamic list editor with URI validation, per-URI copy and browser launch action buttons, and domain matching integration.
- **`androidapp://` Package Scheme Launcher (`ItemDetailScreen`)**: Native Android package launcher in `DetailUrlRow` resolving `androidapp://` URIs via `packageManager.getLaunchIntentForPackage`.
- **Encrypted Attachment Staging & Viewer Intent**: Attachment picker (`ActivityResultContracts.GetContent()`), staged file cards with typed metadata badges (`AttachmentItemDetail`), offline-first cached decryption, and safe viewer intent launcher protected against `ActivityNotFoundException`.
- **Cleartext HTTP Transport Warnings**: Amber transport security warning pills rendered below the URL bar in `GatewayScreen` and within the Connected Endpoint card in `SettingsSyncScreen` when unencrypted HTTP transport is configured.
- **Configurable Default URI Match Detection**: Persistent `defaultUriMatchMode` setting in `SettingsRepository` (DataStore), interactive preference selector in `SettingsAutofillScreen`, and automatic integration into `DomainMatcher`.
- **Physical Ciphertext Erasure on Panic Purge**: `SettingsViewModel.executePanicPurge()` invokes `appContainer.attachmentVaultManager.clearAll()`, guaranteeing complete destruction of `.enc` files on disk during emergency wipes.
- **Android FileProvider Declaration**: Added `res/xml/attachment_file_paths.xml` and registered FileProvider in `AndroidManifest.xml` under `${applicationId}.fileprovider`.
- **Vault Backup Schema Fidelity**: Added `attachments` JSON string support to `BackupVaultItem` in `VaultBackupEngine`, ensuring attachments survive export and import passes.

### Fixed
- **Room Entity Persistence Schema Mapping (`SyncRepository.kt`)**: Fixed critical bug where `savePearlDetail()` and `saveNoteDetail()` passed hardcoded `"[]"` for `attachments` and `uris` when constructing `VaultPearlEntity` and `SecureNoteEntity`, causing attachments and secondary URIs added post-creation during item edits to be lost upon saving.
- **Room Entity Deserialization in Detail Getters (`SyncRepository.kt`)**: Added `deserializeUris` and `deserializeAttachments` in `getPearlDetail()` and `getNoteDetail()` so existing items accurately load attached files and secondary URIs from the local database.
- **Dashboard Attachment Filter Chip**: Bound `UnifiedVaultItem.hasAttachments` to `PodFilter.ATTACHMENTS` in `VaultDashboardViewModel` and `VaultDashboardScreen`.

### Security
- **Decrypted Cache Purge Lifecycle (`AttachmentVaultManager.kt`)**: Implemented `clearDecryptedCache()` wiping `context.cacheDir/decrypted_attachments/` on application cold boot (`ShellGuardApp`), session lock and logout (`VaultDashboardViewModel`), and emergency wipe (`SettingsViewModel`).
- **Biometric Claw Re-Prompt Gate on Attachments (`ItemDetailScreen.kt`)**: Wrapped `onOpenAttachment` with biometric verification when `state.reprompt == true`, preventing unauthorized decryption of sensitive files on unlocked devices.
- **Path Traversal Defense & MIME Type Fallback (`ItemDetailViewModel.kt`)**: Wrapped attachment filenames in `File(fileName).name` and dynamically resolved missing MIME types via Android `MimeTypeMap`.
- **Systemic Transport Invariants Codified**: Codified anti-theatre transport invariants into `.agents/rules/android-development.md` §5 and `systemPatterns.md`, warning against unprotected `SHA-256(hu-)` transmission and naked metadata leakage on cleartext HTTP.
- **Stage 1.5 In-Place Vault Re-Authentication & PBKDF2-SHA256 PIN Unlock**:
  - `PinAuthManager`: 100k-iteration PBKDF2-SHA256 derivation with 16-byte random salt, constant-time `MessageDigest.isEqual` verification, and 5-attempt rate-limiting lockout counter (30s backoff).
  - `EncryptedDeviceVault`: Decoupled session persistence zeroizing volatile RAM keys on lock while preserving hardware KeyStore wrapped secrets for instant in-place rehydration without dropping active sessions.
  - `LockScreen` & `PinPadView`: Tactile 62dp keypad, masked animated dots, attempt lockout warning, Master Key modal, and unified scrollable layout.
  - `SettingsSecurityScreen`: Unlock method selector (`BIOMETRIC`, `PIN`, `MASTER_KEY`) and PIN configuration dialog.
  - `PinAuthManagerTest`: 6 Robolectric unit tests expanding test suite to 121 tests 100% green.

### Governance & Workflow Hardening
- **Pre-Draft Alignment Artifact Gate (`draft-release.md`, `walk-the-docs.md`, `deep-plan.md`)**: Mandated interactive analysis artifacts covering discovered drift, alignment targets, concrete diffs, and sequential roll-off execution checklists prior to release drafting or major branch merges.
- **Single Active Root Manifest Invariant (`docs-hygiene.md`, `draft-release.md`)**: Enforced strictly one active version manifest at repository root (`RELEASE-vX.Y.Z.N.md`) alongside store notes, pruning historical manifests to maintain clean storefronts and zero broken links.
- **Subagent PR & Dual-Branch Merge Rollout Protocol (`git-hygiene.md`)**: Formally codified the 5-step integration sequence for merging external subagent PRs alongside downstream lead feature branches.

## [0.0.0.20] - 2026-11-15 (Build 20 — Stage 2)

### Added & Fixed
- **Sync Bridge & Mutation Hardening (`#13`, `#22`)**: Defaulted `owner_uuid = ""` on `PearlDto`/`SecureNoteDto`/`SshKeyDto` with `ownerUuid` Room projection fallback, isolated per-domain pulls in `database.withTransaction`, serialized `deleteItem()` with `syncMutex`, hardened `pushPendingChanges()` re-keying and `409 Conflict` fallback, added `password_history` to `CreateVaultItemRequest`, and bumped Room to `v2` (`MIGRATION_1_2`) with `parent_id`/`parent_type` attachment linkage.
- **Zero-Clipboard SAF Vault Import (`#23`)**: Replaced raw JSON paste in `SettingsBackupScreen` with `ActivityResultContracts.OpenDocument` + `importVaultBackupFromStream` (25 MB cap).
- **Attachment SAF Download-Only Flow (`#24`)**: Removed `View` (`ACTION_VIEW` + `cacheDir/decrypted_attachments/` plaintext write) in favor of `ActivityResultContracts.CreateDocument` streaming and non-destructive `Toast` errors, covered by `ItemDetailViewModelTest.kt`.
- **Ergonomics & Security (`#14`, `#22`)**: Upgraded interactive touch targets to `>= 48.dp`, added tactile copy/reveal haptics, and sanitized `VaultDashboardViewModel` sync error messages (CWE-532).
- **Verification**: 136/136 unit & Robolectric tests passing on Cloud CI (Run `43771352373`).

## [0.0.0.31] - 2026-11-22 (Build 31) — Hotfix: First-Class Identity Vault Items & Backup/Bitwarden Import Parity
- Added `VaultItemDomain.IDENTITY`, `IdentityDetail`, and `IdentityFieldMapper` projecting 18 structured Identity attributes over `VaultPearlEntity(type = "identity")` (#35, PR #36).
- Implemented `CustomFieldWireSerializer` emitting Web-canonical `name` + lowercase `type` (`text|hidden|checkbox|linked`) with backward fallback for legacy Mobile `label` + uppercase enum values.
- Hardened `VaultBackupEngine` with `coerceInputValues = true`, v1.0 `SHELLGUARD_PLAIN` format detection (`"items"`), and full Bitwarden `type: 1..5` (including `type: 4` Identity) ingestion.
- Extracted modular `IdentityFormSection.kt` and `IdentityDetailSection.kt` UI composables with masked `SSN`/`Passport Number`/`License Number` and Claw Re-Prompt enforcement; 155/155 tests green on Cloud CI.

## [0.0.0.32] - 2026-12-05 (Build 32) — Hotfix: Fail-Closed Device Vault, Attachment Parent Linkage & Batch Delete Sync
- Removed cleartext `SharedPreferences` fallback in `EncryptedDeviceVault.kt` in favor of fail-closed `SecurityException` + `DeviceVault` interface & `FakeDeviceVault` test double (PR #6, PR #38).
- Passed `parentId`, `parentType`, and `category` in `ItemFormViewModel.stageAttachment()` for `POST /api/attachments` parity (PR #37).
- Replaced N+1 pending-delete `deleteById()` loops in `SyncRepository.pushPendingChanges()` with batched `deleteBatch()` (PR #8); 157/157 tests green on Cloud CI.
