package com.pay2.currencyconvertorapp.data.repository

import com.pay2.currencyconvertorapp.data.api.CurrencyRateApiService
import com.pay2.currencyconvertorapp.data.database.CurrencyRateDao
import com.pay2.currencyconvertorapp.data.database.CurrencyRateEntity
import javax.inject.Inject

/**
 * Repository class for api calling and DB calls
 */
class CurrencyRateRepositoryImpl @Inject constructor(
    private val apiService: CurrencyRateApiService,
    private val dao: CurrencyRateDao
) {
    private val duration = 30 * 60 * 1000L //Cache duration(30 mins)

    /**
     * method to check if local cache needs to be updated after 30mins.
     * if yes, calls the api and update the DB
     */
    private suspend fun updateCacheRates(appId: String) {
        val currentTimeStamp = System.currentTimeMillis()
        val lastUpdated = dao.getLastUpdated() ?: 0L

        if (currentTimeStamp - lastUpdated > duration) {
            val response = apiService.getLatestRates(appId)
            val entities = response.rates.map { (currency, rate) ->
                CurrencyRateEntity(currency, rate, currentTimeStamp)
            }

            val allCachedEntries = dao.getAllRates()
            updateLocal(allCachedEntries.toMutableList(), entities)
        }
    }

    //a, b, c -> Local
    //a, b -> Remote

    private suspend fun updateLocal(localEntries: MutableList<CurrencyRateEntity>, remoteEntries: List<CurrencyRateEntity>) {
        val updateList : ArrayList<CurrencyRateEntity> = ArrayList()

        for(remoteEntry in remoteEntries){
            if(localEntries.contains(remoteEntry)){
                localEntries.remove(remoteEntry)
            }
            updateList.add(remoteEntry)
        }
        dao.insertAll(updateList)
        dao.deleteRates(localEntries.toList())
    }

    /**
     * method to fetch latest rates.
     * 1. updateCacheRates() whether local cache needs to be updated.
     * 2. getCachedRates() returning latest exchange rates from DB
     */
    suspend fun getLatestRates(appId: String): Map<String, Double> {
        updateCacheRates(appId)
        return  getCachedRates()
    }

    /**
     * method to fetch latest rates from local cache(DB).
     */
    suspend fun getCachedRates(): Map<String, Double> {
        return  dao.getAllRates().associate { it.currency to it.rate }
    }

    /**
     * method to fetch latest currency list.
     * 1. updateCacheRates() whether local cache needs to be updated.
     * 2. getCachedCurrency() returning latest currency list from DB
     */
    suspend fun getLatestCurrencyList(appId: String): List<String> {
        updateCacheRates(appId)
        return getCachedCurrency()
    }


    /**
     * returning latest currency list from DB
     */
    suspend fun getCachedCurrency(): List<String> {
        return  dao.getCurrencyList() ?: emptyList()
    }
}


