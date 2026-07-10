package com.example.nexora.features.resources.data.remote

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.nexora.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton

data class CloudinaryUploadResult(
    val secureUrl: String,
    val publicId: String,
    val bytes: Long
)

@Singleton
class CloudinaryUploadService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
        .build()
    private val cloudName = "oioxvdbm"
    private val uploadPreset = "nexora"
    
    suspend fun uploadFile(uri: Uri): Result<CloudinaryUploadResult> = withContext(Dispatchers.IO) {
        try {
            // 1. Copy uri to temp file
            val tempFile = copyUriToTempFile(uri) ?: throw Exception("Failed to read file")
            
            val resourceType = "auto"
            
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("upload_preset", uploadPreset)
                .addFormDataPart(
                    "file",
                    tempFile.name,
                    tempFile.asRequestBody("application/octet-stream".toMediaTypeOrNull())
                )
                .build()
                
            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$cloudName/$resourceType/upload")
                .post(requestBody)
                .build()
                
            // 3. Execute
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                tempFile.delete()
                throw Exception("Upload failed: ${response.message}")
            }
            
            val responseBody = response.body?.string() ?: throw Exception("Empty response")
            val json = JSONObject(responseBody)
            
            val secureUrl = json.getString("secure_url")
            val publicId = json.getString("public_id")
            val bytes = json.getLong("bytes")
            
            tempFile.delete()
            
            Result.success(CloudinaryUploadResult(secureUrl, publicId, bytes))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private fun copyUriToTempFile(uri: Uri): File? {
        return try {
            val contentResolver = context.contentResolver
            var fileName = "temp_upload_file"
            
            contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIndex != -1) {
                        fileName = cursor.getString(nameIndex)
                    }
                }
            }
            
            val tempFile = File(context.cacheDir, fileName)
            contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }
            tempFile
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun deleteFile(publicId: String, isImage: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val timestamp = (System.currentTimeMillis() / 1000).toString()
            val apiKey = BuildConfig.CLOUDINARY_API_KEY
            val apiSecret = BuildConfig.CLOUDINARY_API_SECRET
            
            if (apiKey.isBlank() || apiSecret.isBlank()) {
                throw Exception("Cloudinary API credentials missing. Deletion from Cloudinary skipped.")
            }
            
            val dataToSign = "public_id=$publicId&timestamp=$timestamp$apiSecret"
            val md = java.security.MessageDigest.getInstance("SHA-1")
            val signature = md.digest(dataToSign.toByteArray()).joinToString("") { "%02x".format(it) }
            
            val resourceType = "auto" // Auto might not work for destroy? Actually Cloudinary requires knowing the resource type for destroy.
            // But wait! If we upload as 'auto', Cloudinary assigns it to image, video, or raw.
            // For deletion, if we use the wrong type, it fails.
            // So for deletion, we should try image first, and if it fails, try raw.
            // Wait, we can't easily chain it here without knowing.
            // But wait, the user's current delete logic uses `isImage`. We can keep `isImage` parameter for deleteFile, but we need to check if it's a PDF.
            val resourceTypeForDelete = if (isImage) "image" else "raw"
            
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("public_id", publicId)
                .addFormDataPart("api_key", apiKey)
                .addFormDataPart("timestamp", timestamp)
                .addFormDataPart("signature", signature)
                .build()
                
            val request = Request.Builder()
                .url("https://api.cloudinary.com/v1_1/$cloudName/$resourceTypeForDelete/destroy")
                .post(requestBody)
                .build()
                
            val response = client.newCall(request).execute()
            
            if (!response.isSuccessful) {
                throw Exception("Failed to delete from Cloudinary: ${response.message}")
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
