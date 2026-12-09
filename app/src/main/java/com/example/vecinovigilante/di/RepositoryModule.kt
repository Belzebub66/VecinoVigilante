package com.example.vecinovigilante.di

import com.example.vecinovigilante.data.local.datastore.PreferencesDataStore
import com.example.vecinovigilante.data.local.room.IncidentDao
import com.example.vecinovigilante.data.remote.SupabaseRemoteDataSource
import com.example.vecinovigilante.data.repository.AuthRepositoryImpl
import com.example.vecinovigilante.data.repository.IncidentRepositoryImpl
import com.example.vecinovigilante.data.repository.PreferencesRepositoryImpl
import com.example.vecinovigilante.domain.repository.AuthRepository
import com.example.vecinovigilante.domain.repository.IncidentRepository
import com.example.vecinovigilante.domain.repository.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideIncidentRepository(
        incidentDao: IncidentDao,
        remoteDataSource: SupabaseRemoteDataSource
    ): IncidentRepository {
        return IncidentRepositoryImpl(incidentDao, remoteDataSource)
    }

    @Provides
    @Singleton
    fun provideAuthRepository(
        remoteDataSource: SupabaseRemoteDataSource
    ): AuthRepository {
        return AuthRepositoryImpl(remoteDataSource)
    }

    @Provides
    @Singleton
    fun providePreferencesRepository(
        preferencesDataStore: PreferencesDataStore
    ): PreferencesRepository {
        return PreferencesRepositoryImpl(preferencesDataStore)
    }
}
