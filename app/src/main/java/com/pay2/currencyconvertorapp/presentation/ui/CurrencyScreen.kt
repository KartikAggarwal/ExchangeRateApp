package com.pay2.currencyconvertorapp.presentation.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.pay2.currencyconvertorapp.presentation.CurrencyUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(
    uiState: CurrencyUiState,
    onAmountChanged: (String) -> Unit,
    onCurrencySelected: (String) -> Unit,
    onRetry: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Currency Converter") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState) {
                CurrencyUiState.Loading -> {
                    LoadingScreen()
                }

                is CurrencyUiState.Success -> {
                    CurrencyContent(
                        state = uiState,
                        onAmountChanged = onAmountChanged,
                        onCurrencySelected = onCurrencySelected
                    )
                }

                is CurrencyUiState.Error -> {
                    ErrorScreen(
                        message = uiState.message,
                        onRetry = onRetry
                    )
                }
            }
        }
    }
}