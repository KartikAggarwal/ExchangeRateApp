package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.*
import java.io.IOException

class RefreshRatesUseCaseTest {

    private val repository = mock<CurrencyRateRepo>()

    private val useCase = RefreshRatesUseCase(repository)

    private val cachedRates = listOf(
        ExchangeRate("USD", 1.0),
        ExchangeRate("INR", 80.0)
    )

    @Test
    fun `refresh succeeds when rates are available`() = runTest {

        whenever(repository.getRates())
            .thenReturn(cachedRates)

        val result = useCase()

        assertTrue(result.isSuccess)

        verify(repository).refreshRates()
        verify(repository).getRates()
    }

    @Test
    fun `refresh fails when rates are unavailable`() = runTest {

        whenever(repository.getRates())
            .thenReturn(emptyList())

        val result = useCase()

        assertTrue(result.isFailure)
        assertTrue(
            result.exceptionOrNull() is IllegalStateException
        )
    }

    @Test
    fun `API failure returns success when cached rates exist`() = runTest {

        doAnswer {
            throw IOException("No internet connection")
        }.whenever(repository).refreshRates()

        whenever(repository.getRates())
            .thenReturn(cachedRates)

        val result = useCase()

        assertTrue(result.isSuccess)

        verify(repository).getRates()
    }

    @Test
    fun `API failure returns failure when cache is empty`() = runTest {

        val exception = IOException("No internet connection")

        doAnswer {
            throw exception
        }.whenever(repository).refreshRates()

        whenever(repository.getRates())
            .thenReturn(emptyList())

        val result = useCase()

        assertTrue(result.isFailure)
        assertSame(exception, result.exceptionOrNull())
    }

    @Test
    fun `cancellation is propagated`() = runTest {

        doAnswer {
            throw CancellationException("Refresh cancelled")
        }.whenever(repository).refreshRates()

        val result = runCatching {
            useCase()
        }

        assertTrue(
            result.exceptionOrNull() is CancellationException
        )

        verify(repository, never()).getRates()
    }

    @Test
    fun `returns next refresh delay from repository`() = runTest {

        whenever(repository.getNextRefreshDelay())
            .thenReturn(600_000L)

        val result = useCase.getNextRefreshDelay()

        assertEquals(600_000L, result)

        verify(repository).getNextRefreshDelay()
    }
}