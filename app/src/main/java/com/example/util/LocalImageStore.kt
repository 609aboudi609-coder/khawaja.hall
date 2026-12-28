package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max

/**
 * Stores user-picked device and buffet images as compressed JPEGs inside app-internal
 * filesDir/media/ so they persist permanently offline without hitting SQLite CursorWindow limits.
 */
object LocalImageStore {
    private const val MAX_DIMENSION_PX = 1024
    private const val JPEG_QUALITY = 84

    private fun mediaDir(context: Context): File =
        File(context.filesDir, "media").apply { if (!exists()) mkdirs() }

    suspend fun saveImageFromUri(context: Context, uri: Uri, prefix: String = "img"): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val inputStream = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val rawBytes = inputStream.use { it.readBytes() }
                saveBytesResized(context, rawBytes, prefix)
            }.getOrNull()
        }

    fun saveBytesResized(context: Context, rawBytes: ByteArray, prefix: String = "img"): String? {
        return runCatching {
            // Decode bounds first for OOM-safe downsampling
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)
            val maxDim = max(boundsOpts.outWidth, boundsOpts.outHeight)
            var sampleSize = 1
            while (maxDim / sampleSize > MAX_DIMENSION_PX * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                ?: return null
            val scaled = scaleDownIfNeeded(decoded, MAX_DIMENSION_PX)
            val file = File(mediaDir(context), "${prefix}_${UUID.randomUUID()}.jpg")
            FileOutputStream(file).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            }
            if (scaled !== decoded) decoded.recycle()
            scaled.recycle()
            file.absolutePath
        }.getOrNull()
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val largest = max(w, h)
        if (largest <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    fun encodeFileToBase64(path: String?): String? {
        if (path.isNullOrBlank()) return null
        return runCatching {
            val file = File(path)
            if (!file.exists()) return null
            Base64.encodeToString(file.readBytes(), Base64.NO_WRAP)
        }.getOrNull()
    }

    fun saveFromBase64(context: Context, base64: String?, prefix: String = "restored"): String? {
        if (base64.isNullOrBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            saveBytesResized(context, bytes, prefix)
        }.getOrNull()
    }

    fun deleteFileQuietly(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }
}
