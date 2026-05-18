package com.square.repos.di

import com.square.repos.data.repository.RepositoryRepositoryImpl
import com.square.repos.domain.repository.RepositoryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module that binds the concrete repository implementation to its interface.
 *
 * @author Krunal Pujara
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRepositoryRepository(
        impl: RepositoryRepositoryImpl
    ): RepositoryRepository
}
