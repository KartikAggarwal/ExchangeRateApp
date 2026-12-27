package com.pay2.currencyconvertorapp.data.remote

import com.pay2.currencyconvertorapp.data.local.entities.ExchangeRateEntity
import com.squareup.moshi.Json

/**
 * Data class for currency exchange api response
 */
data class ConversionRatesResponse(
    @Json(name = "rates") val rates: Map<String, Double>,
    @Json(name = "base") val base: String
)

// Remote response -> Room entities
fun ConversionRatesResponse.toEntities(
): List<ExchangeRateEntity> {
    return rates.map { (code, rate) ->
        ExchangeRateEntity(
            currencyCode = code,
            rate = rate
        )
    }
}
