package com.example.bohr_ai

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.example.bohr_ai.ui.navigation.MainNavGraph
import com.example.bohr_ai.ui.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.gotrue.user.UserSession
import javax.inject.Inject
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var supabase: SupabaseClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent)
        setContent {
            AppTheme {
                MainNavGraph()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme != "bohr-ai" || uri.host != "auth") return

        lifecycleScope.launch {
            try {
                // Android strips URI fragments from Intent data.
                // The full URL including #access_token= is available
                // in the raw intent data string before Android parses it.
                // We reconstruct it from the Uri components.

                // Get the fragment that Android parsed separately
                val fragment = uri.fragment  // everything after #

                if (!fragment.isNullOrEmpty()) {
                    // Parse fragment manually into a map
                    val params = fragment.split("&").associate { pair ->
                        val parts = pair.split("=", limit = 2)
                        parts[0] to (parts.getOrElse(1) { "" })
                    }

                    val accessToken = params["access_token"]
                    val refreshToken = params["refresh_token"]
                    val expiresIn = params["expires_in"]?.toLongOrNull()
                    val tokenType = params["token_type"] ?: "bearer"

                    if (accessToken != null && refreshToken != null) {
                        Log.d("BohrAI", "Importing session from fragment tokens")

                        // Directly import the session using the tokens
                        supabase.auth.importSession(
                            UserSession(
                                accessToken = accessToken,
                                refreshToken = refreshToken,
                                expiresIn = expiresIn ?: 3600,
                                tokenType = tokenType,
                                user = null  // SDK will fetch user info automatically
                            )
                        )

                        try {
                            supabase.auth.retrieveUserForCurrentSession(updateSession = true)
                            Log.d("BohrAI", "Session imported and user retrieved successfully")
                        } catch (e: Exception) {
                            Log.w("BohrAI", "Session imported but user retrieval failed: ${e.message}")
                        }
                    } else {
                        Log.e("BohrAI", "Missing tokens in fragment: $params")
                    }
                } else if (uri.getQueryParameter("code") != null) {
                    // PKCE flow fallback
                    supabase.auth.exchangeCodeForSession(uri.toString())
                    Log.d("BohrAI", "Session established via PKCE")
                } else {
                    Log.e("BohrAI", "No fragment and no code param in callback")
                }
            } catch (e: Exception) {
                Log.e("BohrAI", "Session import failed: ${e.message}")
            }
        }
    }
}
