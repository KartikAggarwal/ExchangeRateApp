package com.pay2.currencyconvertorapp

import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import com.pay2.currencyconvertorapp.presentation.viewmodel.ConversionViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.mock

@OptIn(ExperimentalCoroutinesApi::class)
class ConversionViewModelTest {

    private lateinit var viewModel: ConversionViewModel
    private lateinit var useCase: ConversionUseCase
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(testDispatcher)
        useCase = mock()
        viewModel = ConversionViewModel(useCase)
    }

    @Test
    fun convert_updates_convertedRates_with_values_from_use_case() = runTest {
        val fakeRates = listOf(
            ConversionResponse("INR", 8250.0),
            ConversionResponse("EUR", 92.0)
        )

        `when`(useCase.getLatestRates("USD", 100.0)).thenReturn(fakeRates)

        viewModel.convert("USD", 100.0)
        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.convertedRates.first()
        assertEquals(2, result.size)
        assertEquals("INR", result[0].currency)
        assertEquals(8250.0, result[0].rate, 0.001)
    }

    @Test
    fun load_currency_list_from_use_case() = runTest {
        val fakeCurrency = listOf(
            "INR",
            "EUR",
            "USD"
        )

        `when`(useCase.getLatestCurrencyList()).thenReturn(fakeCurrency)

        viewModel.loadCurrencyDropDown()
        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.currencyList.first()
        assertEquals(3, result.size)
        assertEquals("INR", result[0])
        assertEquals("USD", result[2])
    }

    @Test
    fun convert_handles_IOException_and_keeps_convertedRates_empty() = runTest {
        `when`(useCase.getLatestRates("USD", 100.0)).thenThrow(java.io.IOException("Network Error"))

        viewModel.convert("USD", 100.0)
        testDispatcher.scheduler.advanceUntilIdle()

        val result = viewModel.convertedRates.first()
        assertEquals(0, result.size)
    }
}