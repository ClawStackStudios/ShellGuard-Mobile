# 🐚 ShellGuard Mobile `v0.0.0.32` (Build 32) — Hotfix: Fail-Closed Device Vault, Attachment Parent Linkage & Batch Delete Sync

**Release Date**: 2026-12-05  
**Build Code**: `32` (`versionCode = 32`, `versionName = "0.0.0.32"`)  
**Verification**: **157/157 unit & Robolectric tests passing green** on Cloud CI (`Run 47524885967`).

---

## 🎯 Release Highlights

1. **Fail-Closed `EncryptedDeviceVault` (`PR #38`, `PR #6`)**:
   - Eliminated the cleartext `SharedPreferences` fallback (`shellguard_device_vault_test`) in `EncryptedDeviceVault.kt`; hardware KeyStore / `EncryptedSharedPreferences.create()` failures now fail closed with `SecurityException`.
   - Extracted `interface DeviceVault` (`DeviceVault.kt`) and `FakeDeviceVault` (`FakeDeviceVault.kt`) for isolated Robolectric unit testing across `PinAuthManager`, `VaultLockManager`, `SyncRepository`, `VaultBackupEngine`, `ItemDetailViewModelTest`, and `SettingsViewModelTest`.
2. **Attachment Parent Linkage (`PR #37`)**:
   - Updated `ItemFormViewModel.stageAttachment()` to pass `parentId = state.id`, `parentType` (`"password"` | `"identity"` | `"note"` | `"key"`), and `category` to `SyncRepository.stageAttachment()`, ensuring `POST /api/attachments` receives valid parent references on server sync.
3. **Batched Pending-Delete Sync (`PR #8`)**:
   - Replaced N+1 per-item `deleteById()` Room queries in `SyncRepository.pushPendingChanges()` (Pearls, Notes, SSH Keys) with `.chunked(500).forEach { deleteBatch(...) }`.

---

## 📦 Distribution Artifacts
- **Android App Bundle (`.aab`)** & **Universal Signed APK (`.apk`)** built and signed via Cloud CI (`release.yml`).
