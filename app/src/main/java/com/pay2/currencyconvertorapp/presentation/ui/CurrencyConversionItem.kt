package com.pay2.currencyconvertorapp.presentation.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalLocale

@Composable
fun CurrencyConversionItem(
    currencyCode: String,
    amount: Double?
) {
    val locale = LocalLocale.current.platformLocale

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = currencyCode,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = if (amount != null) {
                String.format(locale, "%,.2f", amount)
            } else {
                "—"
            },
            style = MaterialTheme.typography.titleMedium
        )
    }
}