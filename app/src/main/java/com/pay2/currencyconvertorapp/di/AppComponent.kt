package com.pay2.currencyconvertorapp.di

import android.content.Context
import androidx.room.Room
import com.pay2.currencyconvertorapp.data.api.CurrencyRateApiService
import com.pay2.currencyconvertorapp.data.database.AppDatabase
import com.pay2.currencyconvertorapp.data.database.CurrencyRateDao
import com.pay2.currencyconvertorapp.data.repository.CurrencyRateRepositoryImpl
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    @Provides
    @Singleton
    fun provideOkHttp(): OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        })
        .build()

    @Provides
    @Singleton
    fun provideRetrofit(client: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl("https://openexchangerates.org/api/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides
    fun provideCurrencyApi(retrofit: Retrofit): CurrencyRateApiService =
        retrofit.create(CurrencyRateApiService::class.java)


    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "exchangeDB")
            .fallbackToDestructiveMigration(false)
            .build()

    @Provides
    fun provideCurrencyDao(db: AppDatabase): CurrencyRateDao =
        db.currencyRateDao()

    @Provides
    fun provideRepository(
        api: CurrencyRateApiService,
        dao: CurrencyRateDao
    ): CurrencyRateRepositoryImpl =
        CurrencyRateRepositoryImpl(api, dao)

    @Provides
    fun provideUseCase(
        repo: CurrencyRateRepositoryImpl,
        networkChecker: NetworkChecker
    ): ConversionUseCase =
        ConversionUseCase(repo, networkChecker)
}
