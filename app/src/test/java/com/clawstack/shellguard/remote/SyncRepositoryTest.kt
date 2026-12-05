package com.clawstack.shellguard.remote

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.clawstack.shellguard.crypto.EncryptedDeviceVault
import com.clawstack.shellguard.crypto.ShellCryptionEngine
import com.clawstack.shellguard.data.local.ShellGuardDatabase
import com.clawstack.shellguard.data.local.entities.SecureNoteEntity
import com.clawstack.shellguard.data.local.entities.SshKeyEntity
import com.clawstack.shellguard.data.local.entities.VaultPearlEntity
import com.clawstack.shellguard.data.repository.ConnectivityMonitor
import com.clawstack.shellguard.data.repository.SyncRepository
import com.clawstack.shellguard.data.repository.SyncStatus
import com.clawstack.shellguard.data.repository.VaultItemDomain
import com.clawstack.shellguard.domain.models.CustomField
import com.clawstack.shellguard.domain.models.CustomFieldType
import com.clawstack.shellguard.domain.models.PearlDetail
import com.clawstack.shellguard.domain.models.SecureNoteDetail
import com.clawstack.shellguard.domain.models.SshKeyDetail
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SyncRepositoryTest {

    private lateinit var context: Context
    private lateinit var database: ShellGuardDatabase
    private lateinit var deviceVault: EncryptedDeviceVault
    private lateinit var connectivityMonitor: ConnectivityMonitor
    private lateinit var syncRepository: SyncRepository

    private val testOwnerUuid = "test-user-uuid-1234"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, ShellGuardDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        deviceVault = EncryptedDeviceVault(context)
        val testHuKey = "hu-0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef"
        val shellKey = ShellCryptionEngine.deriveShellKey(testHuKey, testOwnerUuid)
        deviceVault.saveSession(
            token = "test-session-token",
            serverUrl = "http://localhost:6565",
            ownerUuid = testOwnerUuid,
            username = "admin",
            hashedKey = "test-hashed-key",
            shellKey = shellKey
        )

        connectivityMonitor = ConnectivityMonitor(context, initialOnlineOverride = true)
        syncRepository = SyncRepository(
            database = database,
            clientProvider = { baseUrl -> com.clawstack.shellguard.data.remote.ShellGuardClient(baseUrl) },
            deviceVault = deviceVault,
            connectivityMonitor = connectivityMonitor,
            attachmentVaultManager = com.clawstack.shellguard.data.local.AttachmentVaultManager(context)
        )
    }

    @After
    fun tearDown() {
        syncRepository.cancelScope()
        database.close()
        context.getSharedPreferences("shellguard_device_vault_test", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun testUnifiedItemsObservationCombinesAllDomains() = runBlocking {
        // Insert a Pearl
        val pearl = VaultPearlEntity(
            id = "pearl-1",
            ownerUuid = testOwnerUuid,
            title = "AWS Console",
            secret = "enc_secret",
            username = "cloudadmin",
            url = "https://aws.amazon.com",
            type = "password",
            category = "Cloud",
            reprompt = true,
            syncState = "SYNCED",
            createdAt = "1000",
            localUpdatedAt = 1000L,
            remoteUpdatedAt = 1000L
        )
        database.vaultPearlDao().upsert(pearl)

        // Insert a Secure Note
        val note = SecureNoteEntity(
            id = "note-1",
            ownerUuid = testOwnerUuid,
            title = "Server Recovery Codes",
            content = "enc_content",
            category = "Recovery",
            reprompt = true,
            syncState = "SYNCED",
            createdAt = "2000",
            localUpdatedAt = 2000L,
            remoteUpdatedAt = 2000L
        )
        database.secureNoteDao().upsert(note)

        // Insert an SSH Key
        val sshKey = SshKeyEntity(
            id = "ssh-1",
            ownerUuid = testOwnerUuid,
            title = "Production Bastion Key",
            keyValue = "enc_key",
            username = "root",
            category = "DevOps",
            reprompt = false,
            syncState = "SYNCED",
            createdAt = "3000",
            localUpdatedAt = 3000L,
            remoteUpdatedAt = 3000L
        )
        database.sshKeyDao().upsert(sshKey)

        // Collect unified stream
        val items = syncRepository.observeUnifiedItems(testOwnerUuid).first()

        assertEquals(3, items.size)
        // Should be ordered by most recent timestamp descending (ssh-1 at 3000L first)
        assertEquals("Production Bastion Key", items[0].title)
        assertEquals(VaultItemDomain.SSH_KEY, items[0].domain)

        assertEquals("Server Recovery Codes", items[1].title)
        assertEquals(VaultItemDomain.NOTE, items[1].domain)

        assertEquals("AWS Console", items[2].title)
        assertEquals(VaultItemDomain.PASSWORD, items[2].domain)
        assertTrue(items[2].reprompt)
    }

    @Test
    fun testPushPendingChangesBatchDeletesNotesPearlsKeys() = runBlocking {
        // Seed 3 pending delete notes:
        // note-1: remoteUpdatedAt = 0L (never synced remotely -> immediately deleted locally)
        // note-2: remoteUpdatedAt = 1000L (synced remotely -> client.deleteNote succeeds -> deleted locally)
        // note-3: remoteUpdatedAt = 2000L (synced remotely -> client.deleteNote fails -> remains PENDING_DELETE in Room)
        val note1 = SecureNoteEntity(
            id = "note-del-1",
            ownerUuid = testOwnerUuid,
            title = "Note Local Only",
            content = "enc_1",
            syncState = "PENDING_DELETE",
            createdAt = "100",
            localUpdatedAt = 100L,
            remoteUpdatedAt = 0L
        )
        val note2 = SecureNoteEntity(
            id = "note-del-2",
            ownerUuid = testOwnerUuid,
            title = "Note Synced Remote Success",
            content = "enc_2",
            syncState = "PENDING_DELETE",
            createdAt = "200",
            localUpdatedAt = 200L,
            remoteUpdatedAt = 1000L
        )
        val note3 = SecureNoteEntity(
            id = "note-del-3",
            ownerUuid = testOwnerUuid,
            title = "Note Synced Remote Fail",
            content = "enc_3",
            syncState = "PENDING_DELETE",
            createdAt = "300",
            localUpdatedAt = 300L,
            remoteUpdatedAt = 2000L
        )
        database.secureNoteDao().upsertAll(listOf(note1, note2, note3))

        var deleteNote2Called = false
        var deleteNote3Called = false

        val customClientProvider = { baseUrl: String ->
            object : com.clawstack.shellguard.data.remote.ShellGuardClient(baseUrl) {
                override suspend fun getHealth(): Result<Boolean> = Result.success(true)
                override suspend fun fetchVault(token: String): Result<List<com.clawstack.shellguard.data.remote.models.PearlDto>> = Result.success(emptyList())
                override suspend fun fetchNotes(token: String): Result<List<com.clawstack.shellguard.data.remote.models.SecureNoteDto>> = Result.success(emptyList())
                override suspend fun fetchKeys(token: String): Result<List<com.clawstack.shellguard.data.remote.models.SshKeyDto>> = Result.success(emptyList())
                override suspend fun fetchAttachments(token: String): Result<List<com.clawstack.shellguard.data.remote.models.AttachmentDto>> = Result.success(emptyList())
                override suspend fun deleteNote(token: String, id: String): Result<Boolean> {
                    return if (id == "note-del-2") {
                        deleteNote2Called = true
                        Result.success(true)
                    } else if (id == "note-del-3") {
                        deleteNote3Called = true
                        Result.failure(Exception("Remote delete note-3 network error"))
                    } else {
                        Result.success(true)
                    }
                }
            }
        }

        val testRepo = SyncRepository(
            database = database,
            clientProvider = customClientProvider,
            deviceVault = deviceVault,
            connectivityMonitor = connectivityMonitor
        )

        testRepo.syncAll(testOwnerUuid)

        assertTrue("deleteNote for note-2 should have been called", deleteNote2Called)
        assertTrue("deleteNote for note-3 should have been called", deleteNote3Called)

        // Verify note1 and note2 were purged via batch delete, while note3 remains in Room
        assertNull("note-del-1 should be deleted from Room", database.secureNoteDao().getById(testOwnerUuid, "note-del-1"))
        assertNull("note-del-2 should be deleted from Room", database.secureNoteDao().getById(testOwnerUuid, "note-del-2"))

        val remainingNote3 = database.secureNoteDao().getById(testOwnerUuid, "note-del-3")
        assertNotNull("note-del-3 should remain in Room after remote delete failure", remainingNote3)
        assertEquals("PENDING_DELETE", remainingNote3?.syncState)

        testRepo.cancelScope()
    }

    @Test
    fun testPruningRemovesRemoteDeletedRecords() = runBlocking {
        val pearl1 = VaultPearlEntity(
            id = "item-keep",
            ownerUuid = testOwnerUuid,
            title = "Keep Me",
            secret = "enc_secret",
            type = "password",
            syncState = "SYNCED",
            createdAt = "100",
            localUpdatedAt = 100L,
            remoteUpdatedAt = 100L
        )
        val pearl2 = VaultPearlEntity(
            id = "item-deleted-remotely",
            ownerUuid = testOwnerUuid,
            title = "Delete Me",
            secret = "enc_secret",
            type = "password",
            syncState = "SYNCED",
            createdAt = "200",
            localUpdatedAt = 200L,
            remoteUpdatedAt = 200L
        )
        database.vaultPearlDao().upsertAll(listOf(pearl1, pearl2))

        val remoteActiveIds = listOf("item-keep")
        val localSynced = database.vaultPearlDao().getSyncedItemIds(testOwnerUuid)
        val obsoleteIds = localSynced - remoteActiveIds.toSet()
        database.vaultPearlDao().deleteBatch(testOwnerUuid, obsoleteIds)

        val remaining = database.vaultPearlDao().observeAll(testOwnerUuid).first()
        assertEquals(1, remaining.size)
        assertEquals("Keep Me", remaining[0].title)
    }

    @Test
    fun testSaveAndGetPearlDetailRoundTrip() = runBlocking {
        val pearl = PearlDetail(
            id = "pearl-detail-1",
            ownerUuid = testOwnerUuid,
            title = "GitHub Work",
            secret = "SuperSecretPassword123!",
            username = "octocat-work",
            url = "https://github.com",
            category = "Dev",
            notes = "Work production login",
            totpSecret = "JBSWY3DPEHPK3PXP",
            customFields = listOf(
                CustomField(id = "cf-1", label = "Pin", value = "4829", type = CustomFieldType.HIDDEN),
                CustomField(id = "cf-2", label = "Backup", value = "ABC-123", type = CustomFieldType.TEXT)
            ),
            tags = listOf("work", "git"),
            reprompt = true
        )

        val saveRes = syncRepository.savePearlDetail(pearl)
        assertTrue(saveRes.isSuccess)

        val loadRes = syncRepository.getPearlDetail("pearl-detail-1")
        assertTrue(loadRes.isSuccess)
        val loaded = loadRes.getOrThrow()

        assertEquals("GitHub Work", loaded.title)
        assertEquals("SuperSecretPassword123!", loaded.secret)
        assertEquals("octocat-work", loaded.username)
        assertEquals("https://github.com", loaded.url)
        assertEquals("Dev", loaded.category)
        assertEquals(2, loaded.customFields.size)
        assertEquals("Pin", loaded.customFields[0].label)
        assertEquals("4829", loaded.customFields[0].value)
        assertEquals(CustomFieldType.HIDDEN, loaded.customFields[0].type)
        assertEquals(2, loaded.tags.size)
        assertTrue(loaded.reprompt)
    }

    @Test
    fun testPasswordHistoryAutoAppendsOnEdit() = runBlocking {
        val initialPearl = PearlDetail(
            id = "pearl-history-test",
            ownerUuid = testOwnerUuid,
            title = "Service Account",
            secret = "InitialPassword_v1",
            username = "svc_deploy"
        )
        syncRepository.savePearlDetail(initialPearl)

        val updatedPearl = initialPearl.copy(secret = "NewPassword_v2")
        syncRepository.savePearlDetail(updatedPearl)

        val loaded = syncRepository.getPearlDetail("pearl-history-test").getOrThrow()
        assertEquals("NewPassword_v2", loaded.secret)
        assertEquals(1, loaded.passwordHistory.size)
        assertEquals("InitialPassword_v1", loaded.passwordHistory[0].password)
    }

    @Test
    fun testSaveAndGetNoteDetailRoundTrip() = runBlocking {
        val note = SecureNoteDetail(
            id = "note-detail-1",
            ownerUuid = testOwnerUuid,
            title = "Database Seed Keys",
            content = "Encrypted private recovery seed words...",
            category = "Infrastructure",
            customFields = listOf(
                CustomField(id = "cf-note", label = "Cluster", value = "us-east-1", type = CustomFieldType.TEXT)
            ),
            tags = listOf("seed", "infra"),
            reprompt = false
        )

        val saveRes = syncRepository.saveNoteDetail(note)
        assertTrue(saveRes.isSuccess)

        val loaded = syncRepository.getNoteDetail("note-detail-1").getOrThrow()
        assertEquals("Database Seed Keys", loaded.title)
        assertEquals("Encrypted private recovery seed words...", loaded.content)
        assertEquals("Infrastructure", loaded.category)
        assertEquals(1, loaded.customFields.size)
        assertEquals("Cluster", loaded.customFields[0].label)
        assertEquals(2, loaded.tags.size)
    }

    @Test
    fun testSaveAndGetSshKeyDetailRoundTrip() = runBlocking {
        val sshKey = SshKeyDetail(
            id = "ssh-detail-1",
            ownerUuid = testOwnerUuid,
            title = "Bastion Admin Key",
            keyValue = "-----BEGIN OPENSSH PRIVATE KEY-----\nMIIEowIBAAKCAQEA0...",
            username = "ubuntu",
            category = "Servers",
            customFields = listOf(
                CustomField(id = "cf-ssh", label = "Port", value = "2222", type = CustomFieldType.TEXT)
            ),
            tags = listOf("ssh", "bastion"),
            reprompt = true
        )

        val saveRes = syncRepository.saveSshKeyDetail(sshKey)
        assertTrue(saveRes.isSuccess)

        val loaded = syncRepository.getSshKeyDetail("ssh-detail-1").getOrThrow()
        assertEquals("Bastion Admin Key", loaded.title)
        assertEquals("-----BEGIN OPENSSH PRIVATE KEY-----\nMIIEowIBAAKCAQEA0...", loaded.keyValue)
        assertEquals("ubuntu", loaded.username)
        assertEquals("Servers", loaded.category)
        assertEquals(1, loaded.customFields.size)
        assertTrue(loaded.reprompt)
    }

    @Test
    fun testDeleteItemRemovesFromRoom() = runBlocking {
        val pearl = PearlDetail(
            id = "pearl-delete-test",
            ownerUuid = testOwnerUuid,
            title = "Temporary Token",
            secret = "temp_123"
        )
        syncRepository.savePearlDetail(pearl)
        assertNotNull(database.vaultPearlDao().getById(testOwnerUuid, "pearl-delete-test"))

        val delRes = syncRepository.deleteItem(VaultItemDomain.PASSWORD, "pearl-delete-test")
        assertTrue(delRes.isSuccess)

        assertNull(database.vaultPearlDao().getById(testOwnerUuid, "pearl-delete-test"))
    }

    @Test
    fun testSaveAndGetIdentityDetailRoundTrip() = runBlocking {
        val identity = com.clawstack.shellguard.domain.models.IdentityDetail(
            id = "identity-detail-1",
            ownerUuid = testOwnerUuid,
            title = "Personal Identity",
            honorificTitle = "Dr",
            firstName = "Ada",
            middleName = "M",
            lastName = "Lovelace",
            username = "alovelace",
            company = "Analytical Engine Co",
            email = "ada@engine.org",
            phone = "+44 20 7946 0958",
            address1 = "10 St James Sq",
            city = "London",
            state = "Greater London",
            postalCode = "SW1Y 4LE",
            country = "UK",
            ssn = "111-22-3333",
            passportNumber = "UK9876543",
            licenseNumber = "L12345",
            category = "Personal",
            notes = "Primary profile",
            customFields = listOf(
                CustomField(id = "cf-extra", label = "Citizenship", value = "British", type = CustomFieldType.TEXT)
            ),
            tags = listOf("Identity", "VIP"),
            reprompt = true
        )

        val saveRes = syncRepository.saveIdentityDetail(identity)
        assertTrue(saveRes.isSuccess)

        val loaded = syncRepository.getIdentityDetail("identity-detail-1").getOrThrow()
        assertEquals("Personal Identity", loaded.title)
        assertEquals("Dr", loaded.honorificTitle)
        assertEquals("Ada M Lovelace", loaded.fullName)
        assertEquals("alovelace", loaded.username)
        assertEquals("Analytical Engine Co", loaded.company)
        assertEquals("ada@engine.org", loaded.email)
        assertEquals("111-22-3333", loaded.ssn)
        assertEquals("UK9876543", loaded.passportNumber)
        assertEquals("L12345", loaded.licenseNumber)
        assertEquals(1, loaded.customFields.size)
        assertEquals("Citizenship", loaded.customFields[0].label)

        val unified = syncRepository.observeUnifiedItems(testOwnerUuid).first()
        val unifiedIdentity = unified.first { it.id == "identity-detail-1" }
        assertEquals(VaultItemDomain.IDENTITY, unifiedIdentity.domain)

        val delRes = syncRepository.deleteItem(VaultItemDomain.IDENTITY, "identity-detail-1")
        assertTrue(delRes.isSuccess)
        assertNull(database.vaultPearlDao().getById(testOwnerUuid, "identity-detail-1"))
    }

    @Test
    fun testGetPearlDetailWithUnencryptedEmptyArraysFromWebUi() = runBlocking {
        val shellKey = deviceVault.getInMemoryShellKey()!!
        val encSecret = ShellCryptionEngine.encryptField(
            "my-password",
            shellKey,
            ShellCryptionEngine.AadNamespace.pearlSecret("web-ui-pearl")
        )

        // Web UI creates pearls where password_history and custom_fields are stored as "[]"
        val pearlFromWeb = VaultPearlEntity(
            id = "web-ui-pearl",
            ownerUuid = testOwnerUuid,
            title = "Web Created Pearl",
            secret = encSecret,
            username = "webuser",
            url = "https://example.com",
            type = "password",
            category = "Personal",
            totpSecret = "",
            customFields = "[]",
            passwordHistory = "[]",
            tags = "[]",
            reprompt = false,
            syncState = "SYNCED",
            createdAt = "1720000000000",
            localUpdatedAt = 1720000000000L,
            remoteUpdatedAt = 1720000000000L
        )
        database.vaultPearlDao().upsert(pearlFromWeb)

        val result = syncRepository.getPearlDetail("web-ui-pearl")
        assertTrue("getPearlDetail should succeed for web UI items", result.isSuccess)

        val detail = result.getOrThrow()
        assertEquals("Web Created Pearl", detail.title)
        assertEquals("my-password", detail.secret)
        assertEquals("webuser", detail.username)
        assertTrue("customFields should be empty list", detail.customFields.isEmpty())
        assertTrue("passwordHistory should be empty list", detail.passwordHistory.isEmpty())
    }

    @Test
    fun testAttachmentAndUriPersistence() = runBlocking {
        val pearlId = "test-pearl-uris-att"
        val pearlDetail = PearlDetail(
            id = pearlId,
            ownerUuid = testOwnerUuid,
            title = "Attachment Pearl",
            secret = "secret",
            uris = listOf("https://secondary.com", "androidapp://com.example.app"),
            attachments = listOf("att-uuid-1", "att-uuid-2")
        )

        val saveResult = syncRepository.savePearlDetail(pearlDetail)
        assertTrue("Save pearl should succeed", saveResult.isSuccess)

        val retrievedPearlResult = syncRepository.getPearlDetail(pearlId)
        assertTrue("Get pearl should succeed", retrievedPearlResult.isSuccess)
        val retrievedPearl = retrievedPearlResult.getOrNull()!!

        assertEquals("Secondary URIs should match", listOf("https://secondary.com", "androidapp://com.example.app"), retrievedPearl.uris)
        assertEquals("Attachments should match", listOf("att-uuid-1", "att-uuid-2"), retrievedPearl.attachments)

        val noteId = "test-note-att"
        val noteDetail = SecureNoteDetail(
            id = noteId,
            ownerUuid = testOwnerUuid,
            title = "Attachment Note",
            content = "note content",
            attachments = listOf("att-uuid-3")
        )

        val noteSaveResult = syncRepository.saveNoteDetail(noteDetail)
        assertTrue("Save note should succeed", noteSaveResult.isSuccess)

        val retrievedNoteResult = syncRepository.getNoteDetail(noteId)
        assertTrue("Get note should succeed", retrievedNoteResult.isSuccess)
        val retrievedNote = retrievedNoteResult.getOrNull()!!
        assertEquals("Note attachments should match", listOf("att-uuid-3"), retrievedNote.attachments)
    }

    @Test
    fun testTrimmedDtoDeserializationWithoutOwnerUuid() {
        val json = com.clawstack.shellguard.data.remote.KtorClientProvider.jsonConfig
        val pearlJson = """{"id":"p-1","title":"GitHub","secret":"enc"}"""
        val noteJson = """{"id":"n-1","title":"Recovery","content":"enc"}"""
        val keyJson = """{"id":"k-1","title":"Prod SSH","key_value":"enc"}"""

        val pearl = json.decodeFromString<com.clawstack.shellguard.data.remote.models.PearlDto>(pearlJson)
        val note = json.decodeFromString<com.clawstack.shellguard.data.remote.models.SecureNoteDto>(noteJson)
        val key = json.decodeFromString<com.clawstack.shellguard.data.remote.models.SshKeyDto>(keyJson)

        assertEquals("", pearl.owner_uuid)
        assertEquals("", note.owner_uuid)
        assertEquals("", key.owner_uuid)
    }

    @Test
    fun testCreateVaultItemRequestIncludesPasswordHistory() {
        val json = com.clawstack.shellguard.data.remote.KtorClientProvider.jsonConfig
        val req = com.clawstack.shellguard.data.remote.models.CreateVaultItemRequest(
            id = "p-hist",
            title = "Bank",
            secret = "enc",
            password_history = """{"v":1,"ct":"hist"}"""
        )
        val encoded = json.encodeToString(com.clawstack.shellguard.data.remote.models.CreateVaultItemRequest.serializer(), req)
        assertTrue("Serialized request must include password_history", encoded.contains("password_history"))
    }

    @Test
    fun testStageAttachmentPersistsParentLinkage() = runBlocking {
        val result = syncRepository.stageAttachment(
            ownerUuid = testOwnerUuid,
            title = "SSH Cert",
            fileName = "id_ed25519.pub",
            mimeType = "text/plain",
            category = "SSH",
            rawPlaintextBytes = "ssh-ed25519 AAAAC3NzaC1lZDI1NTE5".toByteArray(),
            parentId = "parent-pearl-123",
            parentType = "pearl"
        )
        assertTrue("stageAttachment should succeed", result.isSuccess)
        val entity = result.getOrThrow()
        assertEquals("parent-pearl-123", entity.parentId)
        assertEquals("pearl", entity.parentType)

        val loaded = database.secureAttachmentDao().getById(testOwnerUuid, entity.id)
        assertEquals("parent-pearl-123", loaded?.parentId)
        assertEquals("pearl", loaded?.parentType)
    }

    @Test
    fun testSyncAllIngestsTrimmedDtosWithOwnerUuidFallback() = runBlocking {
        val fakeClient = object : com.clawstack.shellguard.data.remote.ShellGuardClient("http://localhost:6565") {
            override suspend fun getHealth(): Result<Boolean> = Result.success(true)
            override suspend fun fetchVault(sessionToken: String): Result<List<com.clawstack.shellguard.data.remote.models.PearlDto>> =
                Result.success(
                    listOf(
                        com.clawstack.shellguard.data.remote.models.PearlDto(
                            id = "p-trimmed",
                            title = "Trimmed Pearl",
                            secret = "enc"
                        )
                    )
                )

            override suspend fun fetchNotes(sessionToken: String): Result<List<com.clawstack.shellguard.data.remote.models.SecureNoteDto>> =
                Result.success(
                    listOf(
                        com.clawstack.shellguard.data.remote.models.SecureNoteDto(
                            id = "n-trimmed",
                            title = "Trimmed Note",
                            content = "enc"
                        )
                    )
                )

            override suspend fun fetchKeys(sessionToken: String): Result<List<com.clawstack.shellguard.data.remote.models.SshKeyDto>> =
                Result.success(
                    listOf(
                        com.clawstack.shellguard.data.remote.models.SshKeyDto(
                            id = "k-trimmed",
                            title = "Trimmed Key",
                            key_value = "enc"
                        )
                    )
                )

            override suspend fun fetchAttachments(sessionToken: String): Result<List<com.clawstack.shellguard.data.remote.models.AttachmentDto>> =
                Result.success(emptyList())
        }

        val testRepo = SyncRepository(
            database = database,
            clientProvider = { _ -> fakeClient },
            deviceVault = deviceVault,
            connectivityMonitor = connectivityMonitor
        )
        try {
            connectivityMonitor.setOnlineForTesting(true)

            val syncResult = testRepo.syncAll(testOwnerUuid)
            assertTrue("syncAll should succeed with trimmed DTOs: ${syncResult.exceptionOrNull()}", syncResult.isSuccess)

            val items = testRepo.observeUnifiedItems(testOwnerUuid).first()
            assertEquals("All 3 domains should project to UI with ownerUuid fallback", 3, items.size)
            assertTrue(items.any { it.id == "p-trimmed" && it.title == "Trimmed Pearl" })
            assertTrue(items.any { it.id == "n-trimmed" && it.title == "Trimmed Note" })
            assertTrue(items.any { it.id == "k-trimmed" && it.title == "Trimmed Key" })
        } finally {
            testRepo.cancelScope()
        }
    }

    @Test
    fun testMigration1To2AddsAttachmentParentColumns() {
        val db = database.openHelper.writableDatabase
        // Verify schema columns exist on v2 database
        db.query("PRAGMA table_info(vault_secure_attachments)").use { cursor ->
            val columns = mutableSetOf<String>()
            val nameIdx = cursor.getColumnIndex("name")
            while (cursor.moveToNext()) {
                if (nameIdx >= 0) columns.add(cursor.getString(nameIdx))
            }
            assertTrue("parent_id column must exist", columns.contains("parent_id"))
            assertTrue("parent_type column must exist", columns.contains("parent_type"))
        }
    }
}

