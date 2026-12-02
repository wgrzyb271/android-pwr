package pl.pwr.dioda.torch

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

// torch = the flash led next to the camera with the given id
class Torch(private val cameraManager: CameraManager, private val cameraId: String) {
    // setTorchMode doesn't need the CAMERA permission, because it doesn't open the camera
    fun set(on: Boolean) {
        cameraManager.setTorchMode(cameraId, on)
    }
}

// returns the torch, or null when the phone has no flash (e.g. emulator)
@Composable
fun rememberTorch(): Torch? {
    val context = LocalContext.current
    val torch = remember {
        val cameraManager = context.getSystemService(CameraManager::class.java)
        // first camera with a flash - usually the back one
        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        cameraId?.let { Torch(cameraManager, it) }
    }

    // the torch can't stay on after leaving the lamp screen
    DisposableEffect(torch) {
        onDispose {
            torch?.set(false)
        }
    }

    return torch
}
