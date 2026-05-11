package com.example.bohr_ai.data.models

import java.time.LocalDate

data class ProfileSummary(
    val displayName: String,
    val avatarUrl: String?,
    val xp: Int,
    val level: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val careerPath: String,
    val persona: String
)

data class DailyQuest(
    val id: String,
    val title: String,
    val progress: Int,
    val target: Int
)

data class DailyRewardStatus(
    val claimedToday: Boolean,
    val nextRewardLabel: String
)

data class CareerReadiness(
    val score: Int
)

data class QuickStat(
    val label: String,
    val value: Int
)

data class StreakSnapshot(
    val days: List<Boolean>,
    val today: LocalDate
)

data class DashboardData(
    val profile: ProfileSummary,
    val streak: StreakSnapshot,
    val dailyQuests: List<DailyQuest>,
    val rewardStatus: DailyRewardStatus,
    val careerReadiness: CareerReadiness,
    val quickStats: List<QuickStat>
)
