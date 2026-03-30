
package com.pay2.currencyconvertorapp.data.api

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit Api Service
 */
interface CurrencyRateApiService {
    /**
     * Api service method to fetch latest exchange rates
     */
    @GET("latest.json")
    suspend fun getLatestRates(
        @Query("app_id") appId: String
    ): ConversionRatesResponse
}
