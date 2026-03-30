package com.pay2.currencyconvertorapp.presentation.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pay2.currencyconvertorapp.domain.model.ConversionResponse
import com.pay2.currencyconvertorapp.domain.usecase.ConversionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.IOException
import javax.inject.Inject

@HiltViewModel
class ConversionViewModel @Inject constructor(
    private val useCase: ConversionUseCase
) : ViewModel() {

    /**
     * StateFlow to update the latest exchange rate list on ui
     */
    private val _convertedRates = MutableStateFlow<List<ConversionResponse>>(emptyList())
    val convertedRates: StateFlow<List<ConversionResponse>> = _convertedRates


    /**
     * StateFlow to update the latest currency list on ui(dropdown)
     */
    private val _currencyList = MutableStateFlow<List<String>>(emptyList())
    val currencyList: StateFlow<List<String>> = _currencyList


    /**
     * Method that accepts the selected currency and amount from ui and fetches the update
     * rate list and updated the ui.
     */
    fun convert(base: String, amount: Double) {
        viewModelScope.launch {
            try {
                val result = useCase.getLatestRates(base, amount)
                _convertedRates.value = result
            } catch (e: IOException) {
                Log.e("Error", "No Internet...!!")
            } catch (e: Exception) {
                Log.e("Error", e.message.toString())
            }
        }
    }


    /**
     * Method that fetches the updated currency list and updated the ui(dropdown).
     */
    fun loadCurrencyDropDown() {
        viewModelScope.launch {
            try {
                val result = useCase.getLatestCurrencyList()
                _currencyList.value = result
            } catch (e: IOException) {
                Log.e("Error", "No Internet...!!")
            } catch (e: Exception) {
                Log.e("Error", e.message.toString())
            }
        }
    }
}