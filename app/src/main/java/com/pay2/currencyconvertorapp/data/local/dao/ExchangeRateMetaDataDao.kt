package com.pay2.currencyconvertorapp.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateMetadataEntity


@Dao
interface ExchangeRateMetaDataDao {
    @Query(" SELECT * FROM exchange_rate_metadata")
    suspend fun getMetadata(): ExchangeRateMetadataEntity?

    @Upsert
    suspend fun upsertMetadata(
        metadata: ExchangeRateMetadataEntity
    )
}