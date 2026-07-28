package com.example.exploracaminando.di

import android.content.Context
import androidx.room.Room
import com.example.exploracaminando.data.local.db.AppDatabase
import com.example.exploracaminando.data.local.db.RouteDao
import com.example.exploracaminando.data.local.db.SavedMapDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provee las dependencias de Room. Se usa @Provides (en vez de @Binds)
 * porque AppDatabase se construye con Room.databaseBuilder, no con un
 * constructor que Hilt pueda invocar directamente.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "explora_caminando_db"
        ).addMigrations(AppDatabase.MIGRATION_1_2).build()
    }

    @Provides
    fun provideRouteDao(database: AppDatabase): RouteDao = database.routeDao()

    @Provides
    fun provideSavedMapDao(database: AppDatabase): SavedMapDao = database.savedMapDao()
}
