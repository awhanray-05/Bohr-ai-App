package com.example.bohr_ai.data.repository

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.gotrue.providers.Google
import io.github.jan.supabase.gotrue.user.UserSession
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val supabase: SupabaseClient
) {
    suspend fun signInWithEmail(email: String, password: String): Result<Unit> = runCatching {
        supabase.auth.signInWith(Email) {
            this.email = email
            this.password = password
        }
    }.map { }

    suspend fun signUpWithEmail(email: String, password: String): Result<Unit> = runCatching {
        supabase.auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }.map { }

    suspend fun getGoogleOAuthUrl(): Result<String> = runCatching {
        supabase.auth.getOAuthUrl(Google, "bohr-ai://auth/callback") {
            scopes.addAll(listOf("email", "profile"))
        }
    }

    suspend fun exchangeCodeForSession(url: String): Result<Unit> = runCatching {
        supabase.auth.exchangeCodeForSession(url)
    }

    suspend fun signOut(): Result<Unit> = runCatching {
        supabase.auth.signOut()
    }.map { }

    fun getCurrentSession(): UserSession? = supabase.auth.currentSessionOrNull()

    fun isLoggedIn(): Boolean = getCurrentSession() != null
}
