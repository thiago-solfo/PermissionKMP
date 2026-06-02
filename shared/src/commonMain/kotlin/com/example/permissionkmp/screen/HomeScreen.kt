package com.example.permissionkmp.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.permissionkmp.camera.rememberCameraManager
import com.example.permissionkmp.gallery.rememberGalleryManager
import com.example.permissionkmp.helper.SharedImage
import dev.icerock.moko.permissions.compose.BindEffect
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreenContent(
    viewModel: HomeScreenViewModel = koinViewModel()
) {
    val sharedImageState = remember { mutableStateOf<SharedImage?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val hasTriedCapture = remember { mutableStateOf(false) }
    val cameraManager = rememberCameraManager { sharedImage ->
        sharedImageState.value = sharedImage
        hasTriedCapture.value = true
    }

    val galleryManager = rememberGalleryManager { sharedImage ->
        sharedImageState.value = sharedImage
        hasTriedCapture.value = true
    }

    BindEffect(viewModel.permissionManager.controller)
    LaunchedEffect(Unit) {
        viewModel.requestPermission()
    }

    LaunchedEffect(Unit) {
        viewModel.actionTakeImage.collect { action ->
            when(action) {
                HomeScreenActionTakeImage.Camera -> cameraManager.launch()
                HomeScreenActionTakeImage.Gallery -> galleryManager.launch()
            }
        }
    }

    HomeScreen(
        onClickCamera = {
            viewModel.openCamera()
        },
        onClickGallery = {
            viewModel.openGallery()
        },
        sharedImage = sharedImageState.value,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun HomeScreen(
    onClickCamera: () -> Unit,
    onClickGallery: () -> Unit,
    sharedImage: SharedImage? = null,
    snackbarHostState: SnackbarHostState
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        content = { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Selecione uma imagem",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )

                    Text(
                        text = "Teste",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    ImagePickerContent(
                        sharedImage = sharedImage,
                        onClickCamera = onClickCamera,
                        onClickGallery = onClickGallery
                    )
                }
            }
        }
    )
}

@Composable
fun ImagePickerContent(
    sharedImage: SharedImage?,
    onClickCamera: () -> Unit,
    onClickGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .aspectRatio(3f / 4f)
                .background(Color.Gray.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            sharedImage?.toImageBitmap()?.let {
                Image(
                    bitmap = it,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } ?: Image(
                imageVector = Icons.Filled.Share,
                contentDescription = null,
                modifier = Modifier.size(96.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = onClickCamera) {
                Text(text = "Abrir Camera")
            }
            Button(onClick = onClickGallery) {
                Text(text = "Abrir Galeria")
            }
        }
    }
}