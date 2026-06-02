package com.example.permissionkmp.gallery

import androidx.compose.runtime.Composable
import com.example.permissionkmp.helper.SharedImage

expect class GalleryManager(
    onLaunch: () -> Unit
) {
    fun launch()
}
@Composable
expect fun rememberGalleryManager(onImageSelected: (SharedImage?) -> Unit): GalleryManager