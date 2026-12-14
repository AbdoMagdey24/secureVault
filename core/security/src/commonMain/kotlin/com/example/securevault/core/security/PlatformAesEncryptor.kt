package com.example.securevault.core.security

expect class PlatformAesEncryptor(secretKey: String, iv: String) : Encryptor {
    override fun encrypt(plainText: String): String
    override fun decrypt(cipherText: String): String
}
