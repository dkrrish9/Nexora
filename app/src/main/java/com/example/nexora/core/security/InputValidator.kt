package com.example.nexora.core.security

import android.util.Patterns
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InputValidator @Inject constructor() {

    fun validateNonEmpty(fieldValue: String, fieldName: String): Result<Unit> {
        if (fieldValue.trim().isEmpty()) {
            return Result.failure(IllegalArgumentException("$fieldName cannot be empty."))
        }
        return Result.success(Unit)
    }

    fun validateMaxLength(fieldValue: String, maxLength: Int, fieldName: String): Result<Unit> {
        if (fieldValue.length > maxLength) {
            return Result.failure(IllegalArgumentException("$fieldName exceeds maximum allowed length of $maxLength characters."))
        }
        return Result.success(Unit)
    }

    fun validateUrl(url: String, fieldName: String): Result<Unit> {
        if (url.isBlank()) return Result.success(Unit) // Optional URL
        if (!Patterns.WEB_URL.matcher(url).matches()) {
            return Result.failure(IllegalArgumentException("Invalid URL format for $fieldName: '$url'"))
        }
        return Result.success(Unit)
    }

    fun sanitizeText(input: String): String {
        return input.replace("<script>", "")
            .replace("</script>", "")
            .replace("javascript:", "")
            .trim()
    }
}
