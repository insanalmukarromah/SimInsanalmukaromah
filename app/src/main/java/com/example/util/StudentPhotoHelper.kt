package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.min

object StudentPhotoHelper {

    private const val TARGET_SIZE_PX = 220

    suspend fun encodeUriToBase64(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            } ?: error("Tidak dapat membuka berkas gambar.")

            val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (maxDim / sampleSize > TARGET_SIZE_PX * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: error("Gagal membaca gambar.")

            val squareCrop = centerSquareCrop(decoded)
            val scaled = if (squareCrop.width != TARGET_SIZE_PX) {
                Bitmap.createScaledBitmap(squareCrop, TARGET_SIZE_PX, TARGET_SIZE_PX, true)
            } else {
                squareCrop
            }

            val out = ByteArrayOutputStream()
            var quality = 72
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            while (out.size() > 140_000 && quality > 35) {
                out.reset()
                quality -= 10
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            }
            if (scaled !== decoded) scaled.recycle()
            if (squareCrop !== decoded && squareCrop !== scaled) squareCrop.recycle()
            decoded.recycle()

            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        }
    }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return runCatching {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }

    private fun centerSquareCrop(src: Bitmap): Bitmap {
        val side = min(src.width, src.height).coerceAtLeast(1)
        val x = ((src.width - side) / 2).coerceAtLeast(0)
        val y = ((src.height - side) / 2).coerceAtLeast(0)
        return if (x == 0 && y == 0 && src.width == src.height) {
            src
        } else {
            Bitmap.createBitmap(src, x, y, side, side)
        }
    }
}
