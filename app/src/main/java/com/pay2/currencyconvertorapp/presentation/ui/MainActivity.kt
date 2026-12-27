package com.pay2.currencyconvertorapp.presentation.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.pay2.currencyconvertorapp.presentation.viewmodel.ConversionViewModel
import com.pay2.currencyconvertorapp.ui.theme.CurrencyConvertorAppTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val conversionViewModel: ConversionViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        scheduleRateRefresh()
        setContent {
            CurrencyConvertorAppTheme {
                val uiState by conversionViewModel.uiState
                    .collectAsStateWithLifecycle()

                CurrencyScreen(
                    uiState = uiState,
                    onAmountChanged = conversionViewModel::onAmountChanged,
                    onCurrencySelected = conversionViewModel::onCurrencySelected,
                    onRetry = conversionViewModel::refreshRates
                )
            }
        }
    }

    private fun scheduleRateRefresh() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                conversionViewModel.scheduleRefresh()
            }
        }
    }
}
