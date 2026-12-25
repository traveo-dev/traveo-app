package com.traveo.app.feature.trips.di

import com.traveo.app.feature.trips.data.remote.TripsApi
import com.traveo.app.feature.trips.data.repository.TripsRepositoryImpl
import com.traveo.app.feature.trips.domain.repository.TripsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class TripsBindingsModule {
    @Binds
    @Singleton
    abstract fun bindTripsRepository(impl: TripsRepositoryImpl): TripsRepository
}

@Module
@InstallIn(SingletonComponent::class)
object TripsNetworkModule {
    @Provides
    @Singleton
    fun provideTripsApi(retrofit: Retrofit): TripsApi = retrofit.create(TripsApi::class.java)
}
