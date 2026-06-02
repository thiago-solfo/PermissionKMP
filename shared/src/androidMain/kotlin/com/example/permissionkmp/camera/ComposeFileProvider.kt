package com.example.permissionkmp.camera

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

class ComposeFileProvider : FileProvider() {
    companion object {
        fun getImageUri(context: Context): Uri? = kotlin.runCatching {
            val tempFile = File.createTempFile(
                "picture_${System.currentTimeMillis()}", ".png", context.cacheDir
            ).apply {
                createNewFile()
                deleteOnExit()
            }

            // Deve ser EXATAMENTE igual ao que está no AndroidManifest.xml
            val authority = context.packageName + ".provider"

            println("Tentando gerar URI para: ${tempFile.absolutePath} com authority: $authority")

            getUriForFile(
                context,
                authority,
                tempFile
            )
        }.onFailure {
            println("Erro ao gerar URI: ${it.message}")
            it.printStackTrace()
        }.getOrNull()
    }
}