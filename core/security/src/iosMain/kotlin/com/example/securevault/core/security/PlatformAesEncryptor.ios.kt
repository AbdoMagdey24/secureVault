package com.example.securevault.core.security

import kotlinx.cinterop.*
import platform.CoreCrypto.*
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class PlatformAesEncryptor actual constructor(
    secretKey: String,
    iv: String
) : Encryptor {

    private val keyBytes = deriveKeyBytes(secretKey)
    private val ivBytes = deriveIvBytes(iv)

    actual override fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""

        val data = plainText.encodeToByteArray()
        val bufferSize = data.size + kCCBlockSizeAES128.toInt()
        val encryptedData = ByteArray(bufferSize)

        memScoped {
            val keyPtr = keyBytes.refTo(0).getPointer(this)
            val ivPtr = ivBytes.refTo(0).getPointer(this)
            val dataPtr = if (data.isNotEmpty()) data.refTo(0).getPointer(this) else null
            val encryptedPtr = encryptedData.refTo(0).getPointer(this)
            val bytesReturned = alloc<ULongVar>()

            val status = CCCrypt(
                kCCEncrypt,
                kCCAlgorithmAES,
                kCCOptionPKCS7Padding,
                keyPtr,
                keyBytes.size.toULong(),
                ivPtr,
                dataPtr,
                data.size.toULong(),
                encryptedPtr,
                bufferSize.toULong(),
                bytesReturned.ptr
            )

            if (status == kCCSuccess) {
                val actualSize = bytesReturned.value.toInt()
                val resultBytes = encryptedData.copyOfRange(0, actualSize)
                val nsData = NSData.create(
                    bytes = resultBytes.refTo(0).getPointer(this),
                    length = resultBytes.size.toULong()
                )
                return nsData.base64EncodedStringWithOptions(0u)
            }
        }
        return ""
    }

    actual override fun decrypt(cipherText: String): String {
        if (cipherText.isEmpty()) return ""

        val nsData = NSData.create(base64EncodedString = cipherText, options = 0u) ?: return ""
        val length = nsData.length.toInt()
        if (length == 0) return ""

        val encryptedBytes = ByteArray(length)
        val decryptedData = ByteArray(length + kCCBlockSizeAES128.toInt())

        memScoped {
            nsData.getBytes(encryptedBytes.refTo(0).getPointer(this), nsData.length)

            val keyPtr = keyBytes.refTo(0).getPointer(this)
            val ivPtr = ivBytes.refTo(0).getPointer(this)
            val dataPtr = encryptedBytes.refTo(0).getPointer(this)
            val decryptedPtr = decryptedData.refTo(0).getPointer(this)
            val bytesReturned = alloc<ULongVar>()

            val status = CCCrypt(
                kCCDecrypt,
                kCCAlgorithmAES,
                kCCOptionPKCS7Padding,
                keyPtr,
                keyBytes.size.toULong(),
                ivPtr,
                dataPtr,
                encryptedBytes.size.toULong(),
                decryptedPtr,
                decryptedData.size.toULong(),
                bytesReturned.ptr
            )

            if (status == kCCSuccess) {
                val actualSize = bytesReturned.value.toInt()
                return decryptedData.copyOfRange(0, actualSize).decodeToString()
            }
        }
        return ""
    }

    companion object {
        private fun deriveKeyBytes(key: String): ByteArray {
            val bytes = key.encodeToByteArray()
            return when {
                bytes.size >= 32 -> bytes.copyOf(32)
                bytes.size >= 24 -> bytes.copyOf(24)
                bytes.size >= 16 -> bytes.copyOf(16)
                else -> bytes.copyOf(16)
            }
        }

        private fun deriveIvBytes(iv: String): ByteArray {
            val bytes = iv.encodeToByteArray()
            return bytes.copyOf(16)
        }
    }
}
