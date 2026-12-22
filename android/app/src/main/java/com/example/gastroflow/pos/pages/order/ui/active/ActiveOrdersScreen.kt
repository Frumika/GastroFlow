package com.example.gastroflow.pos.pages.order.ui.active

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.entities.order.ui.label
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.widgets.orderlist.ui.*

@Composable
internal fun ActiveOrdersScreen(list: OrderListState, onCreate: () -> Unit, onAction: (OrderAction) -> Unit) {
    val filter = list.filter
    OrderListLayout(
        title = "Активные заказы",
        list = list,
        onDetails = { onAction(OrderAction.ShowDetails(it)) },
        headerAction = { AppButton("+  Новый заказ", onCreate) },
        rowAction = { Action(it, onAction) },
    ) {
        StatusFilter(filter, list.onFilter)
        TypeFilter(filter, list.onFilter)
        Filter("Статус оплаты", PaymentStatus.entries, filter.paymentStatus, { it.label }, Modifier.width(224.dp)) {
            list.onFilter(filter.copy(paymentStatus = it))
        }
        Spacer(Modifier.weight(1.4f))
    }
}

@Composable
private fun Action(order: Order, onAction: (OrderAction) -> Unit) {
    if (order.status == OrderStatus.Open && !order.canEdit) {
        Spacer(Modifier.width(172.dp))
        return
    }
    val (label, type) = when (order.status) {
        OrderStatus.Open -> "Продолжить" to ButtonType.Warning
        OrderStatus.Placed -> "На кухню" to ButtonType.Secondary
        OrderStatus.Cooking -> if (order.kitchenChanges) "На кухню" to ButtonType.Secondary
            else "Готов" to ButtonType.Positive
        OrderStatus.Ready -> "Выдать" to ButtonType.Secondary
        OrderStatus.Issued -> "Оплатить" to ButtonType.Secondary
        else -> return
    }
    AppButton(label, {
        when (order.status) {
            OrderStatus.Open -> onAction(OrderAction.Resume(order))
            OrderStatus.Issued -> onAction(OrderAction.OpenPayment(order.number))
            else -> onAction(OrderAction.Advance(order))
        }
    }, Modifier.width(172.dp).padding(start = 16.dp), size = ComponentSize.Small, type = type)
}
