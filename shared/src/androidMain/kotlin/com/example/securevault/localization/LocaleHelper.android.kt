package com.example.securevault.localization

import java.util.Locale

actual fun changeAppLocale(languageCode: String) {
    val locale = Locale.forLanguageTag(languageCode)
    Locale.setDefault(locale)
}
