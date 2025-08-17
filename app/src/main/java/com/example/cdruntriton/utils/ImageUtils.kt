package com.example.cdruntriton.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

private fun providerAuthority(context: Context) = "${context.packageName}.fileprovider"

fun createImageUri(context: Context): Uri {
    val fileName = "camera_${System.currentTimeMillis()}.jpg"

    return if (Build.VERSION.SDK_INT >= 29) {
        val cv = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/Runtriton")
        }
        context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv)
            ?: error("No se pudo crear URI en MediaStore")
    } else {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_PICTURES), "Runtriton")
        if (!dir.exists()) dir.mkdirs()
        val f = File(dir, fileName)
        FileProvider.getUriForFile(context, providerAuthority(context), f)
    }
}
