package com.example.gastroflow.pos.pages.order.ui.details

import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderStatus
import com.example.gastroflow.pos.entities.order.model.nextStatus
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.list.label
import com.example.gastroflow.pos.pages.order.ui.list.paymentColor
import com.example.gastroflow.pos.pages.order.ui.list.statusColor
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier

@Composable
internal fun ActiveOrderDetailsScreen(order: Order, onAction: (OrderAction) -> Unit) {
    OrderDetailsLayout(
        order, "К заказам", onBack = { onAction(OrderAction.CloseDetails) },
        onEdit = if (order.canEdit) ({ onAction(OrderAction.Resume(order)) }) else null,
    ) {
        OrderInfo(order) {
            InfoRow("Выполнение", order.status.label, statusColor(order.status), dot = true)
            InfoRow("Оплата", order.paymentStatus.label, paymentColor(order.paymentStatus))
            InfoRow("Создан", orderTime(order.createdAt))
        }
        if (order.canEdit) PaymentCard(order, onAction)
        else DetailsCard { FulfillmentButton(order, onAction, Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun FulfillmentButton(order: Order, onAction: (OrderAction) -> Unit, modifier: Modifier) {
    val label = when (order.status) {
        OrderStatus.Open, OrderStatus.Placed -> "На кухню"
        OrderStatus.Cooking -> if (order.kitchenChanges) "На кухню" else "Готов"
        OrderStatus.Ready -> "Выдать"
        OrderStatus.Issued -> "Выдан"
        else -> return
    }
    AppButton(label, { onAction(OrderAction.Advance(order)) },
        modifier.heightIn(min = 56.dp), enabled = order.nextStatus != null,
        type = ButtonType.Secondary, size = ComponentSize.Small)
}

@Composable
private fun PaymentCard(order: Order, onAction: (OrderAction) -> Unit) {
    val notifier = LocalNotifier.current
    val colors = Theme.color
    DetailsCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("К оплате", Modifier.weight(1f), style = Theme.typography.labelLarge, color = colors.fontTertiary)
            Text(order.balance?.money() ?: "—", color = colors.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold))
        }
        HorizontalDivider(Modifier.padding(vertical = 18.dp), color = colors.graphicDisabled)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FulfillmentButton(order, onAction, Modifier.weight(.45f))
            AppButton("Оплатить", { onAction(OrderAction.OpenPayment(order.number)) },
                Modifier.weight(.55f).heightIn(min = 56.dp), size = ComponentSize.Small)
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("Отменить заказ", { onAction(OrderAction.CancelOrder) },
                Modifier.weight(.45f).heightIn(min = 54.dp), type = ButtonType.Accent, size = ComponentSize.Small)
            AppButton("Разделить счёт", { notifier.show("Разделение счёта пока в разработке") },
                Modifier.weight(.55f).heightIn(min = 54.dp), enabled = order.canSplit,
                type = ButtonType.Neutral, size = ComponentSize.Small)
        }
    }
}
