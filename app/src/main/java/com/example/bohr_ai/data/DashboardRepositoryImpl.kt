package com.example.bohr_ai.data

import com.example.bohr_ai.data.models.CareerReadiness
import com.example.bohr_ai.data.models.DailyQuest
import com.example.bohr_ai.data.models.DailyRewardStatus
import com.example.bohr_ai.data.models.DashboardData
import com.example.bohr_ai.data.models.ProfileSummary
import com.example.bohr_ai.data.models.QuickStat
import com.example.bohr_ai.data.models.StreakSnapshot
import io.github.jan.supabase.SupabaseClient
import kotlinx.coroutines.delay
import java.time.LocalDate

class DashboardRepositoryImpl(private val client: SupabaseClient) : DashboardRepository {
    override suspend fun loadDashboard(): Result<DashboardData> = runCatching {
        // TODO: Replace with authenticated Supabase calls.
        delay(450)
        DashboardData(
            profile = ProfileSummary(
                displayName = "Nova Cipher",
                avatarUrl = null,
                xp = 12650,
                level = 14,
                currentStreak = 5,
                longestStreak = 12,
                careerPath = "Threat Hunter",
                persona = "Blue Team Strategist"
            ),
            streak = StreakSnapshot(
                days = listOf(true, true, true, false, true, true, true),
                today = LocalDate.now()
            ),
            dailyQuests = listOf(
                DailyQuest("q1", "Phishing Drill", 2, 5),
                DailyQuest("q2", "Packet Puzzle", 1, 3),
                DailyQuest("q3", "Log Triage", 4, 4)
            ),
            rewardStatus = DailyRewardStatus(
                claimedToday = false,
                nextRewardLabel = "50 XP + Loot Box"
            ),
            careerReadiness = CareerReadiness(score = 72),
            quickStats = listOf(
                QuickStat("Lessons", 38),
                QuickStat("Labs", 14),
                QuickStat("Quizzes", 21)
            )
        )
    }

    override suspend fun claimDailyReward(): Result<Unit> = runCatching {
        // TODO: call rpc("claim_daily_reward")
        delay(300)
    }
}
