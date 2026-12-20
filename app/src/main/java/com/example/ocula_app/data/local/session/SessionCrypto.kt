package com.example.ocula_app.data.local.session

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class EncryptedBlob(
    val iv: ByteArray,
    val ciphertext: ByteArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EncryptedBlob) return false
        return iv.contentEquals(other.iv) && ciphertext.contentEquals(other.ciphertext)
    }

    override fun hashCode(): Int {
        var result = iv.contentHashCode()
        result = 31 * result + ciphertext.contentHashCode()
        return result
    }
}

class SessionCryptoException(
    message: String,
    cause: Throwable? = null,
) : Exception(message, cause)

interface SessionCrypto {
    fun encrypt(plaintext: ByteArray): EncryptedBlob
    fun decrypt(blob: EncryptedBlob): ByteArray
}

class AndroidKeystoreSessionCrypto(
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
) : SessionCrypto {

    override fun encrypt(plaintext: ByteArray): EncryptedBlob {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            EncryptedBlob(
                iv = cipher.iv,
                ciphertext = cipher.doFinal(plaintext),
            )
        } catch (e: GeneralSecurityException) {
            throw SessionCryptoException("KEYSTORE_ENCRYPT_FAILED", e)
        } catch (e: IllegalArgumentException) {
            throw SessionCryptoException("KEYSTORE_ENCRYPT_FAILED", e)
        } catch (e: IllegalStateException) {
            throw SessionCryptoException("KEYSTORE_ENCRYPT_FAILED", e)
        }
    }

    override fun decrypt(blob: EncryptedBlob): ByteArray {
        return try {
            val key = getExistingKey() ?: throw SessionCryptoException("KEYSTORE_UNAVAILABLE")
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, blob.iv))
            cipher.doFinal(blob.ciphertext)
        } catch (e: SessionCryptoException) {
            throw e
        } catch (e: GeneralSecurityException) {
            throw SessionCryptoException("KEYSTORE_DECRYPT_FAILED", e)
        } catch (e: IllegalArgumentException) {
            throw SessionCryptoException("KEYSTORE_DECRYPT_FAILED", e)
        } catch (e: IllegalStateException) {
            throw SessionCryptoException("KEYSTORE_DECRYPT_FAILED", e)
        }
    }

    private fun getExistingKey(): SecretKey? {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        return keyStore.getKey(keyAlias, null) as? SecretKey
    }

    private fun getOrCreateKey(): SecretKey {
        getExistingKey()?.let { return it }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setKeySize(KEY_SIZE_BITS)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(false)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val DEFAULT_KEY_ALIAS = "ocula_session_v1"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val KEY_SIZE_BITS = 256
        const val GCM_TAG_LENGTH_BITS = 128
    }
}