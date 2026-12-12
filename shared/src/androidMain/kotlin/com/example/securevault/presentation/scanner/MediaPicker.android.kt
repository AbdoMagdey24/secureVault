package com.example.securevault.presentation.scanner

import android.Manifest
import android.content.ActivityNotFoundException
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import java.io.ByteArrayInputStream
import java.io.File

@Composable
actual fun rememberMediaPicker(onImagePicked: (ByteArray?) -> Unit): MediaPickerLauncher {
    val context = LocalContext.current
    var tempPhotoUri by remember { mutableStateOf<Uri?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            onImagePicked(bytes)
        } else {
            onImagePicked(null)
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempPhotoUri != null) {
            val bytes = context.contentResolver.openInputStream(tempPhotoUri!!)?.use { it.readBytes() }
            onImagePicked(bytes)
        } else {
            onImagePicked(null)
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            try {
                val photoFile = File(context.cacheDir, "camera_capture_${System.currentTimeMillis()}.jpg")
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
                tempPhotoUri = uri
                cameraLauncher.launch(uri)
            } catch (e: ActivityNotFoundException) {
                e.printStackTrace()
            }
        }
    }

    return MediaPickerLauncher(
        launchCamera = {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        },
        launchGallery = {
            galleryLauncher.launch("image/*")
        }
    )
}

actual fun ByteArray.toImageBitmap(): ImageBitmap? {
    return try {
        val inputStream = ByteArrayInputStream(this)
        val exif = ExifInterface(inputStream)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val bitmap = BitmapFactory.decodeByteArray(this, 0, this.size)
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }

        val rotatedBitmap = Bitmap.createBitmap(
            bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
        )
        rotatedBitmap.asImageBitmap()
    } catch (e: Exception) {
        try {
            val bitmap = BitmapFactory.decodeByteArray(this, 0, this.size)
            bitmap?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
