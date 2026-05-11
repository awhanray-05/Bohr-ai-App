package com.example.bohr_ai.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.auth
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val supabase: SupabaseClient
) {
    val sessionStatus: Flow<SessionStatus> = supabase.auth.sessionStatus
}

