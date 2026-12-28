package com.pay2.currencyconvertorapp.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import com.pay2.currencyconvertorapp.domain.usecase.ObserveRatesUseCase
import com.pay2.currencyconvertorapp.domain.usecase.RefreshRatesUseCase
import com.pay2.currencyconvertorapp.presentation.CurrencyUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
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

    private var conversionJob: Job? = null
    private var refreshJob: Job? = null

    init {
        observeRates()
    }

    private fun observeRates() {
        viewModelScope.launch {
            observeRatesUseCase()
                .retryWhen { cause, _ ->
                    conversionJob?.cancel()
                    _uiState.value = CurrencyUiState.Error(
                        cause.message ?: "Unable to load currencies"
                    )
                    delay(2000L)
                    true
                }.collect { currencies ->
                    if (currencies.isEmpty()) return@collect
                    val state =
                        _uiState.value as? CurrencyUiState.Success ?: CurrencyUiState.Success()

                    val selectedCurrency = if (currencies.any {
                            it.currencyCode == state.selectedCurrency
                        }) {
                        state.selectedCurrency
                    } else {
                        currencies.first().currencyCode
                    }
                    updateConversions(
                        state.copy(
                            currencies = currencies, selectedCurrency = selectedCurrency
                        )
                    )
                }
        }
    }

    fun refreshRates() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            if (_uiState.value !is CurrencyUiState.Success) {
                _uiState.value = CurrencyUiState.Loading
            }
            try {
                refreshRatesUseCase().onFailure { exception ->
                    handleError(exception)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    fun onAmountChanged(amount: String) {
        val state = _uiState.value as? CurrencyUiState.Success ?: return

        updateConversions(
            state.copy(amount = amount)
        )
    }

    fun onCurrencySelected(currencyCode: String) {
        val state = _uiState.value as? CurrencyUiState.Success ?: return
        updateConversions(
            state.copy(selectedCurrency = currencyCode)
        )
    }

    private fun updateConversions(
        state: CurrencyUiState.Success
    ) {
        conversionJob?.cancel()
        _uiState.value = state.copy(conversions = emptyList())
        conversionJob = viewModelScope.launch {
            val amount = state.amount.toDoubleOrNull()
            val conversions = if (amount != null && amount.isFinite() && amount >= 0) {
                conversionUseCase(
                    amount = amount,
                    selectedCurrency = state.selectedCurrency,
                    currencies = state.currencies
                )
            } else {
                emptyList()
            }

            ensureActive()

            _uiState.value = state.copy(
                conversions = conversions
            )
        }
    }

    private fun handleError(exception: Throwable) {
        if (_uiState.value !is CurrencyUiState.Success) {
            _uiState.value = CurrencyUiState.Error(
                exception.message ?: "Something went wrong"
            )
        }
    }

    suspend fun scheduleRefresh() {
        while (currentCoroutineContext().isActive) {
            refreshRates()
            refreshJob?.join()
            val nextDelay = try {
                refreshRatesUseCase.getNextRefreshDelay()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                60_000L
            }
            delay(nextDelay)
        }
    }
}