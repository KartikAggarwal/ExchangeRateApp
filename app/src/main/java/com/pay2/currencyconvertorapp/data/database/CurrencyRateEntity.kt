package com.pay2.currencyconvertorapp.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Database Entity class to hold/persist local data
 */
@Entity(tableName = "currency_rates")
data class CurrencyRateEntity(
    @PrimaryKey val currency: String,
    val rate: Double,
    val timestamp: Long
)