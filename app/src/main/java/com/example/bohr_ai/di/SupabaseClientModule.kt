package com.example.bohr_ai.di

import android.content.Context
import com.example.bohr_ai.BuildConfig
import com.example.bohr_ai.data.DashboardRepository
import com.example.bohr_ai.data.DashboardRepositoryImpl
import com.example.bohr_ai.data.SettingsRepository
import com.example.bohr_ai.data.repository.ProfileRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SupabaseClientModule {
    @Provides
    @Singleton
    fun provideSupabaseClient(): SupabaseClient = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_ANON_KEY
    ) {
        install(Postgrest)
        install(Auth)
        install(Realtime)
    }

    @Provides
    @Singleton
    fun provideDashboardRepository(client: SupabaseClient): DashboardRepository {
        return DashboardRepositoryImpl(client)
    }

    @Provides
    @Singleton
    fun provideSettingsRepository(@ApplicationContext context: Context): SettingsRepository {
        return SettingsRepository(context)
    }

    @Provides
    @Singleton
    fun provideProfileRepository(client: SupabaseClient): ProfileRepository {
        return ProfileRepository(client)
    }
}
