package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.domain.model.ConvertedAmount
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ConversionUseCase @Inject constructor() {
    suspend operator fun invoke(
        amount: Double,
        selectedCurrency: String,
        currencies: List<ExchangeRate>
    ): List<ConvertedAmount> = withContext(Dispatchers.Default) {

        require(amount.isFinite() && amount >= 0) {
            "Invalid amount"
        }

        val sourceRate = currencies.firstOrNull {
            it.currencyCode == selectedCurrency
        }?.rate ?: return@withContext emptyList()

        require(sourceRate.isFinite() && sourceRate > 0) {
            "Invalid exchange rate"
        }

        val baseAmount = amount / sourceRate
        currencies.map { currency ->
            ConvertedAmount(
                currencyCode = currency.currencyCode,
                amount = baseAmount * currency.rate
            )
        }
    }
}