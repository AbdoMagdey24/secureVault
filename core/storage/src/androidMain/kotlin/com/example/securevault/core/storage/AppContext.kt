package com.example.securevault.core.storage

import android.content.Context

object AppContext {
    private var applicationContext: Context? = null

    fun setUp(context: Context) {
        applicationContext = context.applicationContext
    }

    fun get(): Context {
        return applicationContext ?: error("AppContext is not initialized. Call AppContext.setUp(context) first.")
    }
}
