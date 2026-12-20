package com.vald3nir.controleveicular.repository.di

import android.content.Context
import androidx.room.Room
import com.vald3nir.controleveicular.repository.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DatabaseModule {

    @Provides
    @Singleton
    fun bindsAppDatabase(@ApplicationContext appContext: Context): AppDatabase = Room
        .databaseBuilder(appContext, AppDatabase::class.java, "database.db")
        .fallbackToDestructiveMigration(true)
        .build()

    @Provides
    fun providesVeiculoDao(database: AppDatabase) = database.getVeiculoDao()

    @Provides
    fun providesAbastecimentoDao(database: AppDatabase) = database.getAbastecimentoDao()

    @Provides
    fun providesConsertoDao(database: AppDatabase) = database.getConsertoDao()

    @Provides
    fun providesPreventivaDao(database: AppDatabase) = database.getPreventivaDao()

    @Provides
    fun providesImpostoDao(database: AppDatabase) = database.getImpostoDao()

    @Provides
    fun providesMultaDao(database: AppDatabase) = database.getMultaDao()

    @Provides
    fun providesFinanciamentoDao(database: AppDatabase) = database.getFinanciamentoDao()

    @Provides
    fun providesPecaDao(database: AppDatabase) = database.getPecaDao()

    @Provides
    fun providesNegociacaoDao(database: AppDatabase) = database.getNegociacaoDao()
}
