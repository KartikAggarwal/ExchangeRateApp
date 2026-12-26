package com.pay2.currencyconvertorapp.domain

import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import kotlinx.coroutines.flow.Flow

interface CurrencyRateRepo {
    fun observeRates(): Flow<List<ConversionResponse>>

    suspend fun getRates(): List<ConversionResponse>

    suspend fun refreshRates()
}