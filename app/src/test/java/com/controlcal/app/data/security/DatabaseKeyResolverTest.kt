package com.controlcal.app.data.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DatabaseKeyResolverTest {

    private val cipher = FakeKeyCipher()
    private val store = FakeWrappedKeyStore()
    private val keyManager = DbKeyManager(cipher, FakeSecureRandom(0x2A))

    @Test
    fun firstRunGeneratesAndStoresWrappedKey() {
        var lostHandled = false
        val resolver = DatabaseKeyResolver(store, keyManager) { lostHandled = true }

        val key = resolver.resolve()

        assertEquals(DbKeyManager.KEY_LENGTH_BYTES, key.size)
        assertEquals(1, store.writes)
        assertNotNull(store.stored)
        // The stored blob is the wrapped form, not the plain key.
        assertTrue(!key.contentEquals(store.stored!!))
        // No data loss path on a clean first run.
        assertTrue(!lostHandled)
    }

    @Test
    fun secondRunReusesTheStoredKey() {
        val resolver = DatabaseKeyResolver(store, keyManager)
        val first = resolver.resolve()
        val second = resolver.resolve()

        assertArrayEquals(first, second)
        // Wrapped key written exactly once (first run), reused afterwards.
        assertEquals(1, store.writes)
    }

    @Test
    fun keyLossDeletesFilesAndStartsFresh() {
        // Simulate an unwrappable stored blob: keystore key gone after a
        // forced restore, or corrupt DataStore.
        store.write(ByteArray(64) { 0x33 })
        cipher.failDecrypt = true
        var lostHandled = 0
        val resolver = DatabaseKeyResolver(store, keyManager) { lostHandled++ }

        val key = resolver.resolve()

        assertEquals(1, lostHandled)
        assertEquals(DbKeyManager.KEY_LENGTH_BYTES, key.size)
        // The unwrappable blob was replaced by a fresh wrapped key.
        assertEquals(2, store.writes)
        cipher.failDecrypt = false
        assertArrayEquals(key, keyManager.unwrap(store.read()!!))
    }

    @Test
    fun emptyStoreIsATranquilFirstRun() {
        var lostHandled = false
        val resolver = DatabaseKeyResolver(store, keyManager) { lostHandled = true }

        resolver.resolve()

        assertTrue(!lostHandled)
        assertNotNull(store.stored)
    }

    @Test
    fun emptyStoreWithExistingDatabaseDeletesFilesAndStartsFresh() {
        var lostHandled = 0
        val resolver = DatabaseKeyResolver(
            keyStore = store,
            keyManager = keyManager,
            hasExistingDatabase = { true },
            onKeyLost = { lostHandled++ },
        )

        val key = resolver.resolve()

        assertEquals(1, lostHandled)
        assertEquals(DbKeyManager.KEY_LENGTH_BYTES, key.size)
        assertEquals(1, store.writes)
    }

    @Test
    fun writeFailureWipesGeneratedKeyInMemory() {
        var capturedPlainKey: ByteArray? = null
        val trackingCipher = object : KeyCipher {
            override fun encrypt(plain: ByteArray): ByteArray {
                capturedPlainKey = plain
                return cipher.encrypt(plain)
            }

            override fun decrypt(data: ByteArray): ByteArray = cipher.decrypt(data)
        }
        val failingStore = object : WrappedKeyStoreIO {
            override fun read(): ByteArray? = null
            override fun write(wrapped: ByteArray) {
                throw IllegalStateException("Disk full")
            }
            override fun delete() = Unit
        }
        val resolver = DatabaseKeyResolver(
            keyStore = failingStore,
            keyManager = DbKeyManager(trackingCipher, FakeSecureRandom(0x55)),
        )

        try {
            resolver.resolve()
            throw AssertionError("Expected IllegalStateException")
        } catch (_: IllegalStateException) {
            // Expected
        }

        assertNotNull(capturedPlainKey)
        assertTrue(capturedPlainKey!!.all { it == 0.toByte() })
    }

    @Test
    fun transientKeystoreErrorDoesNotDeleteDataOrKey() {
        val existingBlob = ByteArray(64) { 0x42 }
        store.write(existingBlob)
        var lostHandled = 0
        var deleteCalled = false
        val trackingStore = object : WrappedKeyStoreIO {
            override fun read(): ByteArray? = store.read()
            override fun write(wrapped: ByteArray) = store.write(wrapped)
            override fun delete() {
                deleteCalled = true
                store.delete()
            }
        }
        val unavailableCipher = object : KeyCipher {
            override fun encrypt(plain: ByteArray): ByteArray = cipher.encrypt(plain)
            override fun decrypt(data: ByteArray): ByteArray {
                throw KeyUnavailableException("TEE busy")
            }
        }
        val resolver = DatabaseKeyResolver(
            keyStore = trackingStore,
            keyManager = DbKeyManager(unavailableCipher, FakeSecureRandom(0x11)),
            onKeyLost = { lostHandled++ },
        )

        try {
            resolver.resolve()
            throw AssertionError("Expected KeyUnavailableException")
        } catch (_: KeyUnavailableException) {
            // Expected: transient error propagates without wiping data
        }

        assertEquals(0, lostHandled)
        assertTrue(!deleteCalled)
        assertArrayEquals(existingBlob, store.read())
    }
}

