package com.example.nexora.features.calendar.domain.model

data class Holiday(
    val id: String = "",
    val name: String = "",
    val date: Long = 0L, // Epoch ms at midnight
    val description: String = ""
)
