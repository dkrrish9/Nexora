package com.example.nexora.features.academics.domain.util

import com.example.nexora.data.model.User

object PersonalTrackerEligibility {

    fun isEligible(yearStr: String, semester: Int): Boolean {
        val yearInt = yearStr.toIntOrNull()
            ?: yearStr.firstOrNull { it.isDigit() }?.digitToInt()
            ?: 0

        return yearInt == 1 || (yearInt == 2 && semester == 3)
    }

    fun isEligible(user: User?): Boolean {
        if (user == null) return false
        return isEligible(user.year, user.semester)
    }
}
