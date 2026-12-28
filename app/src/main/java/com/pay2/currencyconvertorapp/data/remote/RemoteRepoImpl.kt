package com.pay2.currencyconvertorapp.data.remote

import com.pay2.currencyconvertorapp.BuildConfig
import javax.inject.Inject

class RemoteRepoImpl @Inject constructor(private val apiService: CurrencyRateApiService) :
    RemoteRepo {
    override suspend fun getExchangeRates(): ConversionRatesResponse =
        apiService.getLatestRates(BuildConfig.API_KEY)

    override suspend fun getCurrencies(): Map<String, String> =
        apiService.getCurrencies(BuildConfig.API_KEY)
}