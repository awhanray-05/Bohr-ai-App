package com.example.bohr_ai.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    @SerialName("user_id") val userId: String,
    @SerialName("display_name") val displayName: String?,
    @SerialName("avatar_url") val avatarUrl: String?,
    @SerialName("xp") val xp: Int = 0,
    @SerialName("level") val level: String = "Rookie",
    @SerialName("current_streak") val currentStreak: Int = 0,
    @SerialName("longest_streak") val longestStreak: Int = 0,
    @SerialName("career_path") val careerPath: String?,
    @SerialName("persona") val persona: String?,
    @SerialName("onboarding_completed") val onboardingCompleted: Boolean = false
)
