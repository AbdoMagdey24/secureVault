package com.example.securevault.core.storage

import com.example.securevault.core.security.Encryptor
import com.russhwolf.settings.Settings
import org.koin.core.annotation.Named

interface SessionStorage {
    fun saveToken(token: String)
    fun getToken(): String?
    fun saveUserId(userId: String)
    fun getUserId(): String?
    fun clearSession()
    fun hasToken(): Boolean
}

class DefaultSessionStorage(
    @Named("storage") private val encryptor: Encryptor,
    private val settings: Settings = createEncryptedSettings()
) : SessionStorage {

    override fun saveToken(token: String) {
        val encrypted = encryptor.encrypt(token)
        settings.putString(KEY_TOKEN, encrypted)
    }

    override fun getToken(): String? {
        val encrypted = settings.getStringOrNull(KEY_TOKEN) ?: return null
        return try {
            encryptor.decrypt(encrypted)
        } catch (_: Exception) {
            null
        }
    }

    override fun saveUserId(userId: String) {
        val encrypted = encryptor.encrypt(userId)
        settings.putString(KEY_USER_ID, encrypted)
    }

    override fun getUserId(): String? {
        val encrypted = settings.getStringOrNull(KEY_USER_ID) ?: return null
        return try {
            encryptor.decrypt(encrypted)
        } catch (_: Exception) {
            null
        }
    }

    override fun clearSession() {
        settings.remove(KEY_TOKEN)
        settings.remove(KEY_USER_ID)
    }

    override fun hasToken(): Boolean {
        return !getToken().isNullOrBlank()
    }

    companion object {
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "auth_user_id"
    }
}
