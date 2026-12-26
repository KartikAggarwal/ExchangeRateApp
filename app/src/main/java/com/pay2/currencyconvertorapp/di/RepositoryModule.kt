package com.pay2.currencyconvertorapp.di

import com.pay2.currencyconvertorapp.data.local.LocalDataRepo
import com.pay2.currencyconvertorapp.data.local.LocalDataRepoImpl
import com.pay2.currencyconvertorapp.data.remote.RemoteRepo
import com.pay2.currencyconvertorapp.data.remote.RemoteRepoImpl
import com.pay2.currencyconvertorapp.data.CurrencyRateRepositoryImpl
import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLocalRepo(
        impl: LocalDataRepoImpl
    ): LocalDataRepo

    @Binds
    @Singleton
    abstract fun bindRemoteRepo(
        impl: RemoteRepoImpl
    ): RemoteRepo

    @Binds
    @Singleton
    abstract fun bindCurrencyRepository(
        impl: CurrencyRateRepositoryImpl
    ): CurrencyRateRepo
}