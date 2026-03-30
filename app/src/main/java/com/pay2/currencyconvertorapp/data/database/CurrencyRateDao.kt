package com.pay2.currencyconvertorapp.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/**
 * Dao interface
 */
@Dao
interface CurrencyRateDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rates: ArrayList<CurrencyRateEntity>)

    @Delete
    suspend fun deleteRates(rates: List<CurrencyRateEntity>)

    @Query("SELECT * FROM currency_rates")
    suspend fun getAllRates(): List<CurrencyRateEntity>

    @Query("SELECT MAX(timestamp) FROM currency_rates")
    suspend fun getLastUpdated(): Long?

    @Query("SELECT currency FROM currency_rates")
    suspend fun getCurrencyList(): List<String>?
}