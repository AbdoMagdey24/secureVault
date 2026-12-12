package com.example.securevault.core.network.security

expect class PayloadEncryptor() {
    fun encrypt(plainText: String): String
}
