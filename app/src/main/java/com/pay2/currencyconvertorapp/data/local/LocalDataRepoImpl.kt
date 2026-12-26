package com.pay2.currencyconvertorapp.data.local

import androidx.room.withTransaction
import com.pay2.currencyconvertorapp.data.local.dao.ExchangeRateDao
import com.pay2.currencyconvertorapp.data.local.dao.ExchangeRateMetaDataDao
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateMetadataEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalDataRepoImpl @Inject constructor(
    private val appDatabase: AppDatabase,
    private val exchangeRateDao: ExchangeRateDao,
    private val metaDataDao: ExchangeRateMetaDataDao
) : LocalDataRepo {
    override fun observeRates(): Flow<List<ExchangeRateEntity>> = exchangeRateDao.observeRates()

    override suspend fun getRates(): List<ExchangeRateEntity> = exchangeRateDao.getRates()

    override suspend fun getMetadata(): ExchangeRateMetadataEntity? = metaDataDao.getMetadata()

    override suspend fun updateFetchAttempt(timestamp: Long) {
        appDatabase.withTransaction {
            val metadata = metaDataDao.getMetadata() ?: ExchangeRateMetadataEntity()
            metaDataDao.upsertMetadata(
                metadata.copy(
                    //lastFetchAttemptAt = timestamp
                )
            )
        }
    }

    override suspend fun syncRates(
        rates: List<ExchangeRateEntity>,
        fetchedAt: Long
    ) {
        require(rates.isNotEmpty())
        appDatabase.withTransaction {
            val localRates = exchangeRateDao.getRates()
            val localMap = localRates.associateBy {
                it.currencyCode
            }
            val remoteMap = rates.associateBy {
                it.currencyCode
            }
            val toDelete = (localMap.keys - remoteMap.keys).toList()
            val toUpsert = rates.filter { remote ->
                localMap[remote.currencyCode] != remote
            }
            if (toDelete.isNotEmpty()) {
                exchangeRateDao.deleteRates(toDelete)
            }
            if (toUpsert.isNotEmpty()) {
                exchangeRateDao.upsertRates(toUpsert)
            }
            val metadata = metaDataDao.getMetadata()
                ?: ExchangeRateMetadataEntity()
            metaDataDao.upsertMetadata(
                metadata.copy(
                    lastSuccessfulFetchAt = fetchedAt
                )
            )
        }
    }
}