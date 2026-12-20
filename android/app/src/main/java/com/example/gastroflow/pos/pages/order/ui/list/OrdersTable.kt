package com.example.gastroflow.pos.pages.order.ui.list

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
    window: OrderWindow?, filter: OrderFilter, onSort: (OrderColumn) -> Unit, onMore: (Int) -> Unit,
    onAction: (OrderAction) -> Unit, onDetails: (Order) -> Unit, modifier: Modifier,
) {
    val colors = Theme.color
    val history = filter.history
    val gap = if (history) 28.dp else 12.dp
    val list = rememberLazyListState()
    val rows = window?.rows.orEmpty()
    val nearEnd by remember(list, rows.size) {
        derivedStateOf { (list.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1) >= rows.size - 5 }
    }
    LaunchedEffect(nearEnd, rows.size, window?.hasMore) {
        if (nearEnd && window?.hasMore == true) onMore(rows.size)
    }
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(colors.backgroundPrimary)) {
        Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Heading("Заказ", Modifier.width(92.dp))
            SortHeading(if (history) "Закрыт" else "Создан", OrderColumn.Time, filter.sort, onSort,
                Modifier.width(100.dp))
            SortHeading("Тип заказа", OrderColumn.Type, filter.sort, onSort, Modifier.weight(1.2f))
            if (history) SortHeading("Сотрудник", OrderColumn.Employee, filter.sort, onSort, Modifier.weight(1.1f))
            else SortHeading("Выполнение", OrderColumn.Status, filter.sort, onSort, Modifier.weight(1.1f))
            SortHeading("Оплата", OrderColumn.Payment, filter.sort, onSort, Modifier.weight(1f))
            if (history) SortHeading("Статус", OrderColumn.Status, filter.sort, onSort, Modifier.weight(.9f))
            SortHeading("Сумма", OrderColumn.Amount, filter.sort, onSort, Modifier.width(113.dp))
            if (!history) Box(Modifier.width(172.dp), contentAlignment = Alignment.Center) { Heading("Действие") }
            Spacer(Modifier.width(48.dp + gap))
        }
        Box(Modifier.fillMaxSize()) {
            if (window == null) CircularProgressIndicator(Modifier.align(Alignment.Center), color = colors.graphicPrimary)
            else if (rows.isEmpty()) Text("Заказов не найдено", Modifier.align(Alignment.Center),
                color = colors.fontDisabled, style = Theme.typography.labelMedium)
            LazyColumn(Modifier.fillMaxSize(), state = list) {
                items(rows, key = { it.number }) { order ->
                    HorizontalDivider(color = colors.graphicDisabled)
                    Row(Modifier.fillMaxWidth().heightIn(min = 60.dp)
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
                                val paymentColor = when (order.paymentStatus) {
                                    PaymentStatus.Unpaid -> colors.fontAccent
                                    PaymentStatus.Partial -> colors.fontWarning
                                    PaymentStatus.Paid -> colors.fontPositive
                                }
                                Cell(order.paymentStatus.label, color = paymentColor)
                                if (order.paymentStatus == PaymentStatus.Paid) {
                                    Icon(painterResource(R.drawable.ic_check), null, tint = colors.fontPositive)
                                }
                            }
                        }
                        Box(Modifier.width(113.dp), contentAlignment = Alignment.CenterEnd) {
                            Text(order.amount, style = Theme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (order.status == OrderStatus.Refund) colors.fontAccent else colors.fontTertiary)
                        }
                        if (!history) Action(order, onAction)
                        Spacer(Modifier.width(gap))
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
private fun SortHeading(
    title: String, column: OrderColumn, sort: OrderSort?, onSort: (OrderColumn) -> Unit, modifier: Modifier,
) {
    Row(modifier.heightIn(min = 48.dp).clickable(
        interactionSource = remember { MutableInteractionSource() }, indication = null,
    ) { onSort(column) }, verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (column == OrderColumn.Amount) Arrangement.End else Arrangement.Start) {
        Heading(title, Modifier.weight(1f, fill = false))
        if (sort?.column == column) {
            val descending = sort.direction == Direction.Descending
            Icon(painterResource(R.drawable.ic_down_small_fill),
                if (descending) "По убыванию" else "По возрастанию",
                Modifier.size(22.dp).rotate(if (descending) 0f else 180f), tint = Theme.color.iconPrimary)
        }
    }
}

@Composable
private fun Heading(label: String, modifier: Modifier = Modifier) {
    Text(label, modifier, style = Theme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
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
                val payment = if (order.status.historical) order.payment?.label ?: "Без оплаты"
                    else order.paymentStatus.label
                Cell("${order.status.label} · $payment")
                for (guest in order.guests.filter { it.count > 0 }) {
                    Text("Гость ${guest.number}", style = Theme.typography.labelSmall.copy(fontSize = 14.sp),
                        color = Theme.color.fontDisabled)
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
