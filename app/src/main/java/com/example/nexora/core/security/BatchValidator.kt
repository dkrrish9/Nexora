package com.example.nexora.core.security

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BatchValidator @Inject constructor() {

    fun <T> validateBatch(
        items: List<T>,
        validator: (T) -> Result<Unit>
    ): Result<Unit> {
        if (items.isEmpty()) {
            return Result.failure(IllegalArgumentException("Batch request items list is empty."))
        }
        for ((index, item) in items.withIndex()) {
            val result = validator(item)
            if (result.isFailure) {
                val err = result.exceptionOrNull()?.message ?: "Validation error at item index $index"
                return Result.failure(SecurityException("Batch Operation Rejected: Item #$index failed validation ($err)."))
            }
        }
        return Result.success(Unit)
    }
}
