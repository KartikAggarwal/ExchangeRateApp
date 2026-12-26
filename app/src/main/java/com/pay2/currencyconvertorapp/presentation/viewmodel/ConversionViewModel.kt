package com.pay2.currencyconvertorapp.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import com.pay2.currencyconvertorapp.domain.usecase.ObserveRatesUseCase
import com.pay2.currencyconvertorapp.domain.usecase.RefreshRatesUseCase
import com.pay2.currencyconvertorapp.presentation.CurrencyUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class ConversionViewModel @Inject constructor(
    private val observeRatesUseCase: ObserveRatesUseCase,
    private val refreshRatesUseCase: RefreshRatesUseCase,
    private val conversionUseCase: ConversionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<CurrencyUiState>(CurrencyUiState.Loading)
    val uiState = _uiState.asStateFlow()

    private var debounceJob: Job? = null

    init {
        observeRates()
        refreshRates()
    }

    private fun observeRates() {
        viewModelScope.launch {
            observeRatesUseCase()
                .catch {
                    _uiState.value = CurrencyUiState.Error(
                        it.message ?: "Unable to load currencies"
                    )
                }
                .collect { currencies ->
                    if (currencies.isEmpty()) return@collect
                    val state = _uiState.value
                            as? CurrencyUiState.Success
                        ?: CurrencyUiState.Success()

                    val selectedCurrency = if (
                        currencies.any {
                            it.currencyCode == state.selectedCurrency
                        }
                    ) {
                        state.selectedCurrency
                    } else {
                        currencies.first().currencyCode
                    }
                    updateConversions(
                        state.copy(
                            currencies = currencies,
                            selectedCurrency = selectedCurrency
                        )
                    )
                }
        }
    }

    fun refreshRates() {
        viewModelScope.launch {
            if (_uiState.value !is CurrencyUiState.Success) {
                _uiState.value = CurrencyUiState.Loading
            }
            try {
                refreshRatesUseCase()
                    .onFailure { exception ->
                        handleError(exception)
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    private fun debounceRefresh() {
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            delay(500)
            refreshRates()
        }
    }

    fun onAmountChanged(amount: String) {
        val state = _uiState.value
                as? CurrencyUiState.Success ?: return
        updateConversions(
            state.copy(amount = amount)
        )

        debounceRefresh()
    }

    fun onCurrencySelected(currencyCode: String) {
        val state = _uiState.value
                as? CurrencyUiState.Success ?: return
        updateConversions(
            state.copy(selectedCurrency = currencyCode)
        )

        debounceRefresh()
    }

    private fun updateConversions(
        state: CurrencyUiState.Success
    ) {
        val amount = state.amount.toDoubleOrNull()
        val conversions = if (
            amount != null && amount.isFinite() && amount >= 0
        ) {
            conversionUseCase(
                amount = amount,
                selectedCurrency = state.selectedCurrency,
                currencies = state.currencies
            )
        } else {
            emptyList()
        }

        _uiState.value = state.copy(
            conversions = conversions
        )
    }

    private fun handleError(exception: Throwable) {
        if (_uiState.value !is CurrencyUiState.Success) {
            _uiState.value = CurrencyUiState.Error(
                exception.message ?: "Something went wrong"
            )
        }
    }
}