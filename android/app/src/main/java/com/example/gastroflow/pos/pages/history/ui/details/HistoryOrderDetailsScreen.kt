package com.example.gastroflow.pos.pages.history.ui.details

import androidx.compose.runtime.Composable
import com.example.gastroflow.pos.widgets.ordercontent.ui.*
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.ui.label
import com.example.gastroflow.pos.entities.order.ui.statusColor

@Composable
internal fun HistoryOrderDetailsScreen(order: Order, onBack: () -> Unit) {
    OrderDetailsLayout(order, "В историю", onBack) {
        OrderInfo(order) {
            InfoRow("Статус", order.status.label, statusColor(order.status), dot = true)
            InfoRow("Способ оплаты", order.payment?.label ?: "Без оплаты")
            InfoRow("Создан", orderTime(order.createdAt))
            order.closedAt?.let { InfoRow("Завершён", orderTime(it)) }
        }
    }
}
