
package com.pay2.currencyconvertorapp.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit Api Service
 */
interface CurrencyRateApiService {
    @GET("latest.json")
    suspend fun getLatestRates(
        @Query("app_id") appId: String
    ): ConversionRatesResponse

    @GET("currencies.json")
    suspend fun getCurrencies(
        @Query("app_id") appId: String
    ): Map<String, String>
}
