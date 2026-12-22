package com.example.gastroflow.pos.pages.order.ui.active

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.entities.order.ui.label
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.OrderStepButton
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.widgets.orderlist.ui.*

@Composable
internal fun ActiveOrdersScreen(
    list: OrderListState,
    onCreate: () -> Unit,
    onAction: (OrderAction) -> Unit
) {
    val filter = list.filter
    OrderListLayout(
        title = "Активные заказы",
        list = list,
        onDetails = { onAction(OrderAction.ShowDetails(it)) },
        headerAction = { AppButton("+  Новый заказ", onCreate) },
        rowAction = { order ->
            order.workflow.primaryAction?.let { step ->
                OrderStepButton(
                    order,
                    step,
                    onAction,
                    Modifier
                        .width(172.dp)
                        .padding(start = 16.dp)
                )
            }
        },
    ) {
        TypeFilter(filter, list.onFilter)
        Filter(
            "Статус оплаты",
            PaymentStatus.entries,
            filter.paymentStatus,
            { it.label },
            Modifier.width(224.dp)
        ) {
            list.onFilter(filter.copy(paymentStatus = it))
        }
        StatusFilter(filter, list.onFilter)
        Spacer(Modifier.weight(1.4f))
    }
}
