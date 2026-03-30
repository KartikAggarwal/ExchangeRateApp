package com.pay2.currencyconvertorapp

import com.pay2.currencyconvertorapp.data.repository.CurrencyRateRepositoryImpl
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.junit.Assert.assertTrue
import org.mockito.kotlin.whenever

class ConversionUseCaseTest {

    private lateinit var repository: CurrencyRateRepositoryImpl
    private lateinit var networkChecker: NetworkChecker
    private lateinit var useCase: ConversionUseCase

    @Before
    fun setUp() {
        repository = mock()
        networkChecker = mock()
        useCase = ConversionUseCase(repository, networkChecker)
    }

    @Test
    fun returns_converted_rates_from_API_when_network_is_connected() = runTest {
        val fakeRates = mapOf("INR" to 82.5, "EUR" to 0.92)
        whenever(networkChecker.isConnected()).thenReturn(true)
        whenever(repository.getLatestRates(any())).thenReturn(fakeRates)

        val result = useCase.getLatestRates("USD", 100.0)

        assertTrue(result.any { it.currency == "INR" && it.rate == 8250.0 })
        assertTrue(result.any { it.currency == "EUR" && it.rate == 92.0 })
    }

    @Test
    fun return_converted_rates_from_cache_when_network_is_not_connected() = runTest {
        val cachedRates = mapOf("INR" to 82.5, "JPY" to 148.3)
        whenever(networkChecker.isConnected()).thenReturn(false)
        whenever(repository.getCachedRates()).thenReturn(cachedRates)

        val result = useCase.getLatestRates("USD", 50.0)

        println("Result = $result")

        assertTrue(result.any { it.currency == "INR" && it.rate == 4125.0 })
        assertTrue(result.any { it.currency == "JPY" && it.rate == 7415.000000000001 })
    }

    @Test(expected = java.io.IOException::class)
    fun throws_IOException_when_no_internet_and_no_cache() = runTest {
        whenever(networkChecker.isConnected()).thenReturn(false)
        whenever(repository.getCachedRates()).thenReturn(emptyMap())

        useCase.getLatestRates("USD", 100.0) // should throw IOException
    }
}
