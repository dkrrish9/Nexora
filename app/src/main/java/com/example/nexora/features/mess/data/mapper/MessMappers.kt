package com.example.nexora.features.mess.data.mapper

import com.example.nexora.features.mess.data.local.AnnouncementEntity
import com.example.nexora.features.mess.data.local.MealEntity
import com.example.nexora.features.mess.data.local.TimingEntity
import com.example.nexora.features.mess.domain.model.Announcement
import com.example.nexora.features.mess.domain.model.DayOfWeek
import com.example.nexora.features.mess.domain.model.Meal
import com.example.nexora.features.mess.domain.model.MealType
import com.example.nexora.features.mess.domain.model.MessTiming
import com.example.nexora.features.mess.domain.model.Nutrition

// Meal Mappers
fun MealEntity.toDomain(): Meal {
    return Meal(
        mealId = mealId,
        day = DayOfWeek.valueOf(day),
        type = MealType.valueOf(type),
        foodItems = foodItems,
        isVeg = isVeg,
        nutrition = if (hasNutrition) {
            Nutrition(
                calories = calories ?: 0,
                protein = protein ?: 0,
                carbs = carbs ?: 0,
                fat = fat ?: 0
            )
        } else null,
        updatedBy = updatedBy,
        updatedAt = updatedAt,
        dateString = dateString
    )
}

fun Meal.toEntity(): MealEntity {
    return MealEntity(
        mealId = mealId,
        day = day.name,
        type = type.name,
        foodItems = foodItems,
        isVeg = isVeg,
        hasNutrition = nutrition != null,
        calories = nutrition?.calories,
        protein = nutrition?.protein,
        carbs = nutrition?.carbs,
        fat = nutrition?.fat,
        updatedBy = updatedBy,
        updatedAt = updatedAt,
        dateString = dateString
    )
}

fun Meal.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "mealId" to mealId,
        "day" to day.name,
        "type" to type.name,
        "foodItems" to foodItems,
        "isVeg" to isVeg,
        "hasNutrition" to (nutrition != null),
        "calories" to nutrition?.calories,
        "protein" to nutrition?.protein,
        "carbs" to nutrition?.carbs,
        "fat" to nutrition?.fat,
        "updatedBy" to updatedBy,
        "updatedAt" to updatedAt,
        "dateString" to dateString
    )
}

fun Map<String, Any?>.toMealEntity(): MealEntity {
    return MealEntity(
        mealId = this["mealId"] as? String ?: "",
        day = this["day"] as? String ?: DayOfWeek.MONDAY.name,
        type = this["type"] as? String ?: MealType.BREAKFAST.name,
        foodItems = (this["foodItems"] as? List<*>)?.mapNotNull { it?.toString() } ?: emptyList(),
        isVeg = this["isVeg"] as? Boolean ?: true,
        hasNutrition = this["hasNutrition"] as? Boolean ?: false,
        calories = (this["calories"] as? Number)?.toInt(),
        protein = (this["protein"] as? Number)?.toInt(),
        carbs = (this["carbs"] as? Number)?.toInt(),
        fat = (this["fat"] as? Number)?.toInt(),
        updatedBy = this["updatedBy"] as? String ?: "",
        updatedAt = (this["updatedAt"] as? Number)?.toLong() ?: 0L,
        dateString = this["dateString"] as? String
    )
}

// Timing Mappers
fun TimingEntity.toDomain(): MessTiming {
    return MessTiming(
        timingId = timingId,
        mealType = MealType.valueOf(mealType),
        startTime = startTime,
        endTime = endTime,
        updatedAt = updatedAt
    )
}

fun MessTiming.toEntity(): TimingEntity {
    return TimingEntity(
        timingId = timingId,
        mealType = mealType.name,
        startTime = startTime,
        endTime = endTime,
        updatedAt = updatedAt
    )
}

fun MessTiming.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "timingId" to timingId,
        "mealType" to mealType.name,
        "startTime" to startTime,
        "endTime" to endTime,
        "updatedAt" to updatedAt
    )
}

fun Map<String, Any?>.toTimingEntity(): TimingEntity {
    return TimingEntity(
        timingId = this["timingId"] as? String ?: "",
        mealType = this["mealType"] as? String ?: MealType.BREAKFAST.name,
        startTime = this["startTime"] as? String ?: "",
        endTime = this["endTime"] as? String ?: "",
        updatedAt = (this["updatedAt"] as? Number)?.toLong() ?: 0L
    )
}

// Announcement Mappers
fun AnnouncementEntity.toDomain(): Announcement {
    return Announcement(
        announcementId = announcementId,
        title = title,
        description = description,
        date = date,
        postedBy = postedBy,
        expiresAt = expiresAt
    )
}

fun Announcement.toEntity(): AnnouncementEntity {
    return AnnouncementEntity(
        announcementId = announcementId,
        title = title,
        description = description,
        date = date,
        postedBy = postedBy,
        expiresAt = expiresAt
    )
}

fun Announcement.toFirestoreMap(): Map<String, Any?> {
    return mapOf(
        "announcementId" to announcementId,
        "title" to title,
        "description" to description,
        "date" to date,
        "postedBy" to postedBy,
        "expiresAt" to expiresAt
    )
}

fun Map<String, Any?>.toAnnouncementEntity(): AnnouncementEntity {
    return AnnouncementEntity(
        announcementId = this["announcementId"] as? String ?: "",
        title = this["title"] as? String ?: "",
        description = this["description"] as? String ?: "",
        date = (this["date"] as? Number)?.toLong() ?: 0L,
        postedBy = this["postedBy"] as? String ?: "",
        expiresAt = (this["expiresAt"] as? Number)?.toLong()
    )
}
