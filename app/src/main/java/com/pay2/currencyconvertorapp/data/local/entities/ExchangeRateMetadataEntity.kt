package com.pay2.currencyconvertorapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "exchange_rate_metadata")
data class ExchangeRateMetadataEntity(
    @PrimaryKey val id: Int = 1,
    val baseCurrency: String = "USD",
    val lastSuccessfulFetchAt: Long? = null,
    //val lastFetchAttemptAt: Long? = null
)