package com.pay2.currencyconvertorapp.di

import android.content.Context
import androidx.room.Room
import com.pay2.currencyconvertorapp.data.local.AppDatabase
import com.pay2.currencyconvertorapp.data.local.dao.ExchangeRateDao
import com.pay2.currencyconvertorapp.data.local.dao.ExchangeRateMetaDataDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataBaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "exchangeDB")
            .fallbackToDestructiveMigration(false)
            .build()

    @Provides
    fun provideExchangeRateDao(db: AppDatabase): ExchangeRateDao =
        db.exchangeRateDao()

    @Provides
    fun provideExchangeRateMetaDao(db: AppDatabase): ExchangeRateMetaDataDao =
        db.exchangeRateMetaDao()
}