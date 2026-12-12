package com.example.securevault.presentation.scanner

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap

class MediaPickerLauncher(
    val launchCamera: () -> Unit,
    val launchGallery: () -> Unit
)

@Composable
expect fun rememberMediaPicker(onImagePicked: (ByteArray?) -> Unit): MediaPickerLauncher

expect fun ByteArray.toImageBitmap(): ImageBitmap?
