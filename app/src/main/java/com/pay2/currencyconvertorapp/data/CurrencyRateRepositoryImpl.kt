package com.pay2.currencyconvertorapp.data

import com.pay2.currencyconvertorapp.core.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.data.local.LocalDataRepoImpl
import com.pay2.currencyconvertorapp.data.local.entities.toDomain
import com.pay2.currencyconvertorapp.data.remote.RemoteRepoImpl
import com.pay2.currencyconvertorapp.data.remote.toEntities
import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.Dispatcher
import java.io.IOException
import javax.inject.Inject

/**
 * Repository class for api calling and DB calls
 */
class CurrencyRateRepositoryImpl @Inject constructor(
    private val remoteRepo: RemoteRepoImpl,
    private val localRepo: LocalDataRepoImpl,
    private val networkChecker: NetworkChecker
) : CurrencyRateRepo {
    companion object {
        private const val CACHE_DURATION = 30 * 60 * 1000L
    }

    override fun observeRates(): Flow<List<ConversionResponse>> {
        return localRepo.observeRates()
            .map { rates ->
                rates.map { it.toDomain() }
            }.flowOn(Dispatchers.IO)
    }

    override suspend fun getRates(): List<ConversionResponse> {
        return withContext(Dispatchers.IO) {
            localRepo.getRates()
                .map { it.toDomain() }
        }
    }

    override suspend fun refreshRates() {
        withContext(Dispatchers.IO) {
            val metadata = localRepo.getMetadata()
            val currentTime = System.currentTimeMillis()

            val lastSuccessfulFetchAt = metadata?.lastSuccessfulFetchAt ?: 0L

            if (!networkChecker.isNetworkAvailable()) {
                throw IOException("No internet connection")
            }

            if (currentTime - lastSuccessfulFetchAt > CACHE_DURATION) {
                //localRepo.updateFetchAttempt(currentTime)
                val response = remoteRepo.getExchangeRates()
                //val currencyNames = remoteRepo.getCurrencies()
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
}