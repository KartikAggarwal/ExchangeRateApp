package com.pay2.currencyconvertorapp.di

import com.pay2.currencyconvertorapp.core.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.core.networkchecker.NetworkCheckerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkCheckerModule {
    @Binds
    @Singleton
    abstract fun bindNetworkChecker(
        impl: NetworkCheckerImpl
    ): NetworkChecker
}