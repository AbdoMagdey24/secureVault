package com.example.securevault.core.storage

actual class ValueEncryptor actual constructor() {
    actual fun encrypt(plainText: String): String = plainText
    actual fun decrypt(cipherText: String): String = cipherText
}
