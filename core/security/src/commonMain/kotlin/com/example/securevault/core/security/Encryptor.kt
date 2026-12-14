package com.example.securevault.core.security

interface Encryptor {
    fun encrypt(plainText: String): String
    fun decrypt(cipherText: String): String
}
