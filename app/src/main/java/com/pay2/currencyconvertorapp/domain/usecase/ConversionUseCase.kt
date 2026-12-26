package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import javax.inject.Inject

class ConversionUseCase @Inject constructor() {
    operator fun invoke(
        amount: Double,
        selectedCurrency: String,
        currencies: List<ConversionResponse>
    ): List<ConversionResponse> {

        require(amount.isFinite() && amount >= 0) {
            "Invalid amount"
        }

        val sourceRate = currencies.firstOrNull {
            it.currencyCode == selectedCurrency
        }?.rate ?: return emptyList()

        require(sourceRate.isFinite() && sourceRate > 0) {
            "Invalid exchange rate"
        }

        val baseAmount = amount / sourceRate
        return currencies.map { currency ->
            ConversionResponse(
                currencyCode = currency.currencyCode,
                //currencyName = currency.name,
                rate = baseAmount * currency.rate
            )
        }
    }
}