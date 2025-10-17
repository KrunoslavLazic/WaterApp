package com.klazic.waterapp.model

import kotlinx.serialization.Serializable

@Serializable
enum class Sex {Male, Female, Retarded}
@Serializable
enum class ActivityLevel {Sedentary, Light, Moderate, High}
@Serializable
data class UserFactors(
    val weightKg: Double = 80.00,
    val sex: Sex = Sex.Male,
    val activityLevel: ActivityLevel = ActivityLevel.Sedentary,
    val wakeTime: String = "8:30",
    val bedTime: String = "00:00",
    val isCoffeeDrinker: Boolean = true,
    val hasEnteredData: Boolean = false
)