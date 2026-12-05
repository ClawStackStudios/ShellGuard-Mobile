# 📱 Google Play Console Release Notes (`RELEASE-PLAY.md`)

> **Single Source of Truth for Google Play Store What's New Notes**  
> *Google Play enforces a strict 500-character limit per localized language block.*

## `v0.0.0.32` — Fail-Closed KeyStore, Attachment Linkage & Batch Sync (Build 32)

```xml
<en-US>
• Fail-Closed Device Vault: Removed cleartext SharedPreferences fallback; KeyStore failures now fail closed with SecurityException.
• Attachment Parent Linkage: Staged attachments on Logins, Identities, Notes & SSH Keys now bind parent_id and parent_type for clean server sync.
• Batch Delete Sync: Eliminated N+1 Room queries during pending-delete reconciliation.
• 157 Tests Green on Cloud CI.
</en-US>
```

---

## `v0.0.0.31` — Identity Vault Items & Backup/Bitwarden Import Parity (Build 31)

```xml
<en-US>
• Identity Vault Items: First-class Identity domain with 18 structured personal, contact, address & masked ID fields (SSN, Passport, License).
• Bitwarden 5-Type Import: Full ingestion for Login, Secure Note, Card, Identity & SSH Key exports with null-safe JSON parsing.
• ShellGuard Backup Fix: Accurate v1.0 format detection & Web CustomField wire parity.
• 155 Tests Green on Cloud CI.
</en-US>
```

---

## `v0.0.0.30` — Stage 3: Security Lifecycle, Biometrics & Offline Resilience (Build 30)

```xml
<en-US>
• 2-Tab Navigation: Streamlined Vault & Settings tabs + Pull-to-Refresh.
• PIN Keypad Polish: Spring press feedback, animated dots & off-main PBKDF2.
• Circular Dial Physics: 12 o'clock guard, 5s/15s haptics & 48dp targets.
• Panic Purge Hardening: Accurate timer sync & synchronous 4-step wipe.
• Process-Death Lock: Recents-swipe lock & clock-rollback protection.
• 152 Tests 100% Green on Cloud CI & verified on Pixel hardware.
</en-US>
```

---

## `v0.0.0.20` — Stage 2: Sync Resilience, SAF Import & Ergonomics (Build 20)

```xml
<en-US>
• Sync Bridge Fix: Resilient DTO parsing & isolated domain pulls.
• Mutation Safety: Transactional sync & ID re-keying recovery.
• Attachment Safety: Room v2 parent linkage & SAF download-only.
• Zero-Clipboard Import: SAF file picker replaces JSON paste.
• Ergonomic Polish: ≥48dp touch targets & tactile copy haptics.
• Sanitized Errors: Actionable retry banner on sync failures.
</en-US>
```

---

## `v0.0.0.14` — Security & Transport Sovereignty Hotfix (Build 14)

```xml
<en-US>
• TLS Sovereignty: Consent toggle for self-signed HTTPS.
• Zero CA Burden: Connect homelabs without OS root installs.
• Log Redaction: Barricades raw 400 responses against leaks.
• Gateway Polish: 48dp touch target on TLS consent switch.
• Protocol Reactivity: Toggle mounts strictly for HTTPS.
• On-Glass Validated: Verified on physical Pixel hardware.
• 127 Tests 100% Green on Cloud CI.
</en-US>
```

---

## `v0.0.0.13` — Stage 2: Mental Flow & Search Ergonomics (Build 13)

```xml
<en-US>
• Sub-16ms Search: In-memory token filter across 150+ items.
• 80ms Debounce: Fluid query buffering for 60fps frame rate.
• Offline Health Probe: Silent fallback suppresses false alerts.
• OWASP M1 Hardening: autoCorrect disabled & Search action.
• OWASP M2 Zeroization: Search query purged on vault lock.
• Search Filter Reset: 1-tap clear button on empty states.
• Gateway Guard: Prevents raw hash pre-fill on cold start.
• 127 Tests 100% Green on Cloud CI.
</en-US>
```

---

## `v0.0.0.12` — Stage 1 & 1.5: Server Parity & In-Place PIN Re-Auth (Build 12)

```xml
<en-US>
• In-Place Unlock: PBKDF2 PIN, Biometrics & Master Key modal.
• Encrypted Attachments: Private streaming storage off SQLite.
• Multipart Sync: Chunked upload & download server parity.
• Multi-URI Bridge: Dynamic secondary URLs & autofill match.
• Claw Re-Prompt: Biometrics guard file viewing & sensitive copy.
• Zero Cache Leak: Plaintext scrubbed on logout & emergency wipe.
• Amber Alerts: Cleartext HTTP warnings in Gateway & Sync.
• 121 Tests 100% Green on Pixel hardware.
</en-US>
```

---

## `v0.0.0.11` — Phase 7: Context-Aware Autofill Expansion, 2-Step Login & Option B Masking (Build 11)

```xml
<en-US>
• 5-Tier Autofill Heuristics: Context-aware username & password detection.
• 2-Step Login Support: Inline chips & Add Item on email-first sign-ins.
• Option B Masked Chips: Category/tag + masked username (lu***@gmail.com).
• 1-Tap Multi-Field Fill: Simultaneous username & password injection.
• Omnibox & AutoSpill Guard: Excludes browser URL bars & isolates WebViews.
• 100% Green Test Suite: 114 unit & Robolectric tests verified on Pixel.
</en-US>
```

---

## `v0.0.0.10` — Phase 6: Settings Hub, Security Controls & Web-Parity Backup Engine (Build 10)

```xml
<en-US>
• Settings Hub: 6-category navigation hub powered by DataStore.
• Theme Personalization: 6 bioluminescent accents, Monet & compact view.
• Security & Panic Purge: Canvas dial timer & 4-step fail-closed wipe.
• Web-Parity Backup: Full-vault export with HKDF hu- key & PBKDF2 pass.
• Bitwarden Ingestion: Format-sniffing intake with deduplication.
• 100% Green Test Suite: 105 unit & Robolectric tests verified.
</en-US>
```

---

## `v0.0.0.9` — Phase 5: Context-Aware Autofill, Inline Chips & Deep Linking (Build 9)

```xml
<en-US>
• Locked Inline Chips: Keyboard shows recognized domain with lock icon & unlock prompt.
• Add Item Deep Link: Zero matches offer single Add Item chip pre-filling website URL.
• Global Lock Overlay: Decoupled lock screen preserves in-flight form state & arguments.
• WebView Stability: Hardened against null boolean attributes on login web pages.
• 100% Green Test Suite: 83 unit & Robolectric tests verified on physical Pixel.
</en-US>
```

---

## `v0.0.0.8` — Hotfix 5.4: Web Interoperability & Secure Note Parity (Build 8)

```xml
<en-US>
• Web UI Interoperability: Seamless loading & sync of items created in Web Vault.
• Structural Envelope Validation: Safe handling of raw arrays with fail-closed security.
• Secure Note Masking: Notes load masked by default with bullet glyphs for privacy.
• Eye-Beside-Copy Cluster: Quick-action cluster for reveal & copy with biometric re-prompt.
• Login Notes Export: Quick copy button added to login notes.
• 100% Green Test Suite: 83 unit & Robolectric tests verified.
</en-US>
```

---

## `v0.0.0.7` — Hotfix 5.3: Bidirectional Sync Reconciliation & Adversarial Hardening (Build 7)

```xml
<en-US>
• Bidirectional Sync: Saved items push, pull, and reconcile seamlessly with server.
• Adversarial Hardening: Dual-adversary audit pass resolved 7 sync & crypto edge cases.
• Fail-Closed Crypto: Guaranteed protection against double-ciphertext data corruption.
• Zombie Item Immunity: Tombstone retention prevents deleted items from resurrecting.
• Batch Pruning: Evades SQLite 999 parameter limits on large vaults.
• 100% Green Test Suite: 18 remote & adversarial unit tests verified.
</en-US>
```

---

## `v0.0.0.6` — Phase 5: Autofill Framework, AutoSpill Defense & Adversary Hardening (Build 6)

```xml
<en-US>
• System Autofill: Seamless credential autofill for apps & browsers with inline keyboard chips.
• AutoSpill Defense: Web domain isolation protecting credentials in WebViews from host app leaks.
• Biometric Auth Gate: BiometricPrompt & PIN challenge for locked vaults & sensitive items.
• TOTP Auto-Copy: Sensitive clipboard copy with 30s auto-scrub.
• Fail-Closed Security: Zero-knowledge cryptographic hardening verified by adversarial audit.
• 100% Passing Test Oracle: Full suite verified.
</en-US>
```

---

## `v0.0.0.5` — Phase 4: Algorithmic TOTP, CameraX Scanner & Biometrics (Build 5)

```xml
<en-US>
• Algorithmic TOTP: RFC 6238 codes with dynamic truncation & smooth Canvas countdown ring.
• CameraX QR Scanner: ML Kit barcode detection to bind otpauth:// secrets to pearls.
• Password Generator: Cryptographic passwords and passphrases with custom character sets.
• Biometric Lifecycle: KeyStore biometric challenge and auto-lock on app background.
• Splash Theme Parity: Android 12+ splash screen with clean TopAppBar layout.
• 100% Passing Test Oracle: 63 unit & Robolectric tests verified.
</en-US>
```

---

## `v0.0.0.4` — Phase 3: Vault Domains, Universal Item Editor & Session Atomicity (Build 4)

```xml
<en-US>
• Vault Domains: Full CRUD across Passwords, Notes, and SSH Keys.
• Custom Fields: Bitwarden-style text, hidden, boolean, and linked fields.
• Password History: Automatic versioning of password changes.
• Universal Editor: Create and edit items with tags and dynamic fields.
• Polymorphic Details: Masked passwords, 30s clipboard auto-scrub, and Claw Re-Prompt.
• KeyStore Session Atomicity: Zero-knowledge session persistence across cold restarts.
</en-US>
```

---

## `v0.0.0.3` — Phase 2: Ktor Sync, Vault Dashboard & IME Hardening (Build 3)

```xml
<en-US>
• Ktor Network & Sync: Direct connection to self-hosted ShellGuard servers over LAN or mesh.
• Vault Dashboard: Unified view of passwords, notes, and SSH keys with real-time search & pod filters.
• Bitwarden-Model Offline Caching: Full read, search, and copy access with zero split-brain conflicts.
• Base62 Key Parity: Native support for all sovereign ShellKey identity files.
• Soft Keyboard Polish: Smooth cursor retention with zero blackout.
• Hardware Security: Android KeyStore, SQLCipher AES-256, 16 KB page-aligned.
</en-US>
```

---

## `v0.0.0.2` — Phase 1: Cryptographic Engine, Room Storage & Gateway UI (Build 2)

```xml
<en-US>
• ShellCryption Engine: Zero-knowledge AES-GCM-256 encryption across all 10 domain namespaces.
• Room SQLCipher Database: Hardware-encrypted local storage across 7 core entities.
• Gateway Login: Segmented URL bar, dual upload/paste toggles, and client-side SHA-256 key hashing.
• Reef Modernist Design: 6 curated marine theme accents with Reef Pink default.
• Hardware Security: Android KeyStore, SQLCipher AES-256, 16 KB page-aligned.
</en-US>
```

---

## `v0.0.0.1` — Stage 0: Initial Application Baseline (Build 1)

```xml
<en-US>
• Foundational Release: Sovereign zero-knowledge secrets vault native Android client.
• Modern Architecture: Kotlin 2.2+, Jetpack Compose Material 3, Unidirectional Data Flow.
• 16 KB Page Alignment: Native SQLCipher binaries compiled for Android 15/16 kernel compliance.
• LAN Transport: High-performance cleartext HTTP and TLS mesh network support.
</en-US>
```

---

<div align="center">
  <sub>Engineered with precision for the ClawStack / ShellGuard ecosystem.</sub>
</div>
