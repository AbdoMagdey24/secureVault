package com.example.securevault.presentation.scanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun QrScannerCameraView(
    onQrScanned: (String) -> Unit,
    modifier: Modifier = Modifier
)
