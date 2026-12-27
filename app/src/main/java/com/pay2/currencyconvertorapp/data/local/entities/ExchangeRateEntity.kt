package com.pay2.currencyconvertorapp.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate

/**
 * Database Entity class to hold/persist local data
 */
@Entity(tableName = "exchange_rates")
data class ExchangeRateEntity(
    @PrimaryKey val currencyCode: String,
    val rate: Double
)

fun ExchangeRateEntity.toDomain(): ExchangeRate {
    return ExchangeRate(
        currencyCode = currencyCode,
        rate = rate
    )
}