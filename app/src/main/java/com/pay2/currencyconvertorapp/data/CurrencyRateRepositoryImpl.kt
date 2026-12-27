package com.pay2.currencyconvertorapp.data

import com.pay2.currencyconvertorapp.core.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.data.local.LocalDataRepo
import com.pay2.currencyconvertorapp.data.local.entities.toDomain
import com.pay2.currencyconvertorapp.data.remote.RemoteRepo
import com.pay2.currencyconvertorapp.data.remote.toEntities
import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

/**
 * Repository class for api calling and DB calls
 */
class CurrencyRateRepositoryImpl @Inject constructor(
    private val remoteRepo: RemoteRepo,
    private val localRepo: LocalDataRepo,
    private val networkChecker: NetworkChecker
) : CurrencyRateRepo {

    private val refreshMutex = Mutex()

    companion object {
        private const val CACHE_DURATION = 30 * 60 * 1000L
    }

    override fun observeRates(): Flow<List<ExchangeRate>> {
        return localRepo.observeRates()
            .map { rates ->
                rates.map { it.toDomain() }
            }.flowOn(Dispatchers.IO)
    }

    override suspend fun getRates(): List<ExchangeRate> {
        return withContext(Dispatchers.IO) {
            localRepo.getRates()
                .map { it.toDomain() }
        }
    }

    override suspend fun refreshRates() {
        withContext(Dispatchers.IO) {
            refreshMutex.withLock {
                val metadata = localRepo.getMetadata()
                val cachedRates = localRepo.getRates()
                val lastSuccessfulFetchAt = metadata?.lastSuccessfulFetchAt

                val isCacheValid = cachedRates.isNotEmpty() &&
                        lastSuccessfulFetchAt != null &&
                        System.currentTimeMillis() - lastSuccessfulFetchAt < CACHE_DURATION

                if (isCacheValid) {
                    return@withContext
                }

                if (!networkChecker.isNetworkAvailable()) {
                    throw IOException("No internet connection")
                }

                val response = remoteRepo.getExchangeRates()
                require(response.base == "USD")
                require(response.rates["USD"] == 1.0)
                require(response.rates.values.all {
                    it.isFinite() && it > 0
                })

                localRepo.syncRates(
                    rates = response.toEntities(),
                    fetchedAt = System.currentTimeMillis()
                )
            }
        }
    }

    override suspend fun getNextRefreshDelay(): Long {
        return withContext(Dispatchers.IO) {
            val lastFetch = localRepo.getMetadata()
                ?.lastSuccessfulFetchAt ?: 0L

            val remainingTime = CACHE_DURATION -
                    (System.currentTimeMillis() - lastFetch)

            if (remainingTime in 1L..CACHE_DURATION &&
                localRepo.getRates().isNotEmpty()
            ) {
                remainingTime
            } else {
                60_000L
            }
        }
    }
}