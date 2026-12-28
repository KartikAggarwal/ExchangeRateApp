package com.pay2.currencyconvertorapp.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LocalDataRepoImplTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: LocalDataRepoImpl

    private val rates = listOf(
        ExchangeRateEntity("USD", 1.0),
        ExchangeRateEntity("INR", 80.0),
        ExchangeRateEntity("EUR", 0.8)
    )

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        database = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java
        ).build()

        repository = LocalDataRepoImpl(
            appDatabase = database,
            exchangeRateDao = database.exchangeRateDao(),
            metaDataDao = database.exchangeRateMetaDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun firstSynchronizationInsertsRatesAndMetadata() = runBlocking {
        val fetchedAt = 1000L

        repository.syncRates(rates, fetchedAt)

        val savedRates = repository.getRates()
        val metadata = repository.getMetadata()

        Assert.assertEquals(rates.toSet(), savedRates.toSet())
        Assert.assertEquals(fetchedAt, metadata?.lastSuccessfulFetchAt)
        Assert.assertEquals("USD", metadata?.baseCurrency)
    }

    @Test
    fun synchronizationUpdatesExistingRates() = runBlocking {
        repository.syncRates(rates, 1000L)

        val updatedRates = listOf(
            ExchangeRateEntity("USD", 1.0),
            ExchangeRateEntity("INR", 90.0),
            ExchangeRateEntity("EUR", 0.8)
        )

        repository.syncRates(updatedRates, 2000L)

        Assert.assertEquals(
            updatedRates.toSet(), repository.getRates().toSet()
        )

        Assert.assertEquals(
            2000L, repository.getMetadata()?.lastSuccessfulFetchAt
        )
    }

    @Test
    fun synchronizationInsertsNewAndDeletesRemovedCurrencies() = runBlocking {

        repository.syncRates(rates, 1000L)

        val updatedRates = listOf(
            ExchangeRateEntity("USD", 1.0),
            ExchangeRateEntity("INR", 80.0),
            ExchangeRateEntity("GBP", 0.75)
        )

        repository.syncRates(updatedRates, 2000L)

        val savedRates = repository.getRates()

        Assert.assertEquals(
            updatedRates.toSet(), savedRates.toSet()
        )

        Assert.assertFalse(
            savedRates.any { it.currencyCode == "EUR" })

        Assert.assertTrue(
            savedRates.any { it.currencyCode == "GBP" })
    }

    @Test
    fun unchangedRatesUpdateFetchTimestamp() = runBlocking {
        repository.syncRates(rates, 1000L)

        repository.syncRates(rates, 2000L)

        Assert.assertEquals(
            rates.toSet(), repository.getRates().toSet()
        )

        Assert.assertEquals(
            2000L, repository.getMetadata()?.lastSuccessfulFetchAt
        )
    }

    @Test
    fun emptyRatesDoNotModifyExistingCache() = runBlocking {
        repository.syncRates(rates, 1000L)

        val exception = runCatching {
            repository.syncRates(emptyList(), 2000L)
        }.exceptionOrNull()

        Assert.assertTrue(exception is IllegalArgumentException)

        Assert.assertEquals(
            rates.toSet(), repository.getRates().toSet()
        )

        Assert.assertEquals(
            1000L, repository.getMetadata()?.lastSuccessfulFetchAt
        )
    }

    @Test
    fun observeRatesEmitsUpdatedData() = runBlocking {
        val initialEmission = CompletableDeferred<Unit>()

        val emissions = async {
            repository.observeRates().onEach {
                initialEmission.complete(Unit)
            }.take(2).toList()
        }

        withTimeout(5_000L) {
            initialEmission.await()

            repository.syncRates(rates, 1000L)

            val result = emissions.await()

            Assert.assertTrue(result[0].isEmpty())

            Assert.assertEquals(
                rates.sortedBy { it.currencyCode }, result[1]
            )
        }
    }
}