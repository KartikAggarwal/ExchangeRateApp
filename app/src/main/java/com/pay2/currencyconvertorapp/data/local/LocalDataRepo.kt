package com.pay2.currencyconvertorapp.data.local

import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateMetadataEntity
import kotlinx.coroutines.flow.Flow

interface LocalDataRepo {

    fun observeRates(): Flow<List<ExchangeRateEntity>>

    suspend fun getRates(): List<ExchangeRateEntity>

    suspend fun getMetadata(): ExchangeRateMetadataEntity?

    //suspend fun updateFetchAttempt(timestamp: Long)

    suspend fun syncRates(
        rates: List<ExchangeRateEntity>,
        fetchedAt: Long
    )
}