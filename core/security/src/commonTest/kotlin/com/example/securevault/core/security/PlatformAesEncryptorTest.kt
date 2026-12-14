package com.example.securevault.core.security

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PlatformAesEncryptorTest {

    private val encryptor = PlatformAesEncryptor(
        secretKey = "TestSecretKey32BytesLongForAesTest!",
        iv = "TestIv16BytesLong"
    )

    @Test
    fun testEncryptionAndDecryption() {
        val originalText = "Hello, SecureVault Multiplatform!"
        val encrypted = encryptor.encrypt(originalText)

        assertNotEquals(originalText, encrypted)
        assertTrue(encrypted.isNotEmpty())

        val decrypted = encryptor.decrypt(encrypted)
        assertEquals(originalText, decrypted)
    }

    @Test
    fun testEmptyInput() {
        assertEquals("", encryptor.encrypt(""))
        assertEquals("", encryptor.decrypt(""))
    }

    @Test
    fun testKeySeparation() {
        val encryptorA = PlatformAesEncryptor("KeyA123456789012345678901234567890", "Iv12345678901234")
        val encryptorB = PlatformAesEncryptor("KeyB123456789012345678901234567890", "Iv12345678901234")

        val plainText = "Sensitive Data"
        val encryptedA = encryptorA.encrypt(plainText)

        // Decrypting with a different key should fail or return empty string
        val decryptedB = encryptorB.decrypt(encryptedA)
        assertNotEquals(plainText, decryptedB)
    }
}
