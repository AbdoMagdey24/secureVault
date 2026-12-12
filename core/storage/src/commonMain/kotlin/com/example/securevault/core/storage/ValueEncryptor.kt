package com.example.securevault.core.storage

expect class ValueEncryptor() {
    fun encrypt(plainText: String): String
    fun decrypt(cipherText: String): String
}
