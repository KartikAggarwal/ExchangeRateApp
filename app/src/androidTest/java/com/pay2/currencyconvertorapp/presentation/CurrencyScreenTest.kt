package com.pay2.currencyconvertorapp.presentation

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.pay2.currencyconvertorapp.domain.model.ConvertedAmount
import com.pay2.currencyconvertorapp.domain.model.ExchangeRate
import com.pay2.currencyconvertorapp.presentation.ui.CurrencyScreen
import com.pay2.currencyconvertorapp.ui.theme.CurrencyConvertorAppTheme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class CurrencyScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val successState = CurrencyUiState.Success(
        amount = "1",
        selectedCurrency = "USD",
        currencies = listOf(
            ExchangeRate("USD", 1.0),
            ExchangeRate("INR", 80.0),
            ExchangeRate("EUR", 0.8)
        ),
        conversions = listOf(
            ConvertedAmount("USD", 1.0),
            ConvertedAmount("INR", 80.0),
            ConvertedAmount("EUR", 0.8)
        )
    )

    @Test
    fun loadingStateDisplaysProgressIndicator() {

        setScreen(CurrencyUiState.Loading)

        composeTestRule.onNode(
            SemanticsMatcher.keyIsDefined(
                SemanticsProperties.ProgressBarRangeInfo
            )
        ).assertIsDisplayed()
    }

    @Test
    fun successStateDisplaysConversionContent() {

        setScreen(successState)

        composeTestRule
            .onNodeWithText("Currency Converter")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Amount")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Currency")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Converted amounts")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("INR")
            .assertIsDisplayed()

        val formattedAmount = String.format(
            Locale.getDefault(),
            "%,.2f",
            80.0
        )

        composeTestRule
            .onNodeWithText(formattedAmount)
            .assertIsDisplayed()
    }

    @Test
    fun amountChangeInvokesCallback() {

        var receivedAmount = ""

        setScreen(
            uiState = successState,
            onAmountChanged = {
                receivedAmount = it
            }
        )

        composeTestRule
            .onNode(
                hasSetTextAction() and hasText("Amount")
            )
            .performTextReplacement("100")

        composeTestRule.runOnIdle {
            assertEquals("100", receivedAmount)
        }
    }

    @Test
    fun currencySelectionInvokesCallback() {

        // Arrange
        var selectedCurrency = ""

        setScreen(
            uiState = successState,
            onCurrencySelected = {
                selectedCurrency = it
            }
        )

        // Act
        composeTestRule
            .onNodeWithTag("currency_selector")
            .performClick()

        composeTestRule
            .onNodeWithTag("currency_option_INR")
            .assertIsDisplayed()
            .performClick()

        // Assert
        composeTestRule.runOnIdle {
            assertEquals("INR", selectedCurrency)
        }
    }

    @Test
    fun errorStateDisplaysMessageAndRetryInvokesCallback() {

        var retryClicked = false

        setScreen(
            uiState = CurrencyUiState.Error(
                message = "No internet connection"
            ),
            onRetry = {
                retryClicked = true
            }
        )

        composeTestRule
            .onNodeWithText("No internet connection")
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Retry")
            .assertIsDisplayed()
            .performClick()

        composeTestRule.runOnIdle {
            assertTrue(retryClicked)
        }
    }

    private fun setScreen(
        uiState: CurrencyUiState,
        onAmountChanged: (String) -> Unit = {},
        onCurrencySelected: (String) -> Unit = {},
        onRetry: () -> Unit = {}
    ) {
        composeTestRule.setContent {
            CurrencyConvertorAppTheme {
                CurrencyScreen(
                    uiState = uiState,
                    onAmountChanged = onAmountChanged,
                    onCurrencySelected = onCurrencySelected,
                    onRetry = onRetry
                )
            }
        }
    }
}