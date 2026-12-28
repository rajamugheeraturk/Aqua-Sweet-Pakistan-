package com.example.data.firebase

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.concurrent.ConcurrentHashMap

data class EncodedMedia(
    val base64Data: String,
    val mimeType: String,
    val fileName: String,
    val byteSize: Int
)

object MediaHelper {
    private val supportedMimes = setOf("image/jpeg", "image/jpg", "image/png", "image/webp")
    private val bitmapCache = ConcurrentHashMap<String, Bitmap>()

    fun getCachedBitmap(mediaId: String): Bitmap? = bitmapCache[mediaId]

    fun cacheBitmap(mediaId: String, bitmap: Bitmap) {
        if (mediaId.isNotBlank()) {
            bitmapCache[mediaId] = bitmap
        }
    }

    fun decodeBase64(mediaId: String, base64Data: String): Bitmap? {
        bitmapCache[mediaId]?.let { return it }
        return try {
            val bytes = Base64.decode(base64Data, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also {
                if (mediaId.isNotBlank()) bitmapCache[mediaId] = it
            }
        } catch (_: Exception) {
            null
        }
    }

    suspend fun encodeUriForUpload(
        context: Context,
        uri: Uri,
        maxDimension: Int = 900,
        maxBytes: Int = 620_000 // Comfortably below Firestore 1 MiB document cap
    ): Result<EncodedMedia> = withContext(Dispatchers.IO) {
        try {
            val resolver = context.contentResolver
            val rawMime = resolver.getType(uri)?.lowercase() ?: "image/jpeg"
            if (rawMime !in supportedMimes) {
                return@withContext Result.failure(
                    IllegalArgumentException("Unsupported format ($rawMime). Please select JPG, JPEG, PNG, or WEBP.")
                )
            }

            val fileName = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                } ?: "upload_${System.currentTimeMillis()}.jpg"

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) {
                return@withContext Result.failure(IllegalArgumentException("Could not decode the selected image."))
            }

            var sampleSize = 1
            while ((boundsOpts.outWidth / sampleSize) > maxDimension * 2 ||
                (boundsOpts.outHeight / sampleSize) > maxDimension * 2
            ) {
                sampleSize *= 2
            }

            val decoded = resolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sampleSize })
            } ?: return@withContext Result.failure(IllegalArgumentException("Unable to read image bytes."))

            val scaled = scaleDown(decoded, maxDimension)
            val baos = ByteArrayOutputStream()
            var quality = 78
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            while (baos.size() > maxBytes && quality > 30) {
                baos.reset()
                quality -= 10
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            }
            if (baos.size() > maxBytes) {
                return@withContext Result.failure(
                    IllegalArgumentException("Image is too large even after compression. Please pick a smaller image.")
                )
            }

            val encoded = Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
            Result.success(
                EncodedMedia(
                    base64Data = encoded,
                    mimeType = "image/jpeg",
                    fileName = fileName.take(160),
                    byteSize = baos.size()
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun scaleDown(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        if (w <= maxDim && h <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / w, maxDim.toFloat() / h)
        return Bitmap.createScaledBitmap(
            src,
            (w * ratio).toInt().coerceAtLeast(1),
            (h * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
