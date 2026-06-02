package com.example.permissionkmp.camera

import androidx.compose.runtime.Composable
import com.example.permissionkmp.helper.SharedImage

@Composable
expect fun rememberCameraManager(onResult: (SharedImage?) -> Unit): CameraManager


expect class CameraManager(
    onLaunch: () -> Unit
) {
    fun launch()
}