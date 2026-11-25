package com.controlcal.app.data.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.AEADBadTagException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject

/**
 * Wraps and unwraps the database key. Kept behind an interface so the pure
 * key-management logic can be unit tested with an in-memory fake.
 */
interface KeyCipher {
    /** Encrypts [plain] and returns `IV || ciphertext` (GCM tag appended). */
    fun encrypt(plain: ByteArray): ByteArray

    /** Decrypts the `IV || ciphertext` blob produced by [encrypt]. */
    fun decrypt(data: ByteArray): ByteArray
}

/** The wrapped key can never be decrypted again (keystore key gone/invalidated or blob corrupt). */
class KeyWrapException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * The Keystore failed in a way that may be temporary. The wrapped key may still be valid,
 * so callers must NOT treat this as key loss and must NOT delete any data.
 */
class KeyUnavailableException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * AES-256-GCM wrapper backed by a non-exportable key held in the Android
 * Keystore. The key never leaves the Keystore and never requires user
 * authentication, so the database can be opened right at app start.
 */
class KeystoreKeyCipher @Inject constructor() : KeyCipher {

    override fun encrypt(plain: ByteArray): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val iv = cipher.iv
        return iv + cipher.doFinal(plain)
    }

    override fun decrypt(data: ByteArray): ByteArray {
        if (data.size <= IV_LENGTH_BYTES) {
            throw KeyWrapException("Wrapped key blob too short")
        }
        val key = try {
            loadKey()
        } catch (e: GeneralSecurityException) {
            throw KeyUnavailableException("Keystore could not be read", e)
        } catch (e: ProviderException) {
            throw KeyUnavailableException("Keystore provider failure", e)
        } ?: throw KeyWrapException("Keystore key not found")

        return try {
            val iv = data.copyOfRange(0, IV_LENGTH_BYTES)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BITS, iv))
            cipher.doFinal(data, IV_LENGTH_BYTES, data.size - IV_LENGTH_BYTES)
        } catch (e: KeyPermanentlyInvalidatedException) {
            throw KeyWrapException("Keystore key permanently invalidated", e)
        } catch (e: AEADBadTagException) {
            throw KeyWrapException("Wrapped key does not authenticate", e)
        } catch (e: GeneralSecurityException) {
            throw KeyUnavailableException("Keystore cipher failure", e)
        } catch (e: ProviderException) {
            throw KeyUnavailableException("Keystore provider failure", e)
        }
    }

    /** Returns the existing keystore key, or null if the alias does not exist. Never creates one. */
    private fun loadKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(KEY_ALIAS, null) as? SecretKey
    }

    /** Gets the keystore key, generating it on first use (encryption only). */
    private fun getOrCreateKey(): SecretKey {
        loadKey()?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        generator.init(
            KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(KEY_SIZE_BITS)
                .build(),
        )
        return generator.generateKey()
    }

    companion object {
        const val KEY_ALIAS = "controlcal_db_wrap_key"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_SIZE_BITS = 256
        private const val TAG_LENGTH_BITS = 128

        /** GCM default IV length: 12 bytes. */
        private const val IV_LENGTH_BYTES = 12
    }
}
