package com.example.gastroflow.pos.pages.order.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import java.time.LocalDate
import com.example.gastroflow.pos.pages.order.model.localTime
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.list.OrdersScreen

@Composable
fun OrderRoute(viewModel: OrderViewModel, employee: String, history: Boolean) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var returnDate by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    val editing = state.orders.find { it.number == state.editing }
    LaunchedEffect(editing?.number) {
        if (editing != null) returnDate = editing.localTime().toLocalDate()
    }
    BackHandler(enabled = state.editing != null) { viewModel.resetSessionUi() }
    when {
        state.loading || state.error != null || state.editing != null ->
            OrderScreen(state.copy(order = editing ?: state.order,
                loading = state.loading || editing == null), viewModel::handle)
        else -> key(history) {
            OrdersScreen(state.orders, history,
                initialDate = if (history) LocalDate.now() else returnDate ?: LocalDate.now(),
                onCreate = { viewModel.handle(OrderAction.Create(employee)) },
                onAction = viewModel::handle)
        }
    }
}
