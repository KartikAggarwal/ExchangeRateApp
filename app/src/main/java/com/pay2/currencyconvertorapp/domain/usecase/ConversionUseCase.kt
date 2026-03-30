package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.data.repository.CurrencyRateRepositoryImpl
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import java.io.IOException
import javax.inject.Inject

/**
 * ConversionUseCase class that communicates with repository
 */
class ConversionUseCase @Inject constructor(
    private val repository: CurrencyRateRepositoryImpl,
    private val networkChecker: NetworkChecker
) {

    /**
     * Method to fetch the latest rate list from api/db
     * 1. if internet is connect it call getLatestRates() in repo that fetches data from api or db
     * 2. if internet is NOT connect it call getCachedRates() in repo that fetches data from db
     *    if not data in DB and no internet in that case it throws exception
     */
    suspend fun getLatestRates(baseCurrency: String, amount: Double): List<ConversionResponse> {
       return if (networkChecker.isConnected()) {
            val response: Map<String, Double> =
                repository.getLatestRates("709837cd084b4eaf94e61d34cf88b1e6")
            modifyMapData(baseCurrency, amount, response)
       } else {
            val response: Map<String, Double> = repository.getCachedRates()
            if (response.isNotEmpty()) {
                modifyMapData(baseCurrency, amount, response)
            } else {
                throw IOException("No internet connection")
            }
       }
    }


    /**
     * Method to update each currency's rate as per the base currency select and amount
     * entered by use and convert the MAP into the list of ConversionResponse
     */
    private fun modifyMapData(
        baseCurrency: String,
        amount: Double,
        response: Map<String, Double>
    ): List<ConversionResponse> {
        val updateMap: Map<String, Double>

        if (baseCurrency == "USD") {
            updateMap = response.mapValues { it.value * amount }
        } else {
            val baseRate = response[baseCurrency] ?: return emptyList()
            updateMap = response.mapValues { (it.value / baseRate) * amount }
        }

        val list: List<ConversionResponse> = updateMap.map { (currency, rate) ->
            ConversionResponse(currency, rate)
        }

        return list
    }

    /**
     * Method to fetch the latest currency list from api/db
     * 1. if internet is connect it call getLatestCurrencyList() in repo that fetches data from api or db
     * 2. if internet is NOT connect it call getCachedCurrency() in repo that fetches data from db
     *    if not data in DB and no internet in that case it throws exception
     */
    suspend fun getLatestCurrencyList(): List<String> {
        return if (networkChecker.isConnected()) {
            repository.getLatestCurrencyList("709837cd084b4eaf94e61d34cf88b1e6")
        } else {
            val response: List<String> = repository.getCachedCurrency()
            response.ifEmpty {
                throw IOException("No internet connection")
            }
        }
    }
}