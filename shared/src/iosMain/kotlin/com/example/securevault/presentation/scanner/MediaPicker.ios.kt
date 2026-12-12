package com.example.securevault.presentation.scanner

import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import kotlinx.cinterop.*
import platform.darwin.NSObject
import platform.Foundation.*
import platform.UIKit.*
import platform.darwin.dispatch_async
import platform.darwin.dispatch_get_main_queue
import platform.posix.memcpy
import org.jetbrains.skia.Image as SkiaImage

@OptIn(ExperimentalForeignApi::class)
class IOSImagePickerDelegate(
    private val onImagePicked: (ByteArray?) -> Unit,
    private val onDismiss: () -> Unit
) : NSObject(), UIImagePickerControllerDelegateProtocol, UINavigationControllerDelegateProtocol {

    override fun imagePickerController(picker: UIImagePickerController, didFinishPickingMediaWithInfo: Map<Any?, *>) {
        NSLog("IOSImagePickerDelegate: Image picked successfully")
        val image = didFinishPickingMediaWithInfo[UIImagePickerControllerOriginalImage] as? UIImage
        if (image != null) {
            val imageData = UIImageJPEGRepresentation(image, 0.85)
            if (imageData != null) {
                val length = imageData.length.toInt()
                val bytes = ByteArray(length)
                memcpy(bytes.refTo(0), imageData.bytes, length.toULong())
                onImagePicked(bytes)
            } else {
                onImagePicked(null)
            }
        } else {
            onImagePicked(null)
        }
        picker.dismissViewControllerAnimated(true) {
            onDismiss()
        }
    }

    override fun imagePickerControllerDidCancel(picker: UIImagePickerController) {
        NSLog("IOSImagePickerDelegate: Image picking cancelled")
        picker.dismissViewControllerAnimated(true) {
            onDismiss()
        }
        onImagePicked(null)
    }
}

@Composable
actual fun rememberMediaPicker(onImagePicked: (ByteArray?) -> Unit): MediaPickerLauncher {
    var activeDelegate by remember { mutableStateOf<IOSImagePickerDelegate?>(null) }

    fun getTopViewController(): UIViewController? {
        val keyWindow = UIApplication.sharedApplication.connectedScenes
            .mapNotNull { it as? UIWindowScene }
            .flatMap { it.windows }
            .firstOrNull { (it as? UIWindow)?.isKeyWindow() == true } as? UIWindow

        var topController = keyWindow?.rootViewController
            ?: UIApplication.sharedApplication.keyWindow?.rootViewController

        while (topController?.presentedViewController != null) {
            topController = topController.presentedViewController
        }
        return topController
    }

    fun presentPicker(sourceType: UIImagePickerControllerSourceType) {
        if (sourceType == UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera &&
            !UIImagePickerController.isSourceTypeAvailable(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
        ) {
            NSLog("MediaPicker iOS: Camera hardware is not available on Simulator")
            dispatch_async(dispatch_get_main_queue()) {
                val alert = UIAlertController.alertControllerWithTitle(
                    title = "Camera Unavailable",
                    message = "Camera hardware is not available on iOS Simulator. Please use Gallery.",
                    preferredStyle = UIAlertControllerStyleAlert
                )
                alert.addAction(UIAlertAction.actionWithTitle("OK", UIAlertActionStyleDefault, null))
                getTopViewController()?.presentViewController(alert, animated = true, completion = null)
            }
            return
        }

        dispatch_async(dispatch_get_main_queue()) {
            NSLog("MediaPicker iOS: Presenting UIImagePickerController with sourceType=$sourceType")
            val picker = UIImagePickerController().apply {
                this.sourceType = sourceType
                allowsEditing = false
            }
            val delegate = IOSImagePickerDelegate(
                onImagePicked = onImagePicked,
                onDismiss = { activeDelegate = null }
            )
            activeDelegate = delegate
            picker.delegate = delegate

            val topVC = getTopViewController()
            if (topVC != null) {
                topVC.presentViewController(picker, animated = true, completion = {
                    NSLog("MediaPicker iOS: Picker presented successfully")
                })
            } else {
                NSLog("MediaPicker iOS Error: Top UIViewController is null")
            }
        }
    }

    return MediaPickerLauncher(
        launchCamera = {
            presentPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypeCamera)
        },
        launchGallery = {
            presentPicker(UIImagePickerControllerSourceType.UIImagePickerControllerSourceTypePhotoLibrary)
        }
    )
}

actual fun ByteArray.toImageBitmap(): ImageBitmap? {
    return try {
        val skiaImage = SkiaImage.makeFromEncoded(this)
        skiaImage.toComposeImageBitmap()
    } catch (_: Exception) {
        null
    }
}
