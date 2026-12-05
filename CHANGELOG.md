# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [0.0.0.32] - 2026-12-05 (Build 32) — Hotfix: Fail-Closed Device Vault, Attachment Parent Linkage & Batch Delete Sync
### Added
- **`DeviceVault` Interface & `FakeDeviceVault` (`DeviceVault.kt`, `FakeDeviceVault.kt`)**: Decoupled `PinAuthManager`, `VaultLockManager`, `SyncRepository`, `VaultBackupEngine`, `AppContainer`, and unit tests from concrete `EncryptedDeviceVault` for isolated Robolectric testing without hardware KeyStore (PR #6, PR #38).

### Changed
- **Batched Pending-Delete Sync (`SyncRepository.kt`)**: Replaced N+1 per-item `deleteById()` Room queries in `pushPendingChanges()` (Pearls, Notes, SSH Keys) with `.chunked(500).forEach { deleteBatch(...) }` (PR #8).

### Fixed
- **Attachment Parent Linkage (`ItemFormViewModel.kt`)**: Passed `parentId = state.id`, `parentType` (`"password"` | `"identity"` | `"note"` | `"key"`), and `category` from `stageAttachment()` to `SyncRepository.stageAttachment()` so `POST /api/attachments` receives valid parent references (PR #37).

### Security
- **Fail-Closed `EncryptedDeviceVault` (`EncryptedDeviceVault.kt`)**: Removed the cleartext `SharedPreferences` fallback (`shellguard_device_vault_test`); `EncryptedSharedPreferences.create()` failures now throw a fail-closed `SecurityException` (PR #6, PR #38).

### Verified
- **Cloud CI Test Suite**: **157/157 unit and Robolectric tests passing green** on GitHub Actions (`Continuous Integration & Verification`, Run `47524885967`).

## [0.0.0.31] - 2026-11-22 (Build 31) — Hotfix: First-Class Identity Vault Items & Backup/Bitwarden Import Parity
### Added
- **First-Class Identity Vault Items (`VaultDomainModels.kt`, `IdentityFieldMapper.kt`, `SyncRepository.kt`)**: Added `VaultItemDomain.IDENTITY`, `IdentityDetail` with 18 structured personal/contact/address/identification fields + computed `Full Name` & `Location`, bidirectional projection over `VaultPearlEntity(type = "identity")` (`AAD = vault_pearls_custom:<id>`), and `getIdentityDetail` / `saveIdentityDetail` / `deleteItem` repository support (#35, PR #36).
- **Modular Identity Reef UI (`IdentityFormSection.kt`, `IdentityDetailSection.kt`, `VaultDashboardScreen.kt`)**: Added `PodFilter.IDENTITIES`, 4th Speed-Dial FAB option (`Identity`), blue Identity card badge, structured form sections with `KeyboardOptions(autoCorrectEnabled = false)`, and detail cards with masked `SSN`/`Passport Number`/`License Number` and Claw Re-Prompt enforcement (#35, PR #36).
- **Bitwarden 5-Type Ingestion (`VaultBackupEngine.kt`)**: Added `BitwardenIdentity`, `BitwardenCard`, and `BitwardenSshKey` DTOs and full ingestion for Bitwarden `type: 4` (Identity), `type: 3` (Card), and `type: 5` (SSH Key) exports alongside Logins (`1`) and Secure Notes (`2`) (#35, PR #36).

### Changed
- **Web-Canonical `CustomField` Wire Serialization (`CustomField.kt`)**: Implemented `CustomFieldWireSerializer` (`KSerializer<CustomField>`) emitting `{ id, name, value, type: "text"|"hidden"|"checkbox"|"linked" }` while accepting both `"name"` and legacy `"label"` + case-insensitive/numeric field types during deserialization (#35, PR #36).

### Fixed
- **ShellGuard v1.0 Plaintext Backup Format Detection (`VaultBackupEngine.kt`, `SettingsViewModel.kt`)**: Fixed `detectBackupFormat()` so v1.0 ShellGuard plaintext backups (`"app": "ShellGuard Vault Backup"`, `"ownerUuid"`, `"items"`) are recognized as `SHELLGUARD_PLAIN` instead of falling through to `BITWARDEN_JSON` (#35, PR #36).
- **Null-Safe Backup & Bitwarden JSON Decoding (`VaultBackupEngine.kt`)**: Enabled `coerceInputValues = true` and `isLenient = true` on `VaultBackupEngine.json` so explicit `null` properties (`"fields": null`, `"uris": null`, `"folders": null`, `"url": null`) never throw `JsonDecodingException`, and fixed Bitwarden login `uris` serialization to `List<String>` (#35, PR #36).

### Verified
- **Cloud CI Test Suite**: **155/155 unit and Robolectric tests passing green** on GitHub Actions (`Continuous Integration & Verification`, Run `45097694988`).

## [0.0.0.30] - 2026-11-18 (Build 30) — Stage 3: Security Lifecycle, Biometrics & Offline Resilience
### Added
- **2-Tab Reef Navigation & Speed-Dial FAB (`MainActivity.kt`, `VaultDashboardScreen.kt`)**: Streamlined navigation into a route-gated 2-tab bar (`Vault` | `Settings`), 3-domain `+` Speed-Dial FAB, Pull-to-Refresh wired to `SettingsRepository.pullToRefreshEnabled`, Back-to-Lock exit gate, and `VaultTaskCleanupService` Recents-swipe lock (#26, PR #33).
- **Stage 3 Adversarial & Physics Test Suites (`CircularDialPickerTest.kt`, `VaultLockManagerTest.kt`, `ShellCryptionEngineTest.kt`, `SyncReconciliationAdversarialTest.kt`)**: Added polar coordinate boundary tests, process-death/clock-rollback lock tests, 10-domain (90-pair) cross-namespace AAD swap tests, and Airplane Mode offline CRUD + cold-restart + reconnect flush tests (#15, #16).

### Changed
- **PIN Keypad & Circular Dial Polish (`PinPadView.kt`, `LockScreen.kt`, `CircularDialPicker.kt`)**: Added spring press scale + `ReefPink` border states, animated dot fills, stable-height `Verifying PIN...` state, 12 o'clock drag boundary clamping, 5s/15s haptic snap ticks, `48.dp` stepper targets, and clickable `Default: 15s` reset (#16).
- **Off-Main-Thread PBKDF2 & Client Pooling (`PinAuthManager.kt`, `AppContainer.kt`)**: Offloaded 100k-round PBKDF2 PIN setup/verify off Main thread and cached `ShellGuardClient` instances (PR #30, #32).

### Fixed
- **Panic Purge Countdown Race & Cascade Hardening (`PanicPurgeCountdownScreen.kt`, `SettingsViewModel.kt`, `EncryptedDeviceVault.kt`)**: Fixed DataStore `.onStart` 15s countdown race, moved 4-step purge cascade onto `Dispatchers.IO` with synchronous `.commit()`, and evicted cached Ktor client (#16).
- **Clock-Rollback & Cold-Start Lock Gate (`VaultLockManager.kt`)**: Hardened `onAppForegrounded` against negative elapsed time (`elapsed < 0L`) and resolved `UnlockMethod` DataStore race (#15, PR #31).
- **Attachment Base64 Interop (`SyncRepository.kt`)**: Normalized Web Data URI / UTF-8 attachment payloads during decryption (PR #27).

### Verified
- **Cloud CI Test Suite**: **152/152 unit and Robolectric tests passing green** on GitHub Actions (`Continuous Integration & Verification`).
- **Physical Hardware**: Verified on Google Pixel (`sailfish`) over wireless TLS ADB.

## [0.0.0.20] - 2026-11-15 (Build 20) — Stage 2: Sync Bridge Resilience, SAF Import & Ergonomic Form Polish
### Added
- **SAF File-Upload Vault Import (`SettingsBackupScreen.kt`, `SettingsViewModel.kt`)**: Replaced raw JSON clipboard-paste import with `ActivityResultContracts.OpenDocument` + bounded `InputStream` reading (`importVaultBackupFromStream`), preventing vault secrets from hitting the system clipboard (#23).
- **Room Schema Migration 1→2 & Attachment Parent Linkage (`ShellGuardDatabase.kt`, `SecureAttachmentEntity.kt`, `ShellGuardClient.kt`)**: Added `parent_id` and `parent_type` columns with `MIGRATION_1_2` and multipart upload support (#13).
- **Retryable Sync Error Banner & Haptic Copy (`VaultDashboardScreen.kt`, `ItemDetailScreen.kt`)**: Added a dismissible/retryable sync error banner and `LocalHapticFeedback` on clipboard copy (#22, #14).

### Changed
- **Accessible Touch Targets (`>= 48.dp`)**: Upgraded `PodFilter` chips, dashboard/settings top-bar `IconButton`s, detail action row buttons, TOTP copy button, and secondary URL controls to `>= 48.dp` (#14).
- **Password History Push Parity (`ShellResponse.kt`, `SyncRepository.kt`)**: Added `password_history` to `CreateVaultItemRequest` (#13).

### Fixed
- **Sync Bridge Deserialization & Mutation Edge Cases (`ShellResponse.kt`, `SyncRepository.kt`)**: Defaulted `owner_uuid = ""` on `PearlDto`/`SecureNoteDto`/`SshKeyDto` with `ownerUuid` fallback, isolated per-domain pulls inside `database.withTransaction`, serialized `deleteItem()` with `syncMutex`, and hardened server-ID re-keying + `409 Conflict` recovery (#22, #13).

### Security
- **Sanitized UI Sync Errors (CWE-532)**: Replaced raw `exception.message` rendering in `VaultDashboardViewModel` with sanitized user-facing error descriptors (#22).
- **Attachment Download-Only Flow & Zero Cache Spill (`ItemDetailScreen.kt`, `ItemDetailViewModel.kt`)**: Removed the `View` button, `Intent.ACTION_VIEW` external launcher, and `cacheDir/decrypted_attachments/` plaintext disk writes; replaced with an Android SAF (`CreateDocument`) **Download**-only action and non-destructive `Toast` error handling (#24).

### Verified
- **Cloud CI Test Suite**: **136/136 unit and Robolectric tests passing green** on GitHub Actions (`Continuous Integration & Verification`).

## [0.0.0.14] - 2026-10-19 (Build 14) — Security & Transport Sovereignty Hotfix
### Added
- **Consent-Gated Self-Signed TLS Trust Model (`KtorClientProvider.kt`, `GatewayScreen.kt`)**: Added an in-app user consent toggle (`trustSelfSignedCerts`) for homelab self-hosted HTTPS endpoints, enabling users to connect to self-signed deployments without forcing CA certificates into Android OS root stores.
- **Physical Glass Verification Suite (`on_glass_pixel_verification_2026_10_19.md`)**: Conducted live on-glass verification on physical Google Pixel (`lineage_sailfish`) over wireless TLS ADB, verifying layout, responsive toggle animation, amber warning indicator (`⚠️ Strict HTTPS validation disabled.`), and protocol switching.

### Changed
- **Roadmap Realignment (Option 1 Decade Intervals)**: Re-versioned future roadmap stages with 10-build buffer intervals (`v0.0.0.20` Stage 2, `v0.0.0.30` Stage 3, `v0.0.0.40` Stage 4, `v0.0.1.0 Build 50` Structural Completion) to accommodate intermediate bugfix releases.

### Fixed
- **GatewayScreen Box Stacking Layout Defect (`GatewayScreen.kt`)**: Fixed Compose layout defect where the self-signed consent row stacked directly over the segmented URL bar. Reordered the row into the scrollable `Column` container with an accessible `≥ 48dp` touch target (`heightIn(min = 48.dp)`).

### Security
- **CWE-532 Sensitive Information Logging Redaction (`ShellGuardClient.kt`)**: Redacted raw unparseable 400 Bad Request error response bodies from log outputs to eliminate credential or plaintext leakage into logcat/telemetry.
- **Fail-Closed Default TLS**: Self-signed certificate trust defaults to `false`; standard platform CA certificate validation is strictly enforced unless the user explicitly acknowledges and toggles self-signed trust for HTTPS connections.

## [0.0.0.13] - 2026-10-17 (Build 13) — Stage 2: Mental Flow & Search Ergonomics (Sub-16ms Indexing & Cold-Start Resilience)
### Added
- **In-Memory Sub-16ms Tokenized Search (`VaultDashboardViewModel.kt`)**: Implemented pre-indexed tokenized search across all vault items with 80ms debouncing, achieving sub-16ms frame times across 150+ items without UI stutter.
- **Search Bar Reset & Empty State Recovery (`VaultDashboardScreen.kt`)**: Added an explicit "Clear Search Filter" action button on empty search results and soft-keyboard dismiss on Search/Enter.
- **Tier 1 & Tier 2 Repository Knowledge Store (`AGENTS.md`, `.jules/KNOWLEDGE.md`)**: Codified system invariants and empirical learnings across root `AGENTS.md` and `.jules/KNOWLEDGE.md`, deprecating legacy `.jules/JULES.md`.
- **Cold-Start & Search Benchmark Test Suite (`VaultDashboardViewModelTest.kt`)**: Added tests verifying sub-16ms benchmark execution across 150 items, offline health probe suppression, and post-lock search query zeroization.

### Changed
- **Test Suite Expansion**: Test oracle expanded from 121 to **127 unit and Robolectric tests passing 100% green** on Cloud CI.
- **Offline Probe Suppression**: Suppressed false network health probe alerts in `VaultDashboardViewModel` when valid cached items exist in Room SQLite memory.

### Security
- **OWASP M1 IME Keyboard Hardening (`VaultDashboardScreen.kt`)**: Enforced `KeyboardOptions(autoCorrect = false, capitalization = None, imeAction = Search)` on search inputs to prevent third-party keyboards from harvesting decrypted search terms.
- **OWASP M2 Post-Lock Heap Drop (`VaultDashboardViewModel.kt`)**: Actively zeroizes active search queries and resets pod selection in `lockVault()` so decrypted search tokens do not linger in volatile heap memory.
- **Gateway Key Pre-Fill Guard (`GatewayViewModel.kt`)**: Barricaded `clawKey` pre-population to validate genuine `hu-` sovereign key format, preventing 64-character SHA-256 hash pre-fills from triggering false login failures.

## [0.0.0.12] - 2026-10-12 (Build 12) — Stage 1: Full Server Parity (Encrypted Attachments & Multi-URI Bridge) & Stage 1.5 (In-Place Re-Auth & PIN Unlock)
### Added
- **Automated GitHub Actions Cloud CI & Verification (`.github/workflows/ci.yml`)**: Continuous integration workflow running headless Zulu JDK 17, documentation drift validation, 121 unit/Robolectric tests, and debug APK compilation in the cloud with artifact retention, eliminating local development machine build strain.
- **Deterministic Documentation Drift Auditor (`scripts/audit_docs_drift.py`)**: Sub-second Python verification gate asserting that version codes, Play Store release notes character limits (< 500 chars), supported versions, and relative markdown links 100% bow to code reality.
- **PBKDF2-SHA256 Vault PIN Authentication (`PinAuthManager.kt`, `PinPadView.kt`)**: 100,000-iteration PBKDF2-SHA256 PIN hashing with 16-byte cryptographically secure random salt, constant-time `MessageDigest.isEqual` comparison to prevent timing attacks, rate-limiting lockout counter (5 failed attempts trigger 30-second backoff), and masked dot visualizer with tactile haptic feedback.
- **In-Place Vault Re-Authentication (`LockScreen.kt`, `LockViewModel.kt`)**: Replaced blocking full-logout lock screen with responsive in-place unlocking supporting Biometrics, PIN entry, and fallback Master Sovereign Key (`hu-`) modal without terminating active session tokens, losing form state, or resetting navigation.
- **Decoupled Session Persistence Pattern (`EncryptedDeviceVault.kt`)**: Separated ephemeral in-memory shell key destruction (`zeroizeMemory()`) from sealed hardware KeyStore storage, enabling instant vault rehydration upon PIN or biometric verification while preserving session network authorization.
- **Security Settings Unlock Mode Selector (`SettingsSecurityScreen.kt`, `SettingsViewModel.kt`)**: Added interactive Unlock Method selection (Biometrics, PIN, Master Key), PIN setup/change dialog with 4-to-8 digit validation, and lockout attempt resets.
- **PinAuthManager Robolectric Unit Test Suite (`PinAuthManagerTest.kt`)**: 6 unit tests validating PIN setup, verification, incorrect attempt tracking, lockout enforcement, attempt resets, and PIN clearing.
- **Hybrid File-System Vault (`AttachmentVaultManager.kt`)**: Streaming ciphertext file storage offloading payloads into private app storage (`context.filesDir/vault_attachments/{id}.enc`), eliminating SQLite 2MB `CursorWindowAllocationException` risks while maintaining Room metadata indexing in `SecureAttachmentDao`.
- **Encrypted Multipart Streaming Network Engine (`ShellGuardClient.kt`)**: Implemented `POST /api/attachments` multipart chunked streaming upload with byte progress callbacks, `GET /api/attachments` metadata retrieval, `GET /api/attachments/:id/file` 1MB buffered streaming download, and `DELETE /api/attachments/:id`.
- **Dynamic Multi-URI Dynamic Editor (`ItemFormScreen.kt`)**: Dynamic list builder supporting multiple login URLs per password entry (`vault_pearls.uris`), matching Bitwarden and ShellGuard Web specification.
- **Biometric-Gated Attachment Viewer & Share Engine (`ItemDetailScreen.kt`, `ItemDetailViewModel.kt`)**: File detail card rendering filename, byte size, extension icon badge, and tap-to-view/share actions backed by `FileProvider` (`res/xml/attachment_file_paths.xml`) and gated behind biometric Claw Re-Prompt challenges.
- **Native Android App Launcher Scheme (`androidapp://`)**: Seamless package launcher resolving `androidapp://<package_name>` URIs to launch native installed Android applications via `PackageManager.getLaunchIntentForPackage`.
- **Systemic Cleartext HTTP Transport Warnings (`GatewayScreen.kt`, `SettingsSyncScreen.kt`)**: Prominent amber warning banners informing users of plaintext transport risks when connecting to local home lab servers without TLS armor.

### Changed
- **Test Oracle & Hardware Verification**: Expanded unit test suite from 115 to **121 unit and Robolectric tests passing 100% green** (`BUILD SUCCESSFUL in 7m 41s`), verified live on physical Google Pixel (`sailfish`) hardware across PIN setup, attempt lockout warnings, instant in-place PIN unlock, and Master Key modal unlock.
- **Ergonomic Layout for Compact Viewports (`LockScreen.kt`)**: Relocated Logout action inside unified scrollable column and calibrated `PinPadView` button sizes to 62dp, preventing button overlap on 16:9 / 18:9 mobile form factors.
- **DefaultAppContainer DI Integration**: Wired `AttachmentVaultManager` as an application-scoped singleton in `AppContainer` and `DefaultAppContainer`.

### Fixed
- **Room Persistence of Attachments & Secondary URIs (`SyncRepository.kt`)**: Corrected data-drop defect where saving edited Pearls and Notes hardcoded `"[]"` for `attachments` and `uris`, restoring full bidirectional serialization and deserialization across database and network boundaries.
- **Plaintext Decrypted Cache Leak (`AttachmentVaultManager.clearDecryptedCache`)**: Enforced deterministic deletion of temporary plaintext files in `context.cacheDir/decrypted_attachments/` across cold start (`ShellGuardApp.onCreate`), user logout (`VaultDashboardViewModel.logout`), and emergency wipe (`SettingsViewModel.executePanicPurge`).
- **Filenames Path Traversal Sanitization**: Stripped directory traversal sequences (`..`, `/`, `\`) from attachment filenames before creating files on the Android filesystem.

### Security
- **Biometric Claw Re-Prompt Gate on Attachments**: Barricaded attachment opening behind `performSensitiveAction()` so items requiring sensitive biometric re-prompt cannot leak decrypted files to external viewing intents without biometric re-authentication.
- **Panic Purge Disk Scrubbing**: Integrated `AttachmentVaultManager.clearAll()` into `SettingsViewModel.executePanicPurge()` to permanently delete all encrypted attachments and temporary decrypted cache during an emergency wipe.

## [0.0.0.11] - 2026-10-08 (Build 11) — Phase 7: Context-Aware Autofill Expansion & Blast-Radius Containment
### Added
- **5-Tier Confidence-Ranked Autofill Parser (`AutofillStructureParser.kt`)**: Extracted `AutofillNode` abstraction and `parseNodes` traversal entry point with 5-tier confidence ranking (`RANK_EXPLICIT_HINT = 1` through `RANK_PROXIMITY = 5`), HTML `<input type="email">` / `autocomplete` inspection, Android `InputType` email/web-email variation matching, preceding-editable-input proximity fallback, and negative exclusion filtering (`search`, `url_bar`, `omnibox`, `autocompletetextview`, `otp`, `totp`, `captcha`).
- **Option B Inline Chip Disambiguation (`AutofillInlineHelper.kt`)**: Added `formatUnlockedChipSubtitle`, `maskUsername`, `extractCategoryOrTag`, and `resolveChipIcon` (zero-copy `Icon.createWithResource`) to disambiguate multi-account inline keyboard suggestions (`Work · lu***@company.com`, `lu***@gmail.com`) without exposing raw usernames or exceeding Android Binder IPC limits.
- **Autofill Structure Parser Unit Test Suite (`AutofillStructureParserTest.kt`)**: Added 12 unit tests covering all 5 confidence tiers, container hijack defense, password/username mutual exclusion, Co-Presence Gate suppression, WebView AutoSpill isolation, and Option B subtitle formatting.

### Changed
- **Test Oracle & Physical Hardware Verification**: Expanded test suite to 114 unit and Robolectric tests passing 100% green (`BUILD SUCCESSFUL`), verified live on physical Google Pixel (`sailfish`) across SimpleLogin (Option B chip + simultaneous 2-field fill) and Google Sign-In (2-step email-first `"Add Item · accounts.google.com"` chip).

### Fixed
- **Container Hijack & Omnibox Defense (`isEditableInputNode`, `isExcludedNonCredentialInput`)**: Prevented parent `<form>`, `<div>`, and `ViewGroup` layout containers with login-related IDs as well as browser `AutoCompleteTextView` URL bars from capturing `usernameId` and breaking autofill text injection.
- **Password/Username Mutual Exclusion**: Prevented password fields with composite identifiers (e.g., `id="login_password"`, `hint="User Password"`) from falling through into username heuristics and overwriting `usernameId` with `passwordId`.
- **Simultaneous Multi-Field Binding & 2-Step Login Support (`ShellGuardAutofillService.kt`, `AutofillAuthActivity.kt`)**: Bound both `usernameId` (when non-blank) and `passwordId` across unlocked, locked, and `"Add Item"` datasets for simultaneous 1-tap login completion, while permitting explicit Rank 1–3 email/username fields to trigger inline chips and `"Add Item"` on 2-step email-first login flows (`accounts.google.com`).
- **Dynamic Version Footer & GNU AGPL v3.0 License Alignment (`SettingsHubScreen.kt`, `SettingsAboutScreen.kt`, `README.md`)**: Replaced hardcoded `"v0.0.0.9 (Build 9)"` footer in `SettingsHubScreen.kt` with dynamic `BuildConfig.VERSION_NAME` and `BuildConfig.VERSION_CODE`, and aligned license attribution to `GNU AGPL v3.0`.

### Security
- **Co-Presence Blast-Radius Gate & AutoSpill Reset (`AutofillStructureParser.kt`)**: Suppressed weak Rank 4/5 substring username heuristics when `passwordId == null` to eliminate false-positive keyboard chip spam on non-login screens, and enforced state reset upon entering a WebView (`webDomain != null`) so outer native host views cannot leak into WebView credential datasets.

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

## [0.0.0.7] - 2026-09-27 (Build 7) — Hotfix 5.3: Bidirectional Sync Reconciliation & Dual Adversarial Hardening
### Added
- **Bidirectional Sync Reconciliation (`SyncRepository`)**: Complete push, pull, and reconciliation engine syncing local Room mutations (creations, edits, deletions) with the central ShellGuard server.
- **Dual Adversarial Audit Pass**: Subjected sync and crypto engines to ruthless infrastructure critic (`brutal_adversary`) and surgical cryptologist hacker (`spectre_hacker`) audits, uncovering and hardening 7 critical edge cases.
- **Dedicated Adversarial Test Suite (`SyncReconciliationAdversarialTest`)**: 6 comprehensive unit tests asserting against concurrent sync dropping, health probe failure propagation, conflict-aware pull, tombstone retention, serverId re-key re-encryption, and fail-closed crypto retrieval.
- **Synthesized Meta-Rules (`meta-rules.md`)**: Codified 4 durable cross-session architectural rules (`fail-closed-security-boundaries`, `two-phase-reconciliation-invariants`, `testable-platform-abstraction`, `bounded-sqlite-chunking`).
- **Self-Review Checklist v1 (`self-review-checklist.md`)**: 8-point pre-commit verification checklist mapping to the 5 core error taxonomy categories.

### Fixed
- **Mutex Serialization**: Replaced `syncMutex.tryLock()` with `syncMutex.withLock` to serialize sync requests and eliminate silent dropped syncs caused by overlapping probes.
- **Zombie Item Resurrection**: Retained local `PENDING_DELETE` tombstones until remote HTTP 200/204 response is confirmed, preventing un-deleted server records from resurrecting on delta pulls.
- **Downstream Conflict Protection**: Excluded local `PENDING_SYNC` and `PENDING_DELETE` IDs from downstream remote delta upserts to prevent overwriting fresh local edits.
- **SQLite 999 Parameter Limit Evading**: Implemented batch pruning in 500-item chunks (`chunked(500)`) via local vs remote ID set differences in `VaultPearlDao`, `SecureNoteDao`, and `SshKeyDao`.
- **Server ID Re-Key Re-Encryption**: Automatically re-encrypts ciphertext under `{domain}:{serverId}` and pushes an update when the server assigns a new identifier.
- **Fail-Closed Detail Retrieval**: Detail getters (`getPearlDetail`, `getNoteDetail`, `getSshKeyDetail`) fail closed with `Result.failure` on decryption errors, preventing raw JSON ciphertext exposure and double-ciphertext database corruption.
- **Headless Network Mocking**: Added `initialOnlineOverride` and `setOnlineForTesting` in `ConnectivityMonitor` to prevent Robolectric's null network capabilities from falsely short-circuiting sync into offline mode.

### Changed
- **Test Oracle & Hardware Verification**: 18 remote & adversarial unit tests passing (`BUILD SUCCESSFUL`), and clean `./gradlew assembleDebug` APK generation.

## [0.0.0.6] - 2026-09-27 (Build 6) — Phase 5: Android Autofill Framework, AutoSpill Defense & Adversary Remediations
### Added
- **System-Level Autofill Service (`ShellGuardAutofillService`)**: System service extending Android `AutofillService` with `BIND_AUTOFILL_SERVICE` and metadata configuration.
- **Resilient Form Parser (`AutofillStructureParser`)**: 4-tier ranked heuristic detection (hints ➔ HTML attributes ➔ input types ➔ ID/content description heuristics) with 64-level tree recursion ceiling.
- **AutoSpill & WebView Isolation Defense**: Web domain hierarchy propagation in `AutofillStructureParser` ensuring credentials inside WebViews are strictly isolated from hostile native host fields (mitigating Black Hat 2023 AutoSpill CWE-200 / CWE-1021).
- **Domain Matcher & Home Lab Port Isolation (`DomainMatcher`, `UriMatchMode`)**: eTLD+1 multi-part ccTLD extraction (`co.uk`, `com.au`), automatic promotion of `BASE_DOMAIN` to `EXACT` host/port matching for IP addresses/localhost, and strict two-way `androidapp://` package matching.
- **Transparent Biometric Gate (`AutofillAuthActivity`)**: Lightweight `FragmentActivity` gate with `BiometricPrompt` and PIN fallback for locked vaults and Claw Re-Prompt items.
- **Bitwarden-Parity TOTP Auto-Copy**: Automatically copies TOTP verification codes to sensitive clipboard (`EXTRA_IS_SENSITIVE = true`) with a 30s background scrubbing timer.
- **Autofill System Settings Guidance (`AutofillManagerHelper`, `AutofillSettingsDialog`)**: Native provider status inspection (`hasEnabledAutofillServices()`), one-tap deep-link intent (`Settings.ACTION_REQUEST_SET_AUTOFILL_SERVICE`), and dialog with dynamic `ON_RESUME` refresh in `VaultDashboardScreen`.
- **Responsive Cancellation & Defensive SaveInfo**: Evaluates `cancellationSignal.isCanceled` across coroutine boundaries and builds `SaveInfo(SAVE_DATA_TYPE_PASSWORD)` for registration/login capture.
- **Adversary Sub-Agent (`.agents/agents/adversary/`)**: 30-year veteran cryptologist sub-agent persona codified for ruthless adversarial audits.

### Fixed
- **Fail-Closed Decryption Security**: Replaced dangerous fallback that emitted raw ciphertext strings (`pearl.secret`) on decryption exceptions with strict fail-closed termination.
- **PendingIntent Collision Immunity**: Bound `PendingIntent` creation to unique data URIs (`shellguard://autofill/pearl/${pearl.id}`) with `FLAG_UPDATE_CURRENT` to prevent 32-bit `hashCode()` collision hijacking.
- **Asymmetric Package Matching Bypass**: Strictly rejected cross-matching between native apps and web URLs in `DomainMatcher`.

### Changed
- **Test Oracle & Build Verification**: 100% green test execution across all suites (`DomainMatcherTest`, `AutofillStructureParserTest`, etc.) and clean APK generation verified via `./gradlew assembleDebug`.

## [0.0.0.5] - 2026-09-27 (Build 5) — Phase 4: TOTP Engine, CameraX Scanner & Biometrics
### Added
- **RFC 6238 TOTP Engine (`TotpEngine`)**: Computes time-based authentication tokens with HMAC-SHA1/256/512, configurable 6 or 8 digits, dynamic truncation, and Steam Guard support.
- **Base32 RFC 4648 Decoder (`Base32Decoder`)**: Robust secret decoding with whitespace and padding tolerance.
- **CameraX ML Kit QR Scanner (`QrScannerScreen`)**: Barcode scanning with custom reticle styling, flashlight toggle, and gallery picker fallback.
- **Password Generator (`PasswordGeneratorSheet`)**: Cryptographic random generator with sliders, character toggles, and passphrases.
- **Hardware KeyStore Biometric Lifecycle**: Background auto-lock timeout manager and `BiometricPrompt` challenge.
- **Reactive Canvas Countdown Ring**: 60fps smooth Canvas countdown arc with dynamic Cyan to Amber to Red color interpolation.

## [0.0.0.4] - 2026-09-26 (Build 4) — Phase 3: Vault Domains, Universal Item Editor & Zero-Knowledge Session Atomicity
### Added
- **Multi-Domain Vault Architecture (`VaultDomainModels`)**: Unified support across Passwords (Pearls), Secure Notes, and SSH Keys with polymorphic detail and editor projections.
- **Bitwarden-Style Custom Fields Engine (`CustomField`)**: Supports 4 field types (`TEXT`, `HIDDEN`, `BOOLEAN`, `LINKED`) with JSON serialization and domain-bound ShellCryption AAD namespaces (`vault_*_custom:{id}`).
- **Defensive Password History Tracking**: Automatic client-side versioning of password changes with ISO timestamps and encrypted history storage (`vault_pearls_history:{id}`).
- **Universal Item Editor (`ItemFormScreen`, `ItemFormViewModel`)**: Single unified create/edit screen with pinned header/footer, domain selector, tags chip builder, custom field creator dialog, and `.imePadding().verticalScroll()` IME protection.
- **Polymorphic Item Detail Views (`ItemDetailScreen`, `ItemDetailViewModel`)**: Rich polymorphic inspection views for passwords, notes, and SSH keys with sensitive clipboard auto-scrubbing (30s timer) and Claw Re-Prompt biometric gates.
- **Zero-Knowledge Session Atomicity & KeyStore Key Persistence (`EncryptedDeviceVault`)**: Persisted derived 32-byte `shellKey` Base64 in Android KeyStore-backed `EncryptedSharedPreferences` (AES-256-GCM), adding dynamic RAM re-hydration to survive Android process terminations and cold restarts. Hardened `hasActiveSession()` to strictly require `getInMemoryShellKey() != null`, eliminating unauthenticated split-brain states.
- **Frictionless Gateway Re-entry (`GatewayViewModel`)**: Pre-filled server parameters (`protocol`, `host`, `port`) from stored server URL when returning to Gateway upon lock/fallback.
- **Accessible Fail-Safe Navigation**: Added high-contrast `Back` and `Retry` actions on item detail error screens to prevent user entrapment.

### Changed
- **Test Oracle & Hardware Verification**: 32/32 tests passing 100% green (`CustomFieldTest`, `SyncRepositoryTest`, `EncryptedDeviceVaultTest`, `ClawCryptoTest`, `ShellCryptionEngineTest`, `RoomDatabaseTest`), and verified live on Google Pixel (`sailfish`, Android 14 LineageOS) with full item decryption, Toggle Visibility password unmasking, and cold-restart survival.

## [0.0.0.3] - 2026-09-26 (Build 3) — Phase 2: Ktor API Client, Bidirectional Sync, Vault Dashboard & IME Hardening
### Added
- **Ktor Network Layer (`ShellGuardClient`)**: High-performance HTTP client powered by the OkHttp engine, supporting `ConnectionSpec.CLEARTEXT` for local home lab servers (Unraid, TrueNAS, LAN IPs) and Tailscale/WireGuard mesh routes, alongside `COMPATIBLE_TLS` and `MODERN_TLS`.
- **Bidirectional Sync Engine (`SyncRepository`)**: Full downstream delta pull across Pearls (passwords), Secure Notes, and SSH Keys with timestamp reconciliation and remote deletion pruning.
- **Unified Reactive Stream**: Merges `vault_pearls`, `vault_secure_notes`, and `vault_ssh_keys` Room flows into a unified `UnifiedVaultItem` stream via `kotlinx.coroutines.flow.combine`.
- **Master-Detail Vault Dashboard (`VaultDashboardScreen`)**: Brand header with server connectivity status badge, instant debounced search bar, horizontal Pod filter chips (`All`, `Passwords`, `Notes`, `SSH Keys`) with dynamic item counters, domain-badged item cards, Bitwarden-model Read-Only offline status banner, and mutation-guarded Floating Action Button.
- **Session Persistence (`EncryptedDeviceVault`)**: Hardware-backed session storage in `EncryptedSharedPreferences` for session tokens, server URLs, owner UUIDs, usernames, and hashed keys with in-memory secret zeroization.
- **Connectivity Monitoring (`ConnectivityMonitor`)**: Active Android `NetworkCallback` listener triggering automated `GET /api/health` probes on network availability, automatically transitioning from `OfflineReadOnly` to `OnlineSynced`.
- **Navigation Flow (`MainActivity`)**: Upgraded to Compose `NavHost` connecting Gateway and Dashboard with clean session locking.

### Fixed
- **Sovereign Key Base62 Parity (Authentication Gate)**: Fixed issue where "Login with Identity File" remained disabled by upgrading `CLAW_KEY_REGEX` in `ClawCrypto` from strictly hexadecimal (`[0-9a-f]`) to Base62 (`[0-9a-zA-Z]`, 67 chars), matching keys generated by the web client and server. Added UUID extraction from uploaded identity files (`uploadedUuid`).
- **Soft Keyboard IME Surface Composition**: Scoped `FLAG_SECURE` in `MainActivity` strictly to release builds (`if (!BuildConfig.DEBUG)`), eliminating a hardware surface composer failure on Adreno 530 GPUs where insecure system IME overlays blacked out the window.
- **Root Scaffold Double Inset Isolation**: Set `Scaffold(contentWindowInsets = WindowInsets(0, 0, 0, 0))` on the root Activity Scaffold to prevent double-subtraction of keyboard height when child screens apply `.imePadding()`.
- **Gateway Focused Auto-Scroll**: Added `LaunchedEffect` auto-scroll in `GatewayScreen` to keep the segmented URL bar smoothly visible above the soft keyboard when focused.

### Changed
- **Test Oracle & Hardware Verification**: 23/23 tests passing 100% green (`ClawCryptoTest`, `ShellCryptionEngineTest`, `RoomDatabaseTest`, `SyncRepositoryTest`), and verified live on physical Google Pixel (LineageOS Android 14) with smooth keyboard typing, visible cursor positioning, active login button, and verified UI tree hierarchy.

## [0.0.0.2] - 2026-09-26 (Build 2) — Phase 1: Cryptographic Engine, Room Storage & Gateway UI
### Added
- **ShellCryption Android Engine (`ShellCryptionEngine`)**: HKDF-SHA-256 key derivation with AES-GCM-256 encryption/decryption across all 10 domain-bound AAD namespaces (`vault_pearls`, `vault_pearls_totp`, `vault_secure_notes`, `vault_ssh_keys`, `vault_secure_attachments`, `totp_backup`).
- **Room Database Bedrock (`ShellGuardDatabase`)**: Room 2.7+ database encrypted at rest via whole-database SQLCipher 4.6.1+ containing 7 entities: `VaultPearlEntity`, `SecureNoteEntity`, `SshKeyEntity`, `SecureAttachmentEntity`, `SyncMetadataEntity`, `AuditLogEntity`, and `AgentKeyEntity`.
- **Reef Modernist Mobile Design System (`ui/theme/`)**: 6 curated bioluminescent theme accents with `ThemeAccent.REEF_DEFAULT` (Reef Pink `#E4048A`), flat 1dp exoskeletal card borders, and spring press physics.
- **Remote Gateway Login (`GatewayScreen`)**: 56dp segmented URL container with protocol selector (`http://` vs `https://`), borderless host input, vertical divider, animated port input (68dp → 105dp), dual-mode pill switch (`Upload File` vs `Paste ClawKey©™`), `.json` identity file dropzone, amber zero-knowledge warning card, and client-side SHA-256 digest hashing.
- **Robolectric Headless Compatibility**: SQLite open helper factory fallback and JVM HMAC KeyStore fallback for fast CI testing.

### Changed
- **Test Oracle & Hardware Verification**: 16/16 unit and Robolectric tests passing green, and deployed `app-debug.apk` to Google Pixel, verifying SQLCipher native library loading, `FLAG_SECURE` window shielding, and Gateway form rendering.

## [0.0.0.1] - 2026-09-25 (Build 1) — Stage 0: Foundational Android Application Scaffold
### Added
- **Application Baseline**: Single-Activity, Single-Module Android project targeting Android 16 (API 36 preview) with min SDK 24.
- **Dependency Stack**: Kotlin 2.2+, Jetpack Compose, Material 3, SQLCipher 4.6.1+, Room 2.7+, Ktor Client, and Navigation Compose.
- **16 KB Memory Page Alignment**: Configured `jniLibs.useLegacyPackaging = false` in `app/build.gradle.kts` for 16 KB ELF segment alignment compliance on Android 15+.
- **AppContainer Lazy DI**: Lightweight, application-scoped thread-safe lazy dependency injection avoiding KSP annotation processor overhead.
- **Network Security Configuration**: Permitted cleartext traffic for local home lab servers in `res/xml/network_security_config.xml`.
- **ProGuard / R8 Hardening**: Codified R8 preservation rules for SQLCipher, Kotlinx Serialization, and Room in `proguard-rules.pro`.

---

<div align="center">
  <sub>Engineered with precision for the ClawStack / ShellGuard ecosystem.</sub>
</div>

[Unreleased]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.32...HEAD
[0.0.0.32]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.31...v0.0.0.32
[0.0.0.31]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.30...v0.0.0.31
[0.0.0.30]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.20...v0.0.0.30
[0.0.0.20]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.14...v0.0.0.20
[0.0.0.14]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.13...v0.0.0.14
[0.0.0.13]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.12...v0.0.0.13
[0.0.0.12]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.11...v0.0.0.12
[0.0.0.11]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.10...v0.0.0.11
[0.0.0.10]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.9...v0.0.0.10
[0.0.0.9]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.8...v0.0.0.9
[0.0.0.8]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.7...v0.0.0.8
[0.0.0.7]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.6...v0.0.0.7
[0.0.0.6]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.5...v0.0.0.6
[0.0.0.5]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.4...v0.0.0.5
[0.0.0.4]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.3...v0.0.0.4
[0.0.0.3]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.2...v0.0.0.3
[0.0.0.2]: https://github.com/ClawStackStudios/ShellGuard-Mobile/compare/v0.0.0.1...v0.0.0.2
[0.0.0.1]: https://github.com/ClawStackStudios/ShellGuard-Mobile/releases/tag/v0.0.0.1
