package com.example.nexora.features.resources.data.remote

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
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
    private val client = OkHttpClient()
    private val cloudName = "oioxvdbm"
    private val uploadPreset = "nexora"
    
    suspend fun uploadFile(uri: Uri): Result<CloudinaryUploadResult> = withContext(Dispatchers.IO) {
        try {
            // 1. Copy uri to temp file
            val tempFile = copyUriToTempFile(uri) ?: throw Exception("Failed to read file")
            
            // 2. Prepare multipart request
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
                .url("https://api.cloudinary.com/v1_1/$cloudName/auto/upload")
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
}
