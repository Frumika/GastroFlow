package com.example.gastroflow.pos.pages.history.model

import android.util.Log
import androidx.lifecycle.ViewModel
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*

internal data class HistoryUiState(val details: Int? = null, val failed: Boolean = false)

class HistoryViewModel(private val orders: OrderRepository) : ViewModel() {
    private val state = MutableStateFlow(HistoryUiState())
    internal val uiState = state.asStateFlow()

    internal val employees = orders.employees.handleFailure()

    internal fun list(filter: OrderFilter, limit: StateFlow<Int>) = orders.list(filter, limit).handleFailure()

    internal fun observeDetails(number: Int) = orders.observe(number).handleFailure()

    internal fun showDetails(number: Int) {
        state.value = HistoryUiState(details = number)
    }

    internal fun reset() {
        state.value = HistoryUiState()
    }

    private fun <T> Flow<T>.handleFailure() = catch { error ->
        if (error is CancellationException) throw error
        Log.e("History", "Cannot load order history", error)
        state.value = HistoryUiState(failed = true)
    }
}
