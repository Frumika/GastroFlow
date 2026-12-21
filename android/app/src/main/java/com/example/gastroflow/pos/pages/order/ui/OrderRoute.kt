package com.example.gastroflow.pos.pages.order.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import com.example.gastroflow.pos.entities.order.model.OrderWindow
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.details.ActiveOrderDetailsScreen
import com.example.gastroflow.pos.pages.order.ui.details.HistoryOrderDetailsScreen
import com.example.gastroflow.pos.pages.order.ui.list.OrdersScreen
import com.example.gastroflow.pos.pages.order.ui.payment.PaymentScreen
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier
import com.example.gastroflow.pos.shared.ui.notifier.NoticeType
import kotlinx.coroutines.flow.MutableStateFlow

private const val BATCH_SIZE = 24

@Composable
fun OrderRoute(viewModel: OrderViewModel, employee: String, history: Boolean) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val notifier = LocalNotifier.current
    LaunchedEffect(state.balanceWarning) {
        if (state.balanceWarning) {
            notifier.show("Сумма заказа не может быть меньше уже внесённой оплаты", NoticeType.Warning)
            viewModel.handle(OrderAction.ClearBalanceWarning)
        }
    }
    BackHandler(enabled = state.editing != null) { viewModel.resetSessionUi() }
    LaunchedEffect(state.paymentNotice) {
        state.paymentNotice?.let {
            notifier.show(it)
            viewModel.handle(OrderAction.ClearPaymentNotice)
        }
    }
    if (state.loading || state.error != null || state.editing != null) {
        if (state.paymentOrder != null && state.paymentOrder == state.editing && state.error == null) {
            PaymentScreen(state.order, state.payByGuest, state.paying, viewModel::handle)
        } else OrderScreen(state, viewModel::handle)
    } else key(history) {
        var filter by rememberSaveable { mutableStateOf(OrderFilter(history)) }
        val employees = if (history) viewModel.employees.collectAsStateWithLifecycle(emptyList()).value
            else emptyList()
        var requested by rememberSaveable(filter) { mutableIntStateOf(BATCH_SIZE) }
        val limit = remember(filter) { MutableStateFlow(requested) }
        val source = remember(filter) { viewModel.list(filter, limit) }
        val window by key(filter) { source.collectAsStateWithLifecycle<OrderWindow?>(null) }
        val listState = rememberSaveableStateHolder()
        // При смене статуса заказ может выйти за пределы текущей выборки.
        val detail = state.details?.let { number ->
            key(number) {
                val source = remember { viewModel.observeDetails(number) }
                source.collectAsStateWithLifecycle(window?.rows?.find { it.number == number }).value
            }
        }
        val payment = state.paymentOrder?.let { number ->
            if (detail?.number == number) detail else key(number) {
                val paymentSource = remember { viewModel.observeDetails(number) }
                paymentSource.collectAsStateWithLifecycle(window?.rows?.find { it.number == number }).value
            }
        }
        val close = { viewModel.handle(OrderAction.CloseDetails) }
        LaunchedEffect(detail?.status, history) {
            if (detail != null && detail.status.historical != history) close()
        }
        BackHandler(enabled = detail != null, onBack = close)
        when {
            payment != null -> PaymentScreen(payment, state.payByGuest, state.paying, viewModel::handle)
            detail == null || detail.status.historical != history -> listState.SaveableStateProvider("orders") {
                OrdersScreen(window, filter, employees,
                    onFilter = { filter = it },
                    onMore = { if (limit.compareAndSet(it, it + BATCH_SIZE)) requested = it + BATCH_SIZE },
                    onCreate = { viewModel.handle(OrderAction.Create(employee)) },
                    onAction = viewModel::handle)
            }
            history -> HistoryOrderDetailsScreen(detail, close)
            else -> ActiveOrderDetailsScreen(detail, viewModel::handle)
        }
    }
}
