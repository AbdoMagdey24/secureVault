package com.example.securevault.localization

import platform.Foundation.NSUserDefaults

actual fun changeAppLocale(languageCode: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(languageCode), forKey = "AppleLanguages")
    NSUserDefaults.standardUserDefaults.synchronize()
}
