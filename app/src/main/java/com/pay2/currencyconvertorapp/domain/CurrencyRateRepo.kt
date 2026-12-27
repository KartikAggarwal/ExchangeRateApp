package com.pay2.currencyconvertorapp.domain

import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import kotlinx.coroutines.flow.Flow

interface CurrencyRateRepo {
    fun observeRates(): Flow<List<ExchangeRate>>

    suspend fun getRates(): List<ExchangeRate>

    suspend fun refreshRates()

    suspend fun getNextRefreshDelay(): Long
}