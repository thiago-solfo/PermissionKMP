package com.example.permissionkmp.di

import com.example.permissionkmp.permission.IPermissionManager
import com.example.permissionkmp.permission.PermissionFactory
import com.example.permissionkmp.permission.PermissionManager
import com.example.permissionkmp.screen.HomeScreenViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val permissionModule = module {
    single<IPermissionManager> {
        PermissionManager(
            controller = PermissionFactory()
                .getPermissionFactory()
                .createPermissionsController()
        )
    }
}

val viewModelModule = module {
    viewModel { HomeScreenViewModel(get()) }
}

val appModules = listOf(permissionModule,viewModelModule);