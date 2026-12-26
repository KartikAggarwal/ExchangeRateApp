/*
package com.pay2.currencyconvertorapp.presentation.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pay2.currencyconvertorapp.presentation.viewmodel.ConversionViewModel
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged


*/
/**
 * Composable function to draw search card layout and Converted amount list.
 *//*

@Composable
fun CurrencyConverterScreen(
    modifier: Modifier = Modifier,
    conversionViewModel: ConversionViewModel
) {

    val conversions by conversionViewModel.convertedRates.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        SearchCard(conversionViewModel)

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            elevation = CardDefaults.cardElevation(4.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth()
            ) {
                Text(text = "Converted Amounts:", style = MaterialTheme.typography.titleMedium)

                LazyColumn(modifier = Modifier.padding(top = 10.dp)) {
                    items(conversions) { conversion ->
                        Text(
                            text = "${conversion.currency}: ${conversion.rate}",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(10.dp)
                        )
                        Divider()
                    }
                }
            }
        }
    }
}


*/
/**
 * Composable function to draw card with search field and dropdown
 *//*

@Composable
fun SearchCard(conversionViewModel: ConversionViewModel) {
    var amount by remember { mutableStateOf("") }
    var selectedCurrency by remember { mutableStateOf("") }
    val currencies by conversionViewModel.currencyList.collectAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = { amount = it },
                label = { Text("Enter Amount") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            LaunchedEffect(Unit) {
                snapshotFlow { amount }
                    .debounce(1000)
                    .distinctUntilChanged()
                    .collect {
                        if (amount.isNotEmpty() && selectedCurrency.isNotEmpty()) {
                            conversionViewModel.convert(selectedCurrency, amount.toDouble())
                        }
                    }
            }
            CurrencyDropdown(
                conversionViewModel,
                currencies = currencies,
                selectedCurrency = selectedCurrency,
                onCurrencySelected = {
                    selectedCurrency = it
                    if (amount.isNotEmpty() && selectedCurrency.isNotEmpty()) {
                        conversionViewModel.convert(selectedCurrency, amount.toDouble())
                    }
                }
            )

        }

    }
}


*/
/**
 * composable function to draw currency dropdown
 *//*

@Composable
fun CurrencyDropdown(
    conversionViewModel: ConversionViewModel,
    currencies: List<String>,
    selectedCurrency: String,
    onCurrencySelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Box(Modifier.fillMaxWidth(0.45f), contentAlignment = Alignment.CenterEnd) {
            OutlinedTextField(
                value = selectedCurrency,
                onValueChange = {},
                label = { Text("Currency") },
                readOnly = true,
                trailingIcon = {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = true }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                currencies.forEach { currency ->
                    DropdownMenuItem(
                        text = { Text(currency) },
                        onClick = {
                            onCurrencySelected(currency)
                            expanded = false
                        }
                    )
                }
            }

            LaunchedEffect(Unit) {
                conversionViewModel.loadCurrencyDropDown()
            }

            Box(
                Modifier
                    .matchParentSize()
                    .clickable { expanded = true })
        }
    }
}
*/
