package com.example.nexora.core.security

import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FileValidator @Inject constructor() {

    private val allowedExtensions = setOf("jpg", "jpeg", "png", "gif", "pdf", "mp4", "webm")
    private val allowedMimeTypes = setOf("image/jpeg", "image/png", "image/gif", "application/pdf", "video/mp4", "video/webm")

    fun validateFileForUpload(file: File, maxSizeBytes: Long = 15 * 1024 * 1024L): Result<Unit> {
        if (!file.exists() || !file.isFile) {
            return Result.failure(IllegalArgumentException("Target upload file does not exist."))
        }
        if (file.length() > maxSizeBytes) {
            val maxMb = maxSizeBytes / (1024 * 1024)
            return Result.failure(IllegalArgumentException("File size (${file.length() / (1024 * 1024)} MB) exceeds maximum allowed limit of $maxMb MB."))
        }
        val ext = file.extension.lowercase()
        if (!allowedExtensions.contains(ext)) {
            return Result.failure(IllegalArgumentException("Unsupported file extension: .$ext. Allowed formats: ${allowedExtensions.joinToString(", ")}"))
        }
        if (file.name.contains("..") || file.name.contains("/") || file.name.contains("\\")) {
            return Result.failure(IllegalArgumentException("Unsafe filename detected."))
        }
        return Result.success(Unit)
    }

    fun sanitizeFilename(filename: String): String {
        return filename.replace("[^a-zA-Z0-9._-]".toRegex(), "_")
    }
}
