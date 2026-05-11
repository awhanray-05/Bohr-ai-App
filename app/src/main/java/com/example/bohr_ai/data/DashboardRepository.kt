package com.example.bohr_ai.data

import com.example.bohr_ai.data.models.DashboardData

interface DashboardRepository {
    suspend fun loadDashboard(): Result<DashboardData>
    suspend fun claimDailyReward(): Result<Unit>
}
