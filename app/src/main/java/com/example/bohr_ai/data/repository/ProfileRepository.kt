package com.example.bohr_ai.data.repository

import com.example.bohr_ai.data.model.CareerReadiness
import com.example.bohr_ai.data.model.Profile
import com.example.bohr_ai.data.model.XpEvent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProfileRepository @Inject constructor(
    private val supabase: SupabaseClient
) {
    suspend fun getProfile(): Result<Profile> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw Exception("User not authenticated")

        supabase.postgrest["profiles"].select {
            filter { eq("user_id", userId) }
        }.decodeSingle<Profile>()
    }

    suspend fun getRecentXpEvents(limit: Int = 10): Result<List<XpEvent>> = runCatching {
        val userId = supabase.auth.currentUserOrNull()?.id
            ?: throw Exception("User not authenticated")
        supabase.postgrest["xp_events"].select {
            filter { eq("user_id", userId) }
            order("created_at", order = Order.DESCENDING)
            limit(limit.toLong())
        }.decodeList<XpEvent>()
    }

    suspend fun getCareerReadiness(): Result<CareerReadiness> = runCatching {
         supabase.postgrest.rpc("career_readiness").decodeAs<CareerReadiness>()
     }
}
