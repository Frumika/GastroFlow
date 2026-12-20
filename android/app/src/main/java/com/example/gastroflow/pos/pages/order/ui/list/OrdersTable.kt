package com.example.gastroflow.pos.pages.order.ui.list

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.PAGE_SIZE
import com.example.gastroflow.pos.pages.order.model.localTime
import com.example.gastroflow.pos.pages.order.ui.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier
import java.time.format.DateTimeFormatter

private val timeFormat = DateTimeFormatter.ofPattern("HH:mm")

@Composable
internal fun OrdersTable(
    rows: List<Order>, history: Boolean, descending: Boolean, onSort: () -> Unit,
    onAction: (OrderAction) -> Unit, onDetails: (Order) -> Unit, modifier: Modifier,
) {
    val colors = Theme.color
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(colors.backgroundPrimary)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Heading("Заказ", Modifier.width(92.dp))
            Row(Modifier.width(100.dp).heightIn(min = 46.dp).clickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onSort),
                verticalAlignment = Alignment.CenterVertically) {
                Heading(if (history) "Закрыт" else "Создан")
                Icon(painterResource(R.drawable.ic_down_small_fill),
                    if (descending) "Сначала новые" else "Сначала старые",
                    Modifier.rotate(if (descending) 0f else 180f), tint = colors.iconPrimary)
            }
            Heading("Тип заказа", Modifier.weight(1.2f))
            Heading(if (history) "Сотрудник" else "Выполнение", Modifier.weight(1.1f))
            Heading("Оплата", Modifier.weight(1f))
            if (history) Heading("Статус", Modifier.weight(.9f))
            Box(Modifier.width(113.dp), contentAlignment = Alignment.CenterEnd) { Heading("Сумма") }
            if (!history) Box(Modifier.width(172.dp), contentAlignment = Alignment.Center) { Heading("Действие") }
            Spacer(Modifier.width(60.dp))
        }
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val height = (maxHeight / PAGE_SIZE).coerceIn(58.dp, 72.dp)
            if (rows.isEmpty()) Text("Заказов не найдено", Modifier.align(Alignment.Center),
                color = colors.fontDisabled, style = Theme.typography.labelMedium)
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                for (order in rows) key(order.number) {
                    HorizontalDivider(color = colors.graphicDisabled)
                    Row(Modifier.fillMaxWidth().heightIn(min = height - 1.dp)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Cell("№ ${order.number}", Modifier.width(92.dp), colors.fontSecondary)
                        Cell(order.localTime().format(timeFormat), Modifier.width(100.dp))
                        Cell(order.location, Modifier.weight(1.2f))
                        if (history) {
                            Cell(order.employee.ifBlank { "—" }, Modifier.weight(1.1f))
                            Cell(order.payment?.label ?: "Без оплаты", Modifier.weight(1f), colors.fontDisabled)
                            Cell(order.status.label, Modifier.weight(.9f), statusColor(order.status))
                        } else {
                            Row(Modifier.weight(1.1f), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).background(statusColor(order.status), CircleShape))
                                Spacer(Modifier.width(8.dp))
                                Cell(order.status.label)
                            }
                            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                if (order.payment == null) Cell("Не оплачен", color = colors.fontWarning)
                                else {
                                    Cell("Оплачен", color = colors.fontPositive)
                                    Icon(painterResource(R.drawable.ic_check), null, tint = colors.fontPositive)
                                }
                            }
                        }
                        Box(Modifier.width(113.dp), contentAlignment = Alignment.CenterEnd) {
                            Text(order.amount, style = Theme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (order.status == OrderStatus.Refund) colors.fontAccent else colors.fontTertiary)
                        }
                        if (!history) Action(order, onAction)
                        Spacer(Modifier.width(12.dp))
                        AppButton(text = null, onClick = { onDetails(order) }, icon = painterResource(R.drawable.ic_chevron_right),
                            iconDescription = "Состав заказа № ${order.number}",
                            size = ComponentSize.Small, type = ButtonType.Neutral)
                    }
                }
            }
        }
    }
}

@Composable
private fun Heading(label: String, modifier: Modifier = Modifier) {
    Text(label, modifier, style = Theme.typography.labelSmall.copy(fontSize = 14.sp),
        color = Theme.color.fontDisabled)
}

@Composable
private fun Cell(label: String, modifier: Modifier = Modifier, color: Color = Theme.color.fontTertiary) {
    Text(label, modifier, style = Theme.typography.labelSmall, color = color)
}

@Composable
private fun statusColor(status: OrderStatus): Color = with(Theme.color) {
    when (status) {
        OrderStatus.Open, OrderStatus.Cooking, OrderStatus.Refund -> fontWarning
        OrderStatus.Placed -> fontSecondary
        OrderStatus.Ready, OrderStatus.Closed -> fontPositive
        OrderStatus.Cancelled -> fontAccent
        OrderStatus.Issued -> fontDisabled
    }
}

@Composable
private fun Action(order: Order, onAction: (OrderAction) -> Unit) {
    val notifier = LocalNotifier.current
    val (label, type) = when (order.status) {
        OrderStatus.Open -> "Продолжить" to ButtonType.Warning
        OrderStatus.Placed -> "На кухню" to ButtonType.Secondary
        OrderStatus.Cooking -> "Готов" to ButtonType.Positive
        OrderStatus.Ready -> "Выдать" to ButtonType.Secondary
        OrderStatus.Issued -> "Оплатить" to ButtonType.Secondary
        else -> return
    }
    AppButton(label, {
        when (order.status) {
            OrderStatus.Open -> onAction(OrderAction.Resume(order))
            OrderStatus.Issued -> notifier.show("Оплата пока в разработке")
            else -> onAction(OrderAction.Advance(order))
        }
    }, Modifier.width(172.dp).padding(start = 16.dp), size = ComponentSize.Small, type = type)
}

@Composable
internal fun OrderDetails(order: Order, dismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = Theme.color.backgroundPrimary,
        title = { Cell("Заказ № ${order.number} · ${order.location}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Cell("${order.status.label} · ${order.payment?.label ?: "Без оплаты"}")
                for (guest in order.guests.filter { it.count > 0 }) {
                    Heading("Гость ${guest.number}")
                    for (line in guest.lines) {
                        Row {
                            Cell("${line.name} × ${line.quantity}", Modifier.weight(1f))
                            Cell(line.total.money())
                        }
                    }
                }
                Cell("Итого · ${order.amount}")
            }
        },
        confirmButton = { AppButton("Закрыть", dismiss, size = ComponentSize.Small) },
    )
}
