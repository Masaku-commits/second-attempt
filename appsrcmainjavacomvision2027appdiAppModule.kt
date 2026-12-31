package com.vision2027.app.di

import android.content.Context
import androidx.room.Room
import com.vision2027.app.data.AppDatabase
import com.vision2027.app.data.OnboardingStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): AppDatabase =
        Room.databaseBuilder(ctx, AppDatabase::class.java, "vision2027.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    @Singleton
    fun provideOnboardingStore(@ApplicationContext ctx: Context): OnboardingStore =
        OnboardingStore(ctx)
}