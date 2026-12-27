package com.pay2.currencyconvertorapp.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.pay2.currencyconvertorapp.data.local.dao.ExchangeRateDao
import com.pay2.currencyconvertorapp.data.local.dao.ExchangeRateMetaDataDao
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateMetadataEntity

/**
 * Application Database class
 */
@Database(entities = [ExchangeRateEntity::class, ExchangeRateMetadataEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun exchangeRateDao(): ExchangeRateDao
    abstract fun exchangeRateMetaDao(): ExchangeRateMetaDataDao
}