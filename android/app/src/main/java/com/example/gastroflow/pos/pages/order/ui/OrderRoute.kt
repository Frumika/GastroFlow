package com.example.gastroflow.pos.pages.order.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import com.example.gastroflow.pos.entities.order.model.OrderWindow
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.list.OrdersScreen
import kotlinx.coroutines.flow.MutableStateFlow

private const val BATCH_SIZE = 24

@Composable
fun OrderRoute(viewModel: OrderViewModel, employee: String, history: Boolean) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler(enabled = state.editing != null) { viewModel.resetSessionUi() }
    if (state.loading || state.error != null || state.editing != null) {
        OrderScreen(state, viewModel::handle)
    } else key(history) {
        var filter by rememberSaveable { mutableStateOf(OrderFilter(history)) }
        val employees = if (history) viewModel.employees.collectAsStateWithLifecycle(emptyList()).value
            else emptyList()
        val limit = remember(filter) { MutableStateFlow(BATCH_SIZE) }
        val source = remember(filter) { viewModel.list(filter, limit) }
        val window by key(filter) { source.collectAsStateWithLifecycle<OrderWindow?>(null) }
        OrdersScreen(window, filter, employees,
            onFilter = { filter = it },
            onMore = { limit.compareAndSet(it, it + BATCH_SIZE) },
            onCreate = { viewModel.handle(OrderAction.Create(employee)) },
            onAction = viewModel::handle)
    }
}
