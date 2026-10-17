package com.hostel.habo_minimalhabittracker.di

import android.app.Application
import androidx.room.Room
import com.hostel.habo_minimalhabittracker.data.db.HabitDatabase
import com.hostel.habo_minimalhabittracker.data.preferences.UserPreferences
import com.hostel.habo_minimalhabittracker.data.repository.HabitRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideDatabase(application: Application): HabitDatabase =
        Room.databaseBuilder(
            application.applicationContext,
            HabitDatabase::class.java,
            "habit_tracker_db"
        ).addMigrations(HabitDatabase.MIGRATION_2_3).build()

    @Provides
    @Singleton
    fun provideRepository(database: HabitDatabase): HabitRepository =
        HabitRepository(database.habitDao(), database.habitRecordDao(), database.achievementDao())

    @Provides
    @Singleton
    fun provideUserPreferences(application: Application): UserPreferences =
        UserPreferences(application.applicationContext)
}
