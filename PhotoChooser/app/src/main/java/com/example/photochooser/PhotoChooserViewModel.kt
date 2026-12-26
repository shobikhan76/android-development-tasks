package com.example.photochooser

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import java.io.IOException

data class PhotoChooserUiState(
    val imageUri: String? = null,
    val pendingCameraUri: String? = null,
    val isPublishing: Boolean = false,
    val message: String? = null
)

class PhotoChooserViewModel(
    application: Application,
    private val savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val repository = MediaStorePhotoRepository(application.applicationContext)

    var uiState by mutableStateOf(initialState())
        private set

    private fun initialState() = PhotoChooserUiState(
        imageUri = savedStateHandle[IMAGE_URI],
        pendingCameraUri = savedStateHandle[PENDING_URI]
    )

    fun beginCapture(uri: String) {
        savedStateHandle[PENDING_URI] = uri
        uiState = uiState.copy(pendingCameraUri = uri, message = null)
    }

    fun finishCapture(success: Boolean) {
        val pending = uiState.pendingCameraUri
        savedStateHandle.set<String?>(PENDING_URI, null)
        uiState = uiState.copy(pendingCameraUri = null)
        if (!success) showMessage("Photo capture was canceled.")
        else if (pending == null) showMessage("Photo destination was lost. Try again.")
        else selectImage(pending)
    }

    fun selectImage(uri: String) {
        savedStateHandle[IMAGE_URI] = uri
        uiState = uiState.copy(imageUri = uri, message = null)
    }

    fun captureFailed(message: String) {
        savedStateHandle.set<String?>(PENDING_URI, null)
        uiState = uiState.copy(pendingCameraUri = null, message = message)
    }

    fun showMessage(message: String) { uiState = uiState.copy(message = message) }

    fun publishCurrentImage() {
        val source = uiState.imageUri ?: return showMessage("Choose or take a photo first.")
        if (uiState.isPublishing) return
        uiState = uiState.copy(isPublishing = true, message = null)
        viewModelScope.launch {
            try {
                repository.publish(Uri.parse(source))
                uiState = uiState.copy(isPublishing = false, message = "Saved to Pictures/PhotoChooser.")
            } catch (e: SecurityException) {
                Log.e("PhotoChooser", "Source access revoked", e)
                uiState = uiState.copy(isPublishing = false, message = "The selected image is no longer accessible.")
            } catch (e: IOException) {
                Log.e("PhotoChooser", "Publishing failed", e)
                uiState = uiState.copy(isPublishing = false, message = e.message ?: "Could not publish image.")
            }
        }
    }

    companion object {
        private const val IMAGE_URI = "image_uri"
        private const val PENDING_URI = "pending_camera_uri"
    }
}
