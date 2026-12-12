package com.example.securevault.core.util

import android.util.Base64

actual fun ByteArray.toBase64String(): String {
    return Base64.encodeToString(this, Base64.NO_WRAP)
}

actual fun String.decodeBase64ToByteArray(): ByteArray {
    return Base64.decode(this, Base64.DEFAULT)
}
