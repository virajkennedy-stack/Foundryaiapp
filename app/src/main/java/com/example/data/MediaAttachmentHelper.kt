package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.InputStream

object MediaAttachmentHelper {

    fun uriToBase64(context: Context, uri: Uri): String? {
        return try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
            if (mimeType.startsWith("image")) {
                var inputStream = contentResolver.openInputStream(uri)
                val originalBitmap = BitmapFactory.decodeStream(inputStream)
                inputStream?.close()

                if (originalBitmap != null) {
                    val maxDimension = 1280
                    val width = originalBitmap.width
                    val height = originalBitmap.height
                    var targetWidth = width
                    var targetHeight = height

                    if (width > maxDimension || height > maxDimension) {
                        if (width > height) {
                            targetWidth = maxDimension
                            targetHeight = (height * (maxDimension.toFloat() / width)).toInt()
                        } else {
                            targetHeight = maxDimension
                            targetWidth = (width * (maxDimension.toFloat() / height)).toInt()
                        }
                    }

                    val scaled = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)
                    val outputStream = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
                    Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                } else {
                    null
                }
            } else {
                val inputStream = contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()
                if (bytes != null && bytes.isNotEmpty()) {
                    Base64.encodeToString(bytes, Base64.NO_WRAP)
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            android.util.Log.e("MediaAttachmentHelper", "Failed to encode uri: ${e.message}", e)
            null
        }
    }

    suspend fun encodeImageUriToBase64(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1280,
        quality: Int = 85
    ): Pair<String, String>? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "image/jpeg"

            var inputStream: InputStream? = contentResolver.openInputStream(uri)
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (originalBitmap == null) return@withContext null

            // Read EXIF orientation
            val exifStream = contentResolver.openInputStream(uri)
            var orientation = ExifInterface.ORIENTATION_NORMAL
            if (exifStream != null) {
                try {
                    val exifInterface = ExifInterface(exifStream)
                    orientation = exifInterface.getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                } catch (e: Exception) {
                    // Ignore EXIF read failure
                } finally {
                    exifStream.close()
                }
            }

            // Scale down if needed
            val width = originalBitmap.width
            val height = originalBitmap.height
            var targetWidth = width
            var targetHeight = height

            if (width > maxDimension || height > maxDimension) {
                if (width > height) {
                    targetWidth = maxDimension
                    targetHeight = (height * (maxDimension.toFloat() / width)).toInt()
                } else {
                    targetHeight = maxDimension
                    targetWidth = (width * (maxDimension.toFloat() / height)).toInt()
                }
            }

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            }

            val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)
            val finalBitmap = if (orientation != ExifInterface.ORIENTATION_NORMAL) {
                Bitmap.createBitmap(scaledBitmap, 0, 0, scaledBitmap.width, scaledBitmap.height, matrix, true)
            } else {
                scaledBitmap
            }

            val outputStream = ByteArrayOutputStream()
            val format = if (mimeType.contains("png", ignoreCase = true)) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            finalBitmap.compress(format, quality, outputStream)
            val byteArray = outputStream.toByteArray()
            val base64 = Base64.encodeToString(byteArray, Base64.NO_WRAP)

            Pair(base64, if (mimeType.contains("png", ignoreCase = true)) "image/png" else "image/jpeg")
        } catch (e: Exception) {
            android.util.Log.e("MediaAttachmentHelper", "Failed to encode image: ${e.message}", e)
            null
        }
    }

    suspend fun encodeVideoUriToBase64(
        context: Context,
        uri: Uri
    ): Pair<String, String>? = withContext(Dispatchers.IO) {
        try {
            val contentResolver = context.contentResolver
            val mimeType = contentResolver.getType(uri) ?: "video/mp4"

            val inputStream = contentResolver.openInputStream(uri)
            val bytes = inputStream?.readBytes()
            inputStream?.close()

            if (bytes != null && bytes.isNotEmpty()) {
                // If video is small enough (under 15MB), send direct base64
                if (bytes.size <= 15 * 1024 * 1024) {
                    val base64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                    return@withContext Pair(base64, mimeType)
                }
            }

            // Fallback: extract key representative frames if video is large
            val retriever = MediaMetadataRetriever()
            retriever.setDataSource(context, uri)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = durationStr?.toLongOrNull() ?: 10000L

            // Extract 3 representative frames (start, middle, end)
            val frameTimes = listOf(
                (durationMs * 0.1).toLong() * 1000,
                (durationMs * 0.5).toLong() * 1000,
                (durationMs * 0.9).toLong() * 1000
            )

            val frameBitmaps = mutableListOf<Bitmap>()
            for (timeUs in frameTimes) {
                val frame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (frame != null) {
                    val scaled = Bitmap.createScaledBitmap(frame, 640, (frame.height * (640f / frame.width)).toInt(), true)
                    frameBitmaps.add(scaled)
                }
            }
            retriever.release()

            if (frameBitmaps.isNotEmpty()) {
                // Return primary frame as representative image
                val out = ByteArrayOutputStream()
                frameBitmaps[0].compress(Bitmap.CompressFormat.JPEG, 80, out)
                val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                return@withContext Pair(base64, "image/jpeg")
            }

            null
        } catch (e: Exception) {
            android.util.Log.e("MediaAttachmentHelper", "Failed to encode video: ${e.message}", e)
            null
        }
    }
}
