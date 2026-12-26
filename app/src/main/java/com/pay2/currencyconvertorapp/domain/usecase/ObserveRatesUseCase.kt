package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveRatesUseCase @Inject constructor(
    private val repository: CurrencyRateRepo
) {
    operator fun invoke(): Flow<List<ConversionResponse>> {
        return repository.observeRates()
    }
}