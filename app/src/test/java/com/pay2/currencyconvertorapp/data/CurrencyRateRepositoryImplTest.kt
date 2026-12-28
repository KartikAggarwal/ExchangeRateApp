package com.pay2.currencyconvertorapp.data

import com.pay2.currencyconvertorapp.core.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.data.local.LocalDataRepo
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateMetadataEntity
import com.pay2.currencyconvertorapp.data.remote.ConversionRatesResponse
import com.pay2.currencyconvertorapp.data.remote.RemoteRepo
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Test
import org.mockito.kotlin.*
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

class CurrencyRateRepositoryImplTest {

    private val remoteRepo = mock<RemoteRepo>()
    private val localRepo = mock<LocalDataRepo>()
    private val networkChecker = mock<NetworkChecker>()

    private val repository = CurrencyRateRepositoryImpl(
        remoteRepo,
        localRepo,
        networkChecker
    )

    private val cachedRates = listOf(
        ExchangeRateEntity("USD", 1.0),
        ExchangeRateEntity("INR", 80.0)
    )

    private val domainRates = listOf(
        ExchangeRate("USD", 1.0),
        ExchangeRate("INR", 80.0)
    )

    private val validResponse = ConversionRatesResponse(
        base = "USD",
        rates = mapOf(
            "USD" to 1.0,
            "INR" to 80.0
        )
    )

    private suspend fun mockCache(
        ageInMinutes: Long,
        rates: List<ExchangeRateEntity> = cachedRates
    ) {
        whenever(localRepo.getMetadata()).thenReturn(
            ExchangeRateMetadataEntity(
                lastSuccessfulFetchAt =
                    System.currentTimeMillis() -
                            ageInMinutes * 60_000L
            )
        )

        whenever(localRepo.getRates()).thenReturn(rates)
    }

    private suspend fun mockSuccessfulApi() {
        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(true)
        whenever(remoteRepo.getExchangeRates())
            .thenReturn(validResponse)
    }

    @Test
    fun `observe rates returns mapped domain rates`() = runTest {
        whenever(localRepo.observeRates())
            .thenReturn(flowOf(cachedRates))
        val result = repository.observeRates().first()
        assertEquals(domainRates, result)
    }

    @Test
    fun `get rates returns cached domain rates`() = runTest {
        whenever(localRepo.getRates())
            .thenReturn(cachedRates)
        val result = repository.getRates()
        assertEquals(domainRates, result)
    }

    @Test
    fun `fresh cache skips API call`() = runTest {
        mockCache(ageInMinutes = 10)
        repository.refreshRates()
        verify(remoteRepo, never()).getExchangeRates()
        verify(networkChecker, never())
            .isNetworkAvailable()
        verify(localRepo, never())
            .syncRates(any(), any())
    }

    @Test
    fun `expired cache fetches and persists rates`() = runTest {
        mockCache(ageInMinutes = 31)
        mockSuccessfulApi()
        repository.refreshRates()
        verify(remoteRepo).getExchangeRates()
        verify(localRepo).syncRates(
            eq(cachedRates),
            any()
        )
    }

    @Test
    fun `missing metadata triggers API call`() = runTest {
        whenever(localRepo.getMetadata())
            .thenReturn(null)
        whenever(localRepo.getRates())
            .thenReturn(emptyList())
        mockSuccessfulApi()
        repository.refreshRates()
        verify(remoteRepo).getExchangeRates()
        verify(localRepo).syncRates(
            eq(cachedRates),
            any()
        )
    }

    @Test
    fun `empty cache triggers API despite fresh metadata`() = runTest {

        mockCache(
            ageInMinutes = 10,
            rates = emptyList()
        )
        mockSuccessfulApi()
        repository.refreshRates()
        verify(remoteRepo).getExchangeRates()
        verify(localRepo).syncRates(
            eq(cachedRates),
            any()
        )
    }

    @Test
    fun `expired cache without internet throws exception`() = runTest {
        mockCache(ageInMinutes = 31)
        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(false)
        val result = runCatching {
            repository.refreshRates()
        }
        assertTrue(
            result.exceptionOrNull() is IOException
        )
        verify(remoteRepo, never()).getExchangeRates()
        verify(localRepo, never())
            .syncRates(any(), any())
    }

    @Test
    fun `invalid API response does not update cache`() = runTest {
        mockCache(ageInMinutes = 31)
        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(true)
        val invalidResponses = listOf(
            // Invalid base currency
            validResponse.copy(base = "EUR"),
            // Invalid USD rate
            validResponse.copy(
                rates = mapOf("USD" to 2.0)
            ),
            // Missing USD
            validResponse.copy(
                rates = mapOf("INR" to 80.0)
            ),

            // Negative exchange rate
            validResponse.copy(
                rates = mapOf(
                    "USD" to 1.0,
                    "INR" to -80.0
                )
            ),

            // Zero exchange rate
            validResponse.copy(
                rates = mapOf(
                    "USD" to 1.0,
                    "INR" to 0.0
                )
            ),

            // NaN exchange rate
            validResponse.copy(
                rates = mapOf(
                    "USD" to 1.0,
                    "INR" to Double.NaN
                )
            ),

            // Infinite exchange rate
            validResponse.copy(
                rates = mapOf(
                    "USD" to 1.0,
                    "INR" to Double.POSITIVE_INFINITY
                )
            )
        )

        invalidResponses.forEach { response ->

            whenever(remoteRepo.getExchangeRates())
                .thenReturn(response)

            val result = runCatching {
                repository.refreshRates()
            }

            assertTrue(
                result.exceptionOrNull()
                        is IllegalArgumentException
            )
        }

        verify(localRepo, never())
            .syncRates(any(), any())
    }

    @Test
    fun `API failure does not update existing cache`() = runTest {
        // Arrange
        mockCache(ageInMinutes = 31)

        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(true)

        val exception = IOException("API failed")

        whenever(remoteRepo.getExchangeRates())
            .thenAnswer { throw exception }

        // Act
        val thrown = runCatching {
            repository.refreshRates()
        }.exceptionOrNull()

        // Assert
        assertTrue(thrown is IOException)
        assertEquals(exception.message, thrown?.message)

        verify(remoteRepo).getExchangeRates()
        verify(localRepo, never()).syncRates(any(), any())
    }

    @Test
    fun `concurrent refresh requests make one API call`() = runTest {

        val isSynced = AtomicBoolean(false)
        val apiCalls = AtomicInteger(0)

        val apiStarted = CompletableDeferred<Unit>()
        val releaseApi = CompletableDeferred<Unit>()

        whenever(localRepo.getMetadata()).thenAnswer {

            if (isSynced.get()) {
                ExchangeRateMetadataEntity(
                    lastSuccessfulFetchAt =
                        System.currentTimeMillis()
                )
            } else {
                null
            }
        }

        whenever(localRepo.getRates()).thenAnswer {

            if (isSynced.get()) {
                cachedRates
            } else {
                emptyList<ExchangeRateEntity>()
            }
        }

        doAnswer {
            isSynced.set(true)
            Unit
        }.whenever(localRepo).syncRates(any(), any())

        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(true)

        val fakeRemoteRepo = object : RemoteRepo {

            override suspend fun getExchangeRates():
                    ConversionRatesResponse {

                apiCalls.incrementAndGet()

                apiStarted.complete(Unit)

                releaseApi.await()

                return validResponse
            }

            override suspend fun getCurrencies():
                    Map<String, String> = emptyMap()
        }

        val concurrentRepository = CurrencyRateRepositoryImpl(
            fakeRemoteRepo,
            localRepo,
            networkChecker
        )

        withContext(Dispatchers.IO) {

            val first = async(
                start = CoroutineStart.UNDISPATCHED
            ) {
                concurrentRepository.refreshRates()
            }

            apiStarted.await()

            val second = async(
                start = CoroutineStart.UNDISPATCHED
            ) {
                concurrentRepository.refreshRates()
            }

            releaseApi.complete(Unit)

            awaitAll(first, second)
        }

        assertEquals(1, apiCalls.get())

        verify(localRepo, times(1))
            .syncRates(any(), any())
    }

    @Test
    fun `fresh cache returns remaining refresh delay`() = runTest {
        val cacheDuration = 30 * 60_000L
        val lastFetch = System.currentTimeMillis() -
                10 * 60_000L
        whenever(localRepo.getMetadata()).thenReturn(
            ExchangeRateMetadataEntity(
                lastSuccessfulFetchAt = lastFetch
            )
        )

        whenever(localRepo.getRates())
            .thenReturn(cachedRates)
        val before = System.currentTimeMillis()
        val result = repository.getNextRefreshDelay()
        val after = System.currentTimeMillis()
        val minimumDelay =
            cacheDuration - (after - lastFetch)
        val maximumDelay =
            cacheDuration - (before - lastFetch)
        assertTrue(
            result in minimumDelay..maximumDelay
        )
    }

    @Test
    fun `expired cache returns retry delay`() = runTest {
        mockCache(ageInMinutes = 31)
        val result = repository.getNextRefreshDelay()
        assertEquals(60_000L, result)
    }

    @Test
    fun `cancelled API request does not update cache`() = runTest {
        mockCache(ageInMinutes = 31)
        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(true)
        whenever(remoteRepo.getExchangeRates())
            .thenAnswer {
                throw CancellationException("API cancelled")
            }
        val result = runCatching {
            repository.refreshRates()
        }
        assertTrue(
            result.exceptionOrNull() is CancellationException
        )
        verify(remoteRepo).getExchangeRates()
        verify(localRepo, never())
            .syncRates(any(), any())
    }

    @Test
    fun `failed API request allows subsequent refresh`() = runTest {
        // Arrange
        mockCache(ageInMinutes = 31)
        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(true)
        whenever(remoteRepo.getExchangeRates())
            .thenAnswer {
                throw IOException("API failed")
            }
            .thenReturn(validResponse)
        // First request fails
        val result = runCatching {
            repository.refreshRates()
        }
        assertTrue(result.isFailure)
        verify(localRepo, never())
            .syncRates(any(), any())
        // Second request succeeds
        repository.refreshRates()
        // Assert
        verify(remoteRepo, times(2))
            .getExchangeRates()
        verify(localRepo, times(1))
            .syncRates(eq(cachedRates), any())
    }

    @Test
    fun `empty cache without internet throws IOException`() = runTest {

        // Arrange
        whenever(localRepo.getMetadata())
            .thenReturn(null)

        whenever(localRepo.getRates())
            .thenReturn(emptyList())

        whenever(networkChecker.isNetworkAvailable())
            .thenReturn(false)

        // Act
        val result = runCatching {
            repository.refreshRates()
        }

        // Assert
        assertTrue(
            result.exceptionOrNull() is IOException
        )

        verify(remoteRepo, never()).getExchangeRates()

        verify(localRepo, never())
            .syncRates(any(), any())
    }
}