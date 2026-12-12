package com.example.securevault.core.storage

import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.KeychainSettings
import com.russhwolf.settings.Settings

@OptIn(ExperimentalSettingsImplementation::class)
actual fun createEncryptedSettings(): Settings {
    return KeychainSettings(service = "com.example.securevault.prefs")
}
