package pl.pwr.dioda.torch

import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

// latarka = dioda lampy blyskowej przy aparacie o podanym id
class Torch(private val cameraManager: CameraManager, private val cameraId: String) {
    // setTorchMode nie wymaga uprawnienia CAMERA, bo nie otwiera aparatu
    fun set(on: Boolean) {
        cameraManager.setTorchMode(cameraId, on)
    }
}

// Zwraca latarke albo null, gdy telefon nie ma lampy blyskowej (np. emulator).
@Composable
fun rememberTorch(): Torch? {
    val context = LocalContext.current
    val torch = remember {
        val cameraManager = context.getSystemService(CameraManager::class.java)
        // pierwszy aparat z lampa blyskowa - zwykle tylny
        val cameraId = cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
        cameraId?.let { Torch(cameraManager, it) }
    }

    // latarka nie moze swiecic dalej po wyjsciu z ekranu lampy
    DisposableEffect(torch) {
        onDispose {
            torch?.set(false)
        }
    }

    return torch
}
