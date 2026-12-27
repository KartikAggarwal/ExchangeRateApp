package com.pay2.currencyconvertorapp.domain.usecase

import com.pay2.currencyconvertorapp.domain.CurrencyRateRepo
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class RefreshRatesUseCase @Inject constructor(
    private val repository: CurrencyRateRepo
) {
    suspend operator fun invoke(): Result<Unit> {
        return try {
            repository.refreshRates()
            validateAvailableRates()
        } catch (e: CancellationException) {
            throw e

        } catch (e: Exception) {
            if (repository.getRates().isNotEmpty()) {
                Result.success(Unit)
            } else {
                Result.failure(e)
            }
        }
    }

    private suspend fun validateAvailableRates(): Result<Unit> {
        return if (repository.getRates().isNotEmpty()) {
            Result.success(Unit)
        } else {
            Result.failure(
                IllegalStateException(
                    "Exchange rates unavailable"
                )
            )
        }
    }

    suspend fun getNextRefreshDelay(): Long {
        return repository.getNextRefreshDelay()
    }
}