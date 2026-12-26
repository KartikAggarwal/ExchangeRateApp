package com.pay2.currencyconvertorapp.presentation.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import androidx.compose.ui.platform.LocalLocale

@Composable
fun CurrencyConversionItem(
    conversion: ConversionResponse
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = conversion.currencyCode,
                style = MaterialTheme.typography.titleMedium
            )

            /*Text(
                text = conversion.currencyName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )*/
        }

        Text(
            text = String.format(
                LocalLocale.current.platformLocale,
                "%,.2f",
                conversion.rate
            ),
            style = MaterialTheme.typography.titleMedium
        )
    }
}