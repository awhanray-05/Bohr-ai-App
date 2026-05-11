# Bohr-AI Companion

Jetpack Compose Android app for the Bohr-AI Companion experience. It integrates Supabase Auth/PostgREST/Realtime, uses MVVM with Hilt DI, and provides a dashboard-driven UX for XP, streaks, and career readiness.

## What is built
- Email/password auth and Google OAuth via Supabase Auth
- Session-aware navigation (login/signup -> dashboard) with back stack cleanup
- OAuth deep link handling for implicit and PKCE flows
- Dashboard data from Supabase (profiles, xp_events, career_readiness RPC)
- Dashboard UI: profile header, XP progress, streak card, readiness gauge, quick stats
- Pull-to-refresh, shimmer loading, and error states
- Supabase client module with PostgREST/Auth/Realtime
- DataStore-backed app settings (theme)
- WorkManager scaffolding for background work
- Firebase Cloud Messaging integration
- Material 3 theming with dynamic color

## App flow (high level)
1. App launches and checks Supabase session.
2. If no session, user lands on Login.
3. Login supports email/password or Google OAuth.
4. On successful sign-in, app navigates to Dashboard.
5. Dashboard loads profile, recent XP events, and career readiness.
6. Session expiry redirects back to Login.

## Auth flow (technical)
- Email/password uses `supabase.auth.signInWith(Email)` / `signUpWith(Email)`.
- Google OAuth uses a custom scheme deep link: `bohr-ai://auth/callback`.
- The app registers an intent-filter on `MainActivity` to receive the callback.
- Implicit flow returns tokens in the URI fragment (`#access_token=...`).
- PKCE flow returns `?code=...` and exchanges it for a session.
- The handler in `MainActivity` parses fragment tokens into a `UserSession` and imports it.

Expected log sequence (debug):
```
D/BohrAI: Importing session from fragment tokens
D/BohrAI: Session imported successfully
```

## OAuth deep link handling
- Android may strip the fragment from `Intent.data`.
- The handler reads `uri.fragment` and manually parses `access_token`, `refresh_token`, `expires_in`, and `token_type`.
- If fragment tokens are present, it calls `supabase.auth.importSession(...)`.
- If a `code` query param is present, it calls `supabase.auth.exchangeCodeForSession(...)`.

## Data flow (Supabase)
- `profiles` table: user_id, display_name, avatar_url, xp, level, current_streak, longest_streak, career_path, persona, onboarding_completed
- `xp_events` table: user_id, amount, activity, created_at
- `career_readiness()` RPC: returns readiness JSON with score + components

## Tech stack
- Language: Kotlin (JVM target 11)
- UI: Jetpack Compose + Material 3
- DI: Hilt
- Navigation: Navigation Compose
- Async: Kotlin Coroutines + StateFlow
- Backend: Supabase Kotlin SDK (PostgREST/Auth/Realtime)
- HTTP: Ktor client (OkHttp engine)
- Persistence: DataStore (preferences)
- Background: WorkManager
- Images: Coil
- Animation: Lottie
- Push: Firebase Cloud Messaging
- Build: Gradle 8.7, AGP 8.5.x, compileSdk 34, minSdk 24

## Project structure (high level)
- `app/src/main/java/com/example/bohr_ai/di/` Hilt modules (Supabase client, repositories)
- `app/src/main/java/com/example/bohr_ai/data/` repositories, data sources, models
- `app/src/main/java/com/example/bohr_ai/ui/` Compose screens, state, navigation, theming
- `app/src/main/java/com/example/bohr_ai/ui/components/` reusable UI components

## Configure Supabase
Update the placeholder values in `app/build.gradle.kts`:
- `SUPABASE_URL`
- `SUPABASE_ANON_KEY`

Also ensure your Supabase Auth redirect allowlist includes:
- `bohr-ai://auth/callback`

## Android manifest deep link
`MainActivity` must include:
- `android:launchMode="singleTask"`
- `android:exported="true"`
- intent-filter with scheme `bohr-ai`, host `auth`, path `/callback`

## Run
Open in Android Studio and run the `app` configuration.

Optional CLI build:
```zsh
./gradlew assembleDebug
```

## Debug OAuth
```zsh
adb logcat -s BohrAI
```

## Notes
- Supabase requires a Ktor HTTP engine on Android. This project uses OkHttp via `io.ktor:ktor-client-okhttp`.
- The Supabase BOM (`io.github.jan-tennert.supabase:bom:2.6.0`) is used to keep Supabase modules aligned.
- Ktor BOM (`io.ktor:ktor-bom:2.3.12`) is used to align Ktor dependencies.
