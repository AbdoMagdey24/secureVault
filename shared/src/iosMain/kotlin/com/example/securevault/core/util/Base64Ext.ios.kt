package com.example.securevault.core.util

import kotlinx.cinterop.*
import platform.Foundation.*

@OptIn(ExperimentalForeignApi::class)
actual fun ByteArray.toBase64String(): String {
    if (this.isEmpty()) return ""
    return memScoped {
        val nsData = NSData.dataWithBytes(this@toBase64String.refTo(0).getPointer(this), this@toBase64String.size.toULong())
        nsData.base64EncodedStringWithOptions(0u)
    }
}

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual fun String.decodeBase64ToByteArray(): ByteArray {
    if (this.isBlank()) return byteArrayOf()
    val nsData = NSData.create(base64Encoding = this) ?: return byteArrayOf()
    val length = nsData.length.toInt()
    if (length == 0) return byteArrayOf()
    val bytes = ByteArray(length)
    memScoped {
        val buffer = bytes.refTo(0).getPointer(this)
        nsData.getBytes(buffer, nsData.length)
    }
    return bytes
}
