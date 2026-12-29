package com.pay2.currencyconvertorapp.presentation

import com.pay2.currencyconvertorapp.domain.model.ConvertedAmount
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate

sealed interface CurrencyUiState {
    data object Loading : CurrencyUiState
    data class Success(
        val amount: String = "1",
        val amountError: String? = null,
        val selectedCurrency: String = "USD",
        val currencies: List<ExchangeRate> = emptyList(),
        val conversions: List<ConvertedAmount> = emptyList()
    ) : CurrencyUiState

    data class Error(
        val message: String
    ) : CurrencyUiState
}