package com.pay2.currencyconvertorapp.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Application Database class
 */
@Database(entities = [CurrencyRateEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun currencyRateDao(): CurrencyRateDao
}