package com.autoshop.data.repository

import android.content.Context
import android.net.Uri
import com.autoshop.repository.ImageUploadResult
import com.autoshop.repository.ProductError
import com.autoshop.repository.ProductImageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONException
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit

class CloudinaryProductImageRepository(
    context: Context,
    private val cloudName: String,
    private val uploadPreset: String
) : ProductImageRepository {
    private val contentResolver = context.applicationContext.contentResolver
    private val cacheDir = context.applicationContext.cacheDir
    private val httpClient = OkHttpClient.Builder()
        .callTimeout(60, TimeUnit.SECONDS)
        .build()

    override suspend fun uploadImage(uri: Uri): ImageUploadResult =
        withContext(Dispatchers.IO) {
            if (cloudName.isBlank() || uploadPreset.isBlank()) {
                return@withContext ImageUploadResult.Failure(
                    ProductError.CLOUDINARY_NOT_CONFIGURED
                )
            }

            val mimeType = contentResolver.getType(uri)
            if (mimeType !in ALLOWED_MIME_TYPES) {
                return@withContext ImageUploadResult.Failure(
                    ProductError.INVALID_IMAGE_TYPE
                )
            }

            var temporaryFile: File? = null
            try {
                temporaryFile = File.createTempFile("autoshop-product-", ".upload", cacheDir)
                copyImageToTemporaryFile(uri, temporaryFile)
            } catch (exception: ImageTooLargeException) {
                temporaryFile?.delete()
                return@withContext ImageUploadResult.Failure(ProductError.IMAGE_TOO_LARGE)
            } catch (exception: IOException) {
                temporaryFile?.delete()
                return@withContext ImageUploadResult.Failure(
                    ProductError.IMAGE_UPLOAD_FAILED
                )
            }

            val imageFile = temporaryFile
            if (imageFile == null || !imageFile.exists()) {
                return@withContext ImageUploadResult.Failure(ProductError.IMAGE_UPLOAD_FAILED)
            }

            try {
                uploadTemporaryFile(imageFile, mimeType.orEmpty())
            } catch (exception: IOException) {
                ImageUploadResult.Failure(ProductError.NETWORK)
            } finally {
                imageFile.delete()
            }
        }

    private fun copyImageToTemporaryFile(uri: Uri, destination: File) {
        val input = contentResolver.openInputStream(uri)
            ?: throw IOException("Unable to read selected image")
        input.use { source ->
            FileOutputStream(destination).use { output ->
                val buffer = ByteArray(COPY_BUFFER_SIZE)
                var totalBytes = 0L
                while (true) {
                    val bytesRead = source.read(buffer)
                    if (bytesRead == -1) break
                    totalBytes += bytesRead
                    if (totalBytes > MAX_IMAGE_BYTES) {
                        throw ImageTooLargeException()
                    }
                    output.write(buffer, 0, bytesRead)
                }
            }
        }
    }

    private fun uploadTemporaryFile(file: File, mimeType: String): ImageUploadResult {
        val requestBody = MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("upload_preset", uploadPreset)
            .addFormDataPart(
                "file",
                file.name,
                file.asRequestBody(mimeType.toMediaType())
            )
            .build()
        val request = Request.Builder()
            .url("$CLOUDINARY_UPLOAD_URL/$cloudName/image/upload")
            .post(requestBody)
            .build()

        return httpClient.newCall(request).execute().use { response ->
            val responseBody = response.body?.string()
                ?: return@use ImageUploadResult.Failure(ProductError.IMAGE_UPLOAD_FAILED)
            if (!response.isSuccessful) {
                return@use ImageUploadResult.Failure(ProductError.IMAGE_UPLOAD_FAILED)
            }

            try {
                val imageUrl = JSONObject(responseBody).optString("secure_url")
                if (imageUrl.startsWith("https://res.cloudinary.com/")) {
                    ImageUploadResult.Success(imageUrl)
                } else {
                    ImageUploadResult.Failure(ProductError.IMAGE_UPLOAD_FAILED)
                }
            } catch (exception: JSONException) {
                ImageUploadResult.Failure(ProductError.IMAGE_UPLOAD_FAILED)
            }
        }
    }

    private class ImageTooLargeException : IOException()

    private companion object {
        const val CLOUDINARY_UPLOAD_URL = "https://api.cloudinary.com/v1_1"
        const val MAX_IMAGE_BYTES = 5L * 1024L * 1024L
        const val COPY_BUFFER_SIZE = 8 * 1024
        val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/png", "image/webp")
    }
}
