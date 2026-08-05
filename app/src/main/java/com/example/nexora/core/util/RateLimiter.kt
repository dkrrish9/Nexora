package com.example.nexora.core.util

import android.os.SystemClock
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RateLimiter @Inject constructor() {
    private val lastExecutedMap = mutableMapOf<String, Long>()

    fun shouldAllowAction(actionKey: String, windowMs: Long = 1000L): Boolean {
        val currentTime = SystemClock.elapsedRealtime()
        val lastTime = lastExecutedMap[actionKey] ?: 0L
        if (currentTime - lastTime < windowMs) {
            return false
        }
        lastExecutedMap[actionKey] = currentTime
        return true
    }
}
