package com.pay2.currencyconvertorapp.data.remote

interface RemoteRepo {
    suspend fun getExchangeRates(): ConversionRatesResponse
}