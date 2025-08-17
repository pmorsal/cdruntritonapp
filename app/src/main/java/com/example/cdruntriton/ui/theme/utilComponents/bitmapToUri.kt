package com.example.cdruntriton.ui.theme.utilComponents

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream



fun bitmapToUri(context: Context, bitmap: Bitmap): Uri? {
    return try {
        val imagesDir = File(context.cacheDir, "images").apply { mkdirs() }
        val file = File(imagesDir, "avatar_${System.currentTimeMillis()}.jpg")

        FileOutputStream(file).use { out ->
            // Calidad 92 para buen balance tamaño/calidad
            bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            out.flush()
        }

        val authority = "${context.packageName}.fileprovider"
        FileProvider.getUriForFile(context, authority, file)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
