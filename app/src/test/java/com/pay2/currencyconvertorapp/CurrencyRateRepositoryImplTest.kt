package com.pay2.currencyconvertorapp

import com.pay2.currencyconvertorapp.data.api.ConversionRatesResponse
import com.pay2.currencyconvertorapp.data.api.CurrencyRateApiService
import com.pay2.currencyconvertorapp.data.database.CurrencyRateDao
import com.pay2.currencyconvertorapp.data.database.CurrencyRateEntity
import com.pay2.currencyconvertorapp.data.repository.CurrencyRateRepositoryImpl
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.*
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.junit.Assert.assertEquals

class CurrencyRateRepositoryImplTest {

    private lateinit var apiService: CurrencyRateApiService
    private lateinit var dao: CurrencyRateDao
    private lateinit var repository: CurrencyRateRepositoryImpl

    @Before
    fun setup() {
        apiService = mock()
        dao = mock()
        repository = CurrencyRateRepositoryImpl(apiService, dao)
    }

    @Test
    fun getLatestRates_should_call_API_and_update_DB_when_cache_expired() = runTest {
        val oldTimestamp = System.currentTimeMillis() - (31 * 60 * 1000) // older than 30 mins
        val appId = "test-app-id"
        val apiRates = mapOf("INR" to 82.5, "EUR" to 0.92)

        `when`(dao.getLastUpdated()).thenReturn(oldTimestamp)
        `when`(apiService.getLatestRates(appId)).thenReturn(
            ConversionRatesResponse(System.currentTimeMillis(), apiRates, "USD")
        )
        `when`(dao.getAllRates()).thenReturn(
            apiRates.map { CurrencyRateEntity(it.key, it.value, System.currentTimeMillis()) }
        )

        val result = repository.getLatestRates(appId)

        verify(apiService).getLatestRates(appId)
        verify(dao).insertAll(any())
        assertEquals(82.5, result["INR"])
    }

    @Test
    fun getLatestRates_should_not_call_API_if_cache_is_valid() = runTest {
        val validTimestamp = System.currentTimeMillis() - (5 * 60 * 1000) // within 30 minutes
        val appId = "test-app-id"
        val localRates = listOf(
            CurrencyRateEntity("USD", 1.0, validTimestamp),
            CurrencyRateEntity("INR", 82.5, validTimestamp)
        )

        `when`(dao.getLastUpdated()).thenReturn(validTimestamp)
        `when`(dao.getAllRates()).thenReturn(localRates)

        val result = repository.getLatestRates(appId)

        verify(apiService, never()).getLatestRates(any())
        assertEquals(82.5, result["INR"])
    }

    @Test
    fun getCachedRates_should_return_all_rates_from_database() = runTest {
        val rates = listOf(
            CurrencyRateEntity("USD", 1.0, System.currentTimeMillis()),
            CurrencyRateEntity("JPY", 151.0, System.currentTimeMillis())
        )

        `when`(dao.getAllRates()).thenReturn(rates)

        val result = repository.getCachedRates()

        assertEquals(2, result.size)
        assertEquals(151.0, result["JPY"])
    }
}