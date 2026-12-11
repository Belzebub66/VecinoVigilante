package com.example.vecinovigilante.di

import com.example.vecinovigilante.domain.repository.AuthRepository
import com.example.vecinovigilante.domain.repository.IncidentRepository
import com.example.vecinovigilante.domain.repository.PreferencesRepository
import com.example.vecinovigilante.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {

    @Provides
    @Singleton
    fun provideGetNearbyIncidentsUseCase(repository: IncidentRepository) = GetNearbyIncidentsUseCase(repository)

    @Provides
    @Singleton
    fun provideCreateReportUseCase(repository: IncidentRepository) = CreateReportUseCase(repository)

    @Provides
    @Singleton
    fun provideVoteIncidentUseCase(repository: IncidentRepository) = VoteIncidentUseCase(repository)

    @Provides
    @Singleton
    fun provideUpdateIncidentStatusUseCase(repository: IncidentRepository) = UpdateIncidentStatusUseCase(repository)

    @Provides
    @Singleton
    fun provideDeleteIncidentUseCase(repository: IncidentRepository) = DeleteIncidentUseCase(repository)

    @Provides
    @Singleton
    fun provideSignInUseCase(repository: AuthRepository) = SignInUseCase(repository)

    @Provides
    @Singleton
    fun provideSignInAnonymouslyUseCase(repository: AuthRepository) = SignInAnonymouslyUseCase(repository)

    @Provides
    @Singleton
    fun provideSignUpUseCase(repository: AuthRepository) = SignUpUseCase(repository)

    @Provides
    @Singleton
    fun provideSignOutUseCase(repository: AuthRepository) = SignOutUseCase(repository)

    @Provides
    @Singleton
    fun provideGetUserPreferencesUseCase(repository: PreferencesRepository) = GetUserPreferencesUseCase(repository)

    @Provides
    @Singleton
    fun provideSaveUserPreferencesUseCase(repository: PreferencesRepository) = SaveUserPreferencesUseCase(repository)
}
