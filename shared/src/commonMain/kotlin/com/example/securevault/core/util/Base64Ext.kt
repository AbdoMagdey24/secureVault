package com.example.securevault.core.util

expect fun ByteArray.toBase64String(): String
expect fun String.decodeBase64ToByteArray(): ByteArray
