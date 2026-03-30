
package com.pay2.currencyconvertorapp.data.api

import com.squareup.moshi.Json

/**
 * Data class for currency exchange api response
 */
data class ConversionRatesResponse(
    @Json(name = "timestamp") val timestamp: Long,
    @Json(name = "rates") val rates: Map<String, Double>,
    @Json(name = "base") val base: String
)
