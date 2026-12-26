package com.pay2.currencyconvertorapp.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import kotlinx.coroutines.flow.Flow

/**
 * Dao interface
 */
@Dao
interface ExchangeRateDao {

    @Query("SELECT * FROM exchange_rates ORDER BY currencyCode ASC")
    fun observeRates(): Flow<List<ExchangeRateEntity>>

    @Query("SELECT * FROM exchange_rates")
    suspend fun getRates(): List<ExchangeRateEntity>

    @Upsert
    suspend fun upsertRates(
        rates: List<ExchangeRateEntity>
    )

    @Query("DELETE FROM exchange_rates")
    suspend fun deleteAllRates()

    @Query("DELETE FROM exchange_rates WHERE currencyCode IN (:currencyCodes)")
    suspend fun deleteRates(
        currencyCodes: List<String>
    )
}