package com.example.securevault.core.security

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class PlatformAesEncryptor actual constructor(
    secretKey: String,
    iv: String
) : Encryptor {

    private val keySpec = SecretKeySpec(deriveKeyBytes(secretKey), "AES")
    private val ivSpec = IvParameterSpec(deriveIvBytes(iv))

    actual override fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return try {
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encryptedBytes, Base64.NO_WRAP)
        } catch (_: Exception) {
            ""
        }
    }

    actual override fun decrypt(cipherText: String): String {
        if (cipherText.isEmpty()) return ""
        return try {
            val encryptedBytes = Base64.decode(cipherText, Base64.NO_WRAP)
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec)
            val decryptedBytes = cipher.doFinal(encryptedBytes)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    companion object {
        private fun deriveKeyBytes(key: String): ByteArray {
            val bytes = key.toByteArray(Charsets.UTF_8)
            return when {
                bytes.size >= 32 -> bytes.copyOf(32)
                bytes.size >= 24 -> bytes.copyOf(24)
                bytes.size >= 16 -> bytes.copyOf(16)
                else -> bytes.copyOf(16)
            }
        }

        private fun deriveIvBytes(iv: String): ByteArray {
            val bytes = iv.toByteArray(Charsets.UTF_8)
            return bytes.copyOf(16)
        }
    }
}
