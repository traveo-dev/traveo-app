package com.traveo.app.feature.auth.di

import com.traveo.app.core.network.mock.MockRouteHandler
import com.traveo.app.feature.auth.data.remote.AuthApi
import com.traveo.app.feature.auth.data.remote.AuthMockHandler
import com.traveo.app.feature.auth.data.repository.AuthRepositoryImpl
import com.traveo.app.feature.auth.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @IntoSet
    abstract fun bindAuthMockHandler(handler: AuthMockHandler): MockRouteHandler

    companion object {
        @Provides
        @Singleton
        fun provideAuthApi(retrofit: Retrofit): AuthApi = retrofit.create(AuthApi::class.java)
    }
}
