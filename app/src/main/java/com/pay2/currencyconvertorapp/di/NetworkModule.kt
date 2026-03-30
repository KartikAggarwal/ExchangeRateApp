package com.pay2.currencyconvertorapp.di

import android.content.Context
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkCheckerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    fun provideNetworkChecker(@ApplicationContext context: Context): NetworkChecker =
        NetworkCheckerImpl(context)
}