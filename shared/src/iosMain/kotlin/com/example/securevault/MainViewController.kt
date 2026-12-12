package com.example.securevault

import androidx.compose.ui.window.ComposeUIViewController
import com.example.securevault.di.initKoin
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController {
    initKoin()
    return ComposeUIViewController {
        App()
    }
}
