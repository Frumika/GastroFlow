package com.example.gastroflow.pos.pages.order.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.details.ActiveOrderDetailsScreen
import com.example.gastroflow.pos.pages.order.ui.editor.OrderEditorScreen
import com.example.gastroflow.pos.pages.order.ui.active.ActiveOrdersScreen
import com.example.gastroflow.pos.pages.order.ui.payment.PaymentScreen
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier
import com.example.gastroflow.pos.shared.ui.notifier.NoticeType
import com.example.gastroflow.pos.widgets.orderlist.ui.rememberOrderListState

@Composable
fun OrderRoute(viewModel: OrderViewModel, employee: String) {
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
        } else OrderEditorScreen(state, viewModel::handle)
    } else {
        val list = rememberOrderListState(history = false, load = viewModel::list)
        val listState = rememberSaveableStateHolder()
        // При смене статуса заказ может выйти за пределы текущей выборки.
        val detail = state.details?.let { number ->
            key(number) {
                val source = remember { viewModel.observeDetails(number) }
                source.collectAsStateWithLifecycle(list.window?.rows?.find { it.number == number }).value
            }
        }
        val payment = state.paymentOrder?.let { number ->
            if (detail?.number == number) detail else key(number) {
                val paymentSource = remember { viewModel.observeDetails(number) }
                paymentSource.collectAsStateWithLifecycle(list.window?.rows?.find { it.number == number }).value
            }
        }
        val close = { viewModel.handle(OrderAction.CloseDetails) }
        LaunchedEffect(detail?.status) {
            if (detail != null && detail.status.historical) close()
        }
        BackHandler(enabled = detail != null, onBack = close)
        when {
            payment != null -> PaymentScreen(payment, state.payByGuest, state.paying, viewModel::handle)
            detail == null || detail.status.historical -> listState.SaveableStateProvider("orders") {
                ActiveOrdersScreen(list,
                    onCreate = { viewModel.handle(OrderAction.Create(employee)) },
                    onAction = viewModel::handle)
            }
            else -> ActiveOrderDetailsScreen(detail, viewModel::handle)
        }
    }
}
