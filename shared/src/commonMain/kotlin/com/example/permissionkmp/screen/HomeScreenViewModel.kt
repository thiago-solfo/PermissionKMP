package com.example.permissionkmp.screen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.permissionkmp.permission.AppPermission
import com.example.permissionkmp.permission.IPermissionManager
import com.example.permissionkmp.permission.PermissionStatus
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeScreenUiState(
    val showPermissionDialog: Boolean = false,
)

sealed class HomeScreenActionTakeImage {
    data object Camera : HomeScreenActionTakeImage()
    data object Gallery : HomeScreenActionTakeImage()
}

class HomeScreenViewModel (
    val permissionManager: IPermissionManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeScreenUiState())
    val uiState: StateFlow<HomeScreenUiState> = _uiState.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        initialValue = _uiState.value
    )
    private val _actionTakeImage = MutableSharedFlow<HomeScreenActionTakeImage>()
    val actionTakeImage: SharedFlow<HomeScreenActionTakeImage> = _actionTakeImage

    fun openCamera() {
        requestPermission(AppPermission.CAMERA) {
            viewModelScope.launch {
                _actionTakeImage.emit(HomeScreenActionTakeImage.Camera)
            }
        }
    }

    fun openGallery() {
        requestPermission(AppPermission.GALLERY) {
            viewModelScope.launch {
                _actionTakeImage.emit(HomeScreenActionTakeImage.Gallery)
            }
        }
    }
    fun requestPermission(
        vararg permissions: AppPermission = arrayOf(AppPermission.CAMERA, AppPermission.GALLERY),
        result: () -> Unit = {},
    ) {
        viewModelScope.launch {
            permissionManager.request(
                permissions = permissions,
                blockDenied = {
                    _uiState.update { it.copy(showPermissionDialog = true) }
                },
                blockDeniedAlways = {
                    _uiState.update { it.copy(showPermissionDialog = true) }
                },
                blockSuccess = { statusMap ->
                    if (statusMap[AppPermission.CAMERA] == PermissionStatus.GRANTED ||
                        statusMap[AppPermission.GALLERY] == PermissionStatus.GRANTED
                    ) {
                        result.invoke()
                    }
                }
            )
        }
    }
}