package com.example.photochooser

import android.content.ActivityNotFoundException
import android.content.Intent
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import java.io.IOException

@Composable
fun PhotoRoute(viewModel: PhotoChooserViewModel = viewModel()) {
    val context = LocalContext.current
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) {
        viewModel.finishCapture(it)
    }
    val pickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri == null) {
            viewModel.showMessage("Image selection canceled.")
        } else {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                viewModel.selectImage(uri.toString())
            } catch (e: SecurityException) {
                Log.e("PhotoChooser", "Could not retain URI access", e)
                viewModel.showMessage("Access to this image could not be retained.")
            } catch (e: IllegalArgumentException) {
                Log.e("PhotoChooser", "Provider does not support persistent access", e)
                viewModel.showMessage("This image provider does not allow access to be retained.")
            }
        }
    }

    PhotoScreen(
        state = viewModel.uiState,
        onTakePhoto = {
            try {
                val uri = PhotoFiles.createUri(context)
                viewModel.beginCapture(uri.toString())
                cameraLauncher.launch(uri)
            } catch (e: ActivityNotFoundException) {
                viewModel.captureFailed("No camera app is available.")
            } catch (e: SecurityException) {
                viewModel.captureFailed("The camera could not access the photo destination.")
            } catch (e: IOException) {
                viewModel.captureFailed("Could not create a photo file.")
            } catch (e: IllegalArgumentException) {
                viewModel.captureFailed("Check the FileProvider configuration.")
            }
        },
        onChooseImage = {
            pickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onPublishImage = viewModel::publishCurrentImage,
        onImageLoadError = { viewModel.showMessage("This image cannot be opened or access was revoked.") }
    )
}
