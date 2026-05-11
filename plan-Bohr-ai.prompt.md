## Plan: Compose + Supabase Baseline

Draft plan to scaffold a Compose app with Supabase, Hilt, and MVVM, then land theme, navigation, and the initial Dashboard flow. This starts by adding required Gradle plugins and dependencies, setting up the application class and DI module for Supabase, then wiring Compose theming and navigation. Finally, it adds the first ViewModel/UiState and screen scaffold for the Dashboard while keeping placeholders for API keys and RPC wiring.

### Steps
1. Add Kotlin/Compose/Hilt/Supabase dependencies in [app/build.gradle.kts](/Users/awhanray/AndroidStudioProjects/BohrAI/app/build.gradle.kts) and versions in [gradle/libs.versions.toml](/Users/awhanray/AndroidStudioProjects/BohrAI/gradle/libs.versions.toml).
2. Create app entry points (application class, activity) in [app/src/main/java/com/example/bohr_ai](/Users/awhanray/AndroidStudioProjects/BohrAI/app/src/main/java/com/example/bohr_ai) and update [app/src/main/AndroidManifest.xml](/Users/awhanray/AndroidStudioProjects/BohrAI/app/src/main/AndroidManifest.xml).
3. Implement DI module for Supabase client and repositories in [app/src/main/java/com/example/bohr_ai](/Users/awhanray/AndroidStudioProjects/BohrAI/app/src/main/java/com/example/bohr_ai) with `SupabaseClientModule`.
4. Add Compose theme and design tokens in [app/src/main/java/com/example/bohr_ai](/Users/awhanray/AndroidStudioProjects/BohrAI/app/src/main/java/com/example/bohr_ai) with `AppTheme` using brand colors and dynamic color toggle via DataStore.
5. Build navigation shell in [app/src/main/java/com/example/bohr_ai](/Users/awhanray/AndroidStudioProjects/BohrAI/app/src/main/java/com/example/bohr_ai) with `MainNavGraph` and bottom tabs scaffolding.
6. Create `DashboardViewModel`, `UiState`, and `DashboardScreen` in [app/src/main/java/com/example/bohr_ai](/Users/awhanray/AndroidStudioProjects/BohrAI/app/src/main/java/com/example/bohr_ai) with placeholder data and wiring for RPC/data calls.

### Further Considerations
1. Where should Supabase URL/anon key live: BuildConfig constants / local `secrets.properties` / Android resource strings?
2. Compose + Material3: target `Theme.Material3` only or keep legacy `Theme.BohrAI` for compatibility?
3. Do you want initial stubs for other screens or focus strictly on Dashboard first?

