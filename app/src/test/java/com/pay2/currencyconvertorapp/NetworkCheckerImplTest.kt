package com.pay2.currencyconvertorapp

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkChecker
import com.pay2.currencyconvertorapp.domain.networkchecker.NetworkCheckerImpl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.mockito.kotlin.any

class NetworkCheckerImplTest {

    private lateinit var context: Context
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var networkCapabilities: NetworkCapabilities
    private lateinit var checker: NetworkChecker

    @Before
    fun setup() {
        context = mock()
        connectivityManager = mock()
        networkCapabilities = mock()

        `when`(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivityManager)
        checker = NetworkCheckerImpl(context)
    }

    @Test
    fun isConnected_returns_true_when_network_is_available() {
        val mockNetwork = mock<Network>()
        val mockCapabilities = mock<NetworkCapabilities>()

        whenever(context.getSystemService(Context.CONNECTIVITY_SERVICE)).thenReturn(connectivityManager)
        whenever(connectivityManager.activeNetwork).thenReturn(mockNetwork)
        whenever(connectivityManager.getNetworkCapabilities(mockNetwork)).thenReturn(mockCapabilities)
        whenever(mockCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)).thenReturn(true)

        checker = NetworkCheckerImpl(context)

        val result = checker.isConnected()
        println("Network check result = $result")
        assertTrue(result)
    }

    @Test
    fun isConnected_returns_false_when_network_is_null() {
        `when`(connectivityManager.activeNetwork).thenReturn(null)

        val result = checker.isConnected()
        assertFalse(result)
    }

    @Test
    fun isConnected_returns_false_when_capabilities_are_null() {
        `when`(connectivityManager.activeNetwork).thenReturn(mock())
        `when`(connectivityManager.getNetworkCapabilities(any())).thenReturn(null)

        val result = checker.isConnected()
        assertFalse(result)
    }

    @Test
    fun isConnected_returns_false_when_no_internet_capability() {
        `when`(connectivityManager.activeNetwork).thenReturn(mock())
        `when`(connectivityManager.getNetworkCapabilities(any())).thenReturn(networkCapabilities)
        `when`(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)).thenReturn(false)

        val result = checker.isConnected()
        assertFalse(result)
    }
}