package com.controlcal.app.data.security

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.runBlocking
import java.io.File
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataStoreWrappedKeyStoreTest {

    @Before
    fun cleanState() {
        ensureStoreInitialized()
        store.delete()
    }

    @After
    fun cleanStateAfter() {
        store.delete()
    }

    @Test
    fun writeThenReadRoundTrips() {
        val key = ByteArray(32) { it.toByte() }

        store.write(key)

        assertArrayEquals(key, store.read())
    }

    @Test
    fun readOnEmptyStoreReturnsNull() {
        assertNull(store.read())
    }

    @Test
    fun deleteClearsTheKey() {
        store.write(ByteArray(32) { 7 })

        store.delete()

        assertNull(store.read())
    }

    @Test
    fun readOfForeignValueDoesNotCrash() {
        // The value is opaque ciphertext; whatever is there is decoded and
        // returned for the resolver to reject if unwrapping fails.
        store.write(ByteArray(48) { 0x0F })

        val read = store.read()
        assertArrayEquals(ByteArray(48) { 0x0F }, read)
    }

    @Test
    fun readMigratesFromLegacyStoreAndClearsLegacyEntry() {
        val legacyOnlyWrapper = DataStoreWrappedKeyStore(legacyDataStore)
        val key = ByteArray(32) { (it + 10).toByte() }
        legacyOnlyWrapper.write(key)

        val migrated = store.read()

        assertArrayEquals(key, migrated)
        assertNull(legacyOnlyWrapper.read())
        assertArrayEquals(key, DataStoreWrappedKeyStore(dataStore).read())
    }

    @Test
    fun readOfCorruptBase64ReturnsEmptyBlobWithoutCrashing() {
        runBlocking {
            dataStore.edit { prefs ->
                // Length % 4 == 1 is guaranteed to throw IllegalArgumentException in android.util.Base64.decode
                prefs[stringPreferencesKey("wrapped_db_key")] = "a"
            }
        }

        val read = store.read()
        assertArrayEquals(ByteArray(0), read)
    }

    companion object {
        // One DataStore instance per file, shared by every test in the class.
        private lateinit var dataStore: DataStore<Preferences>
        private lateinit var legacyDataStore: DataStore<Preferences>
        private lateinit var store: DataStoreWrappedKeyStore

        private fun ensureStoreInitialized() {
            if (::store.isInitialized) return
            val context = ApplicationProvider.getApplicationContext<Context>()
            val file = File(context.filesDir, "test_key_store.preferences_pb").apply { delete() }
            val legacyFile = File(context.filesDir, "test_legacy_store.preferences_pb").apply { delete() }
            dataStore = PreferenceDataStoreFactory.create { file }
            legacyDataStore = PreferenceDataStoreFactory.create { legacyFile }
            store = DataStoreWrappedKeyStore(dataStore, legacyDataStore)
        }
    }
}

