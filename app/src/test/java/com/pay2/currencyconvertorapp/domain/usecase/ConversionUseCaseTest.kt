package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test

class ConversionUseCaseTest {

    private val useCase = ConversionUseCase()

    private val currencies = listOf(
        ExchangeRate("USD", 1.0),
        ExchangeRate("INR", 80.0),
        ExchangeRate("EUR", 0.8)
    )

    @Test
    fun `convert USD to all currencies`() = runTest {
        val result = useCase(100.0, "USD", currencies)
            .associate { it.currencyCode to it.amount }
        assertEquals(3, result.size)
        assertEquals(100.0, result.getValue("USD"), 0.0001)
        assertEquals(8000.0, result.getValue("INR"), 0.0001)
        assertEquals(80.0, result.getValue("EUR"), 0.0001)
    }

    @Test
    fun `convert INR to all currencies`() = runTest {
        val result = useCase(800.0, "INR", currencies)
            .associate { it.currencyCode to it.amount }
        assertEquals(3, result.size)
        assertEquals(10.0, result.getValue("USD"), 0.0001)
        assertEquals(800.0, result.getValue("INR"), 0.0001)
        assertEquals(8.0, result.getValue("EUR"), 0.0001)
    }

    @Test
    fun `convert decimal amount`() = runTest {
        val result = useCase(10.5, "USD", currencies)
            .associate { it.currencyCode to it.amount }
        assertEquals(840.0, result.getValue("INR"), 0.0001)
        assertEquals(8.4, result.getValue("EUR"), 0.0001)
    }

    @Test
    fun `zero amount returns zero conversions`() = runTest {
        val result = useCase(0.0, "USD", currencies)
        assertEquals(3, result.size)
        assertTrue(result.all { it.amount == 0.0 })
    }

    @Test
    fun `empty currency list returns empty result`() = runTest {
        val result = useCase(100.0, "USD", emptyList())
        assertTrue(result.isEmpty())
    }

    @Test
    fun `unknown selected currency returns empty result`() = runTest {
        val result = useCase(100.0, "XYZ", currencies)
        assertTrue(result.isEmpty())
    }

    @Test
    fun `invalid amount throws exception`() = runTest {
        val invalidAmounts = listOf(
            -100.0,
            Double.NaN,
            Double.POSITIVE_INFINITY
        )
        invalidAmounts.forEach { amount ->
            val result = runCatching {
                useCase(amount, "USD", currencies)
            }
            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException
            )
        }
    }

    @Test
    fun `invalid source rate throws exception`() = runTest {
        val invalidRates = listOf(
            0.0,
            -1.0,
            Double.NaN,
            Double.POSITIVE_INFINITY
        )
        invalidRates.forEach { rate ->
            val invalidCurrencies = listOf(
                ExchangeRate("USD", rate),
                ExchangeRate("INR", 80.0)
            )
            val result = runCatching {
                useCase(100.0, "USD", invalidCurrencies)
            }
            assertTrue(
                result.exceptionOrNull() is IllegalArgumentException
            )
        }
    }
}