package com.pay2.currencyconvertorapp.core.networkchecker

/**
 * NetworkChecker interface with isConnected()
 */
interface NetworkChecker {
    fun isNetworkAvailable(): Boolean
}