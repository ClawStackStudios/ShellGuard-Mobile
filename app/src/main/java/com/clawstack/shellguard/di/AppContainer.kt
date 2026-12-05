package com.clawstack.shellguard.di

import android.content.Context
import com.clawstack.shellguard.crypto.AndroidKeyStoreHelper
import com.clawstack.shellguard.crypto.ClawCrypto
import com.clawstack.shellguard.crypto.DeviceVault
import com.clawstack.shellguard.crypto.EncryptedDeviceVault
import com.clawstack.shellguard.crypto.ShellCryptionEngine
import com.clawstack.shellguard.data.local.SettingsRepository
import com.clawstack.shellguard.data.local.SettingsRepositoryImpl
import com.clawstack.shellguard.data.local.ShellGuardDatabase
import com.clawstack.shellguard.data.remote.ShellGuardClient
import com.clawstack.shellguard.data.repository.ConnectivityMonitor
import com.clawstack.shellguard.data.repository.SyncRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

/**
 * Top-level dependency container scoped to the Application lifecycle.
 * Provides frameworkless, sub-100ms startup and zero-reflection auditability.
 */
interface AppContainer {
    val keyStoreHelper: AndroidKeyStoreHelper
    val clawCrypto: ClawCrypto
    val cryptoEngine: ShellCryptionEngine
    val database: ShellGuardDatabase
    val deviceVault: DeviceVault
    val connectivityMonitor: ConnectivityMonitor
    val syncRepository: SyncRepository
    val attachmentVaultManager: com.clawstack.shellguard.data.local.AttachmentVaultManager
    val vaultLockManager: com.clawstack.shellguard.crypto.VaultLockManager
    val settingsRepository: SettingsRepository
    val pinAuthManager: com.clawstack.shellguard.crypto.PinAuthManager
    val backupEngine: com.clawstack.shellguard.data.backup.VaultBackupEngine
    fun getClient(baseUrl: String): ShellGuardClient
    fun clearCachedClient() {}
}

/**
 * Thread-safe lazy implementation of AppContainer.
 * Dependencies instantiate strictly upon first access.
 */
class DefaultAppContainer(private val context: Context) : AppContainer {

    override val keyStoreHelper: AndroidKeyStoreHelper by lazy {
        AndroidKeyStoreHelper
    }

    override val clawCrypto: ClawCrypto by lazy {
        ClawCrypto
    }

    override val cryptoEngine: ShellCryptionEngine by lazy {
        ShellCryptionEngine
    }

    override val database: ShellGuardDatabase by lazy {
        ShellGuardDatabase.getInstance(context)
    }

    override val deviceVault: DeviceVault by lazy {
        EncryptedDeviceVault(context)
    }

    override val connectivityMonitor: ConnectivityMonitor by lazy {
        ConnectivityMonitor(context)
    }

    override val vaultLockManager: com.clawstack.shellguard.crypto.VaultLockManager by lazy {
        com.clawstack.shellguard.crypto.VaultLockManager(context, deviceVault)
    }

    override val settingsRepository: SettingsRepository by lazy {
        SettingsRepositoryImpl(context)
    }

    override val pinAuthManager: com.clawstack.shellguard.crypto.PinAuthManager by lazy {
        com.clawstack.shellguard.crypto.PinAuthManager(deviceVault, settingsRepository)
    }

    override val backupEngine: com.clawstack.shellguard.data.backup.VaultBackupEngine by lazy {
        com.clawstack.shellguard.data.backup.VaultBackupEngine(database, deviceVault)
    }

    override val attachmentVaultManager: com.clawstack.shellguard.data.local.AttachmentVaultManager by lazy {
        com.clawstack.shellguard.data.local.AttachmentVaultManager(context)
    }

    override val syncRepository: SyncRepository by lazy {
        SyncRepository(
            database = database,
            clientProvider = { baseUrl -> getClient(baseUrl) },
            deviceVault = deviceVault,
            connectivityMonitor = connectivityMonitor,
            attachmentVaultManager = attachmentVaultManager
        )
    }

    private data class ClientCacheKey(val baseUrl: String, val allowSelfSigned: Boolean)

    private val clientLock = Any()
    private var cachedClientKey: ClientCacheKey? = null
    private var cachedClient: ShellGuardClient? = null

    override fun clearCachedClient() {
        val toClose = synchronized(clientLock) {
            val prev = cachedClient
            cachedClient = null
            cachedClientKey = null
            prev
        }
        toClose?.close()
    }

    override fun getClient(baseUrl: String): ShellGuardClient {
        val normalizedUrl = baseUrl.trim().removeSuffix("/")
        val allowSelfSigned = runBlocking {
            settingsRepository.settingsFlow.first().allowSelfSignedCerts
        }
        val desiredKey = ClientCacheKey(normalizedUrl, allowSelfSigned)
        var evictedClient: ShellGuardClient? = null
        val activeClient = synchronized(clientLock) {
            val existing = cachedClient
            if (existing != null && cachedClientKey == desiredKey) {
                return@synchronized existing
            }
            evictedClient = existing
            val created = ShellGuardClient(
                baseUrl = normalizedUrl,
                allowSelfSigned = allowSelfSigned,
                onUnauthorized = {
                    deviceVault.clearSession()
                    clearCachedClient()
                }
            )
            cachedClientKey = desiredKey
            cachedClient = created
            created
        }
        evictedClient?.close()
        return activeClient
    }
}

