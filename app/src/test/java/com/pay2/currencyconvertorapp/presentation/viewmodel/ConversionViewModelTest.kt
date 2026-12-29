package com.pay2.currencyconvertorapp.presentation.viewmodel

import androidx.lifecycle.viewModelScope
import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import com.pay2.currencyconvertorapp.domain.usecase.ObserveRatesUseCase
import com.pay2.currencyconvertorapp.domain.usecase.RefreshRatesUseCase
import com.pay2.currencyconvertorapp.presentation.CurrencyUiState
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ConversionViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var repository: FakeCurrencyRateRepo
    private lateinit var viewModel: ConversionViewModel

    private val rates = listOf(
        ExchangeRate("USD", 1.0), ExchangeRate("INR", 80.0), ExchangeRate("EUR", 0.8)
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeCurrencyRateRepo()
        viewModel = ConversionViewModel(
            observeRatesUseCase = ObserveRatesUseCase(repository),
            refreshRatesUseCase = RefreshRatesUseCase(repository),
            conversionUseCase = ConversionUseCase()
        )
    }

    @After
    fun tearDown() {
        viewModel.viewModelScope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() = runTest {
        runCurrent()
        assertEquals(
            CurrencyUiState.Loading, viewModel.uiState.value
        )
    }

    @Test
    fun `available rates produce Success state`() = runTest {
        repository.rates.value = rates

        val state = awaitSuccess()

        assertEquals("1", state.amount)
        assertEquals("USD", state.selectedCurrency)
        assertEquals(rates, state.currencies)
        assertEquals(3, state.conversions.size)
    }

    @Test
    fun `amount change recalculates conversions`() = runTest {
        repository.rates.value = rates
        awaitSuccess()
        viewModel.onAmountChanged("100")
        val state = awaitSuccess()
        assertEquals("100", state.amount)
        val conversions = state.conversions.associate {
            it.currencyCode to it.amount
        }
        assertEquals(8000.0, conversions.getValue("INR"), 0.0001)
    }

    @Test
    fun `currency selection recalculates conversions`() = runTest {
        repository.rates.value = rates
        awaitSuccess()
        viewModel.onAmountChanged("800")
        awaitSuccess()
        viewModel.onCurrencySelected("INR")
        val state = awaitSuccess()
        assertEquals("INR", state.selectedCurrency)
        val conversions = state.conversions.associate {
            it.currencyCode to it.amount
        }
        assertEquals(10.0, conversions.getValue("USD"), 0.0001)
    }

    @Test
    fun `invalid amount produces empty conversions`() = runTest {
        repository.rates.value = rates
        awaitSuccess()

        val invalidAmounts = listOf(
            "",
            ".",
            "abc",
            "-10",
            "NaN",
            "Infinity",
            "100a",
            "10.5.2"
        )

        invalidAmounts.forEach { input ->
            viewModel.onAmountChanged(input)
            runCurrent()

            val state = viewModel.uiState.value as CurrencyUiState.Success
            assertEquals(input, state.amount)
            assertTrue(state.conversions.isEmpty())
            assertEquals(rates, state.currencies)

            val expectedError = if (input.isEmpty() || input == ".") {
                null
            } else {
                "Enter a valid amount"
            }

            assertEquals(expectedError, state.amountError)
        }
    }

    @Test
    fun `rapid amount changes use latest amount`() = runTest {
        repository.rates.value = rates
        awaitSuccess()

        viewModel.onAmountChanged("10")
        viewModel.onAmountChanged("20")
        viewModel.onAmountChanged("100")

        val state = awaitSuccess()

        assertEquals("100", state.amount)

        val conversions = state.conversions.associate {
            it.currencyCode to it.amount
        }

        assertEquals(8000.0, conversions.getValue("INR"), 0.0001)
    }

    @Test
    fun `updated rates recalculate conversions`() = runTest {
        repository.rates.value = rates
        awaitSuccess()

        val updatedRates = listOf(
            ExchangeRate("USD", 1.0), ExchangeRate("INR", 90.0), ExchangeRate("EUR", 0.9)
        )

        repository.rates.value = updatedRates

        val state = viewModel.uiState.first {
            it is CurrencyUiState.Success && it.currencies == updatedRates && it.conversions.isNotEmpty()
        } as CurrencyUiState.Success

        val conversions = state.conversions.associate {
            it.currencyCode to it.amount
        }

        assertEquals(90.0, conversions.getValue("INR"), 0.0001)
    }

    @Test
    fun `refresh failure without cache produces Error state`() = runTest {
        repository.refreshError = IOException("No internet connection")

        viewModel.refreshRates()

        runCurrent()

        val state = viewModel.uiState.value

        assertTrue(state is CurrencyUiState.Error)

        assertEquals(
            "No internet connection", (state as CurrencyUiState.Error).message
        )
    }

    @Test
    fun `refresh failure with cache retains Success state`() = runTest {
        repository.rates.value = rates

        val previousState = awaitSuccess()

        repository.refreshError = IOException("No internet connection")

        viewModel.refreshRates()

        runCurrent()

        assertEquals(previousState, viewModel.uiState.value)
        assertEquals(1, repository.refreshCalls)
    }

    @Test
    fun `concurrent refresh requests execute only once`() = runTest {
        repository.refreshGate = CompletableDeferred()

        viewModel.refreshRates()

        runCurrent()

        viewModel.refreshRates()
        viewModel.refreshRates()

        runCurrent()

        assertEquals(1, repository.refreshCalls)

        repository.refreshGate?.complete(Unit)

        runCurrent()
    }

    @Test
    fun `scheduled refresh executes after next refresh delay`() = runTest {
        repository.nextRefreshDelay = 60_000L

        val job = backgroundScope.launch {
            viewModel.scheduleRefresh()
        }

        runCurrent()

        assertEquals(1, repository.refreshCalls)

        advanceTimeBy(59_999L)
        runCurrent()

        assertEquals(1, repository.refreshCalls)

        advanceTimeBy(1L)
        runCurrent()

        assertEquals(2, repository.refreshCalls)

        job.cancel()
    }

    @Test
    fun `updated rates preserve amount and selected currency`() = runTest {

        // Arrange
        repository.rates.value = rates
        awaitSuccess()

        viewModel.onAmountChanged("800")
        awaitSuccess()

        viewModel.onCurrencySelected("INR")
        awaitSuccess()

        val updatedRates = listOf(
            ExchangeRate("USD", 1.0),
            ExchangeRate("INR", 100.0),
            ExchangeRate("EUR", 0.8)
        )

        // Act
        repository.rates.value = updatedRates

        val state = viewModel.uiState.first {
            it is CurrencyUiState.Success &&
                    it.currencies == updatedRates &&
                    it.conversions.isNotEmpty()
        } as CurrencyUiState.Success

        // Assert
        assertEquals("800", state.amount)
        assertEquals("INR", state.selectedCurrency)

        val conversions = state.conversions.associate {
            it.currencyCode to it.amount
        }

        assertEquals(8.0, conversions.getValue("USD"), 0.0001)
    }

    @Test
    fun `removed selected currency uses fallback currency`() = runTest {

        // Arrange
        repository.rates.value = rates
        awaitSuccess()

        viewModel.onCurrencySelected("INR")

        val previousState = awaitSuccess()

        assertEquals("INR", previousState.selectedCurrency)

        val updatedRates = listOf(
            ExchangeRate("USD", 1.0),
            ExchangeRate("EUR", 0.8)
        )

        // Act
        repository.rates.value = updatedRates

        val state = viewModel.uiState.first {
            it is CurrencyUiState.Success &&
                    it.currencies == updatedRates &&
                    it.conversions.isNotEmpty()
        } as CurrencyUiState.Success

        // Assert
        assertEquals("USD", state.selectedCurrency)

        assertFalse(
            state.currencies.any {
                it.currencyCode == "INR"
            }
        )

        assertEquals(2, state.conversions.size)
    }

    @Test
    fun `retry after refresh failure transitions to Success`() = runTest {

        // Arrange
        repository.refreshError =
            IOException("No internet connection")

        // First refresh fails
        viewModel.refreshRates()
        runCurrent()

        assertTrue(
            viewModel.uiState.value is CurrencyUiState.Error
        )

        // Internet restored
        repository.refreshError = null
        repository.refreshedRates = rates

        // User clicks Retry
        viewModel.refreshRates()

        val state = awaitSuccess()

        // Assert
        assertEquals(rates, state.currencies)
        assertEquals("USD", state.selectedCurrency)
        assertEquals(3, state.conversions.size)
        assertEquals(2, repository.refreshCalls)
    }

    private suspend fun awaitSuccess(): CurrencyUiState.Success {
        return viewModel.uiState.first {
            it is CurrencyUiState.Success && it.conversions.isNotEmpty()
        } as CurrencyUiState.Success
    }

    private class FakeCurrencyRateRepo : CurrencyRateRepo {

        val rates = MutableStateFlow<List<ExchangeRate>>(emptyList())

        var refreshError: Exception? = null
        var refreshCalls = 0
        var refreshGate: CompletableDeferred<Unit>? = null
        var nextRefreshDelay = 60_000L

        var refreshedRates: List<ExchangeRate>? = null

        override fun observeRates() = rates

        override suspend fun getRates(): List<ExchangeRate> {
            return rates.value
        }

        override suspend fun refreshRates() {
            refreshCalls++
            refreshGate?.await()
            refreshError?.let {
                throw it
            }
            refreshedRates?.let {
                rates.value = it
            }
        }

        override suspend fun getNextRefreshDelay(): Long {
            return nextRefreshDelay
        }
    }
}