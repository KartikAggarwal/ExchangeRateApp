package com.pay2.currencyconvertorapp.presentation.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pay2.currencyconvertorapp.presentation.CurrencyUiState

@Composable
fun CurrencyContent(
    state: CurrencyUiState.Success,
    onAmountChanged: (String) -> Unit,
    onCurrencySelected: (String) -> Unit
) {

    val conversionMap = remember(state.conversions) {
        state.conversions.associateBy {
            it.currencyCode
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Top
        ) {

            OutlinedTextField(
                value = state.amount,
                onValueChange = onAmountChanged,
                label = {
                    Text("Amount")
                },
                isError = state.amountError != null,
                supportingText = state.amountError?.let { error ->
                    {
                        Text(text = error)
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.weight(2f)
            )

            CurrencyDropdown(
                currencies = state.currencies,
                selectedCurrency = state.selectedCurrency,
                onCurrencySelected = onCurrencySelected,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Converted amounts",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            items(
                items = state.currencies,
                key = { it.currencyCode }
            ) {conversions  ->
                CurrencyConversionItem(
                    currencyCode = conversions.currencyCode,
                    amount = conversionMap[
                        conversions.currencyCode
                    ]?.amount
                )

                HorizontalDivider()
            }
        }
    }
}