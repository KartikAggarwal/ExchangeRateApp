package com.pay2.currencyconvertorapp.presentation

import com.pay2.currencyconvertorapp.domain.model.ConversionResponse

sealed interface CurrencyUiState {
    data object Loading : CurrencyUiState
    data class Success(
        val amount: String = "1",
        val selectedCurrency: String = "USD",
        val currencies: List<ConversionResponse> = emptyList(),
        val conversions: List<ConversionResponse> = emptyList()
    ) : CurrencyUiState

    data class Error(
        val message: String
    ) : CurrencyUiState
}