package com.example.securevault.core.storage

import android.content.Context
import com.russhwolf.settings.Settings
import com.russhwolf.settings.SharedPreferencesSettings

actual fun createEncryptedSettings(): Settings {
    val context = AppContext.get()
    val sharedPreferences = context.getSharedPreferences("secure_vault_prefs", Context.MODE_PRIVATE)
    return SharedPreferencesSettings(sharedPreferences)
}
