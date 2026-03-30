package com.pay2.currencyconvertorapp.domain.networkchecker

/**
 * NetworkChecker interface with isConnected()
 */
interface NetworkChecker {
    fun isConnected(): Boolean
}