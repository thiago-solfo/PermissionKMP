package com.example.permissionkmp.permission

import dev.icerock.moko.permissions.compose.PermissionsControllerFactory
import dev.icerock.moko.permissions.ios.PermissionsController

actual class PermissionFactory {
    actual fun getPermissionFactory(): PermissionsControllerFactory {
        return PermissionsControllerFactory {
            PermissionsController()
        }
    }
}

