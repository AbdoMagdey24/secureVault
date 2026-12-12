package com.example.securevault.core.network.security

import kotlinx.cinterop.*
import platform.CoreCrypto.*
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class PayloadEncryptor actual constructor() {
    private val keyBytes = byteArrayOf(
        0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07,
        0x08, 0x09, 0x0a, 0x0b, 0x0c, 0x0d, 0x0e, 0x0f,
        0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17,
        0x18, 0x19, 0x1a, 0x1b, 0x1c, 0x1d, 0x1e, 0x1f
    )

    actual fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""

        val iv = ByteArray(16)
        val data = plainText.encodeToByteArray()
        val bufferSize = data.size + 16
        val encryptedData = ByteArray(bufferSize)

        memScoped {
            val keyPtr = keyBytes.refTo(0).getPointer(this)
            val ivPtr = iv.refTo(0).getPointer(this)
            val dataPtr = data.refTo(0).getPointer(this)
            val encryptedPtr = encryptedData.refTo(0).getPointer(this)
            val bytesReturned = alloc<ULongVar>()

            val status = CCCrypt(
                0u,
                0u,
                1u,
                keyPtr,
                keyBytes.size.toULong(),
                ivPtr,
                dataPtr,
                data.size.toULong(),
                encryptedPtr,
                bufferSize.toULong(),
                bytesReturned.ptr
            )

            if (status == 0) {
                val actualSize = bytesReturned.value.toInt()
                val combined = iv + encryptedData.copyOfRange(0, actualSize)
                val nsData = NSData.create(
                    bytes = combined.refTo(0).getPointer(this),
                    length = combined.size.toULong()
                )
                return nsData.base64EncodedStringWithOptions(0u)
            }
        }
        return plainText
    }
}
