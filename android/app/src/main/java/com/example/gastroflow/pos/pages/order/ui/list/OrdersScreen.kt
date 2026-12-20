package com.example.gastroflow.pos.pages.order.ui.list

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.*
import com.example.gastroflow.pos.pages.order.ui.OrderDropdown
import com.example.gastroflow.pos.pages.order.ui.OrderSearch
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import androidx.compose.ui.res.painterResource
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun OrdersScreen(
    orders: List<Order>,
    history: Boolean,
    onCreate: () -> Unit,
    onAction: (OrderAction) -> Unit,
    initialDate: LocalDate = LocalDate.now(),
) {
    var date by rememberSaveable { mutableStateOf(initialDate) }
    var status by rememberSaveable { mutableStateOf<OrderStatus?>(null) }
    var type by rememberSaveable { mutableStateOf<OrderType?>(null) }
    var employee by rememberSaveable { mutableStateOf<String?>(null) }
    var method by rememberSaveable { mutableStateOf<Payment?>(null) }
    var paid by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var query by rememberSaveable { mutableStateOf("") }
    var descending by rememberSaveable { mutableStateOf(true) }
    var detail by rememberSaveable { mutableStateOf<Int?>(null) }
    val filter = OrderFilter(history, date, status, type, employee, method, paid, query, descending)
    val rows = remember(orders, filter) { filter.apply(orders) }
    var requestedPage by rememberSaveable(filter) { mutableIntStateOf(0) }
    val last = (rows.size - 1).coerceAtLeast(0) / PAGE_SIZE
    val page = requestedPage.coerceIn(0, last)
    val first = page * PAGE_SIZE
    val end = minOf(first + PAGE_SIZE, rows.size)
    val colors = Theme.color
    orders.find { it.number == detail }?.let { OrderDetails(it) { detail = null } }
    BoxWithConstraints(Modifier.fillMaxSize().background(colors.backgroundSecondary)) {
        val width = (maxWidth - 56.dp).coerceAtLeast(970.dp)
        Column(
            Modifier.fillMaxSize().horizontalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 16.dp)
                .width(width),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(if (history) "История заказов" else "Активные заказы", Modifier.weight(1f),
                    color = colors.fontTertiary, style = Theme.typography.labelLarge.copy(fontSize = 30.sp))
                DateControl(date) { date = it }
                if (!history) AppButton("+  Новый заказ", onCreate)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Filter("Все статусы", OrderStatus.entries.filter { it.historical == history }, status,
                    { it.group }, Modifier.weight(1f)) { status = it }
                Filter("Тип заказа", OrderType.entries, type, { it.label }, Modifier.weight(.9f)) { type = it }
                if (history) {
                    Filter("Сотрудник", orders.filter { it.status.historical }.map { it.employee }
                        .distinct().sorted(), employee, { it }, Modifier.weight(1.1f)) { employee = it }
                    Filter("Способ оплаты", Payment.entries, method, { it.label }, Modifier.weight(1.1f)) { method = it }
                } else {
                    Filter("Оплата", listOf(true, false), paid, { if (it) "Оплачен" else "Не оплачен" },
                        Modifier.weight(1f)) { paid = it }
                }
                Spacer(Modifier.weight(if (history) .1f else 1.4f))
                OrderSearch(query, { query = it }, Modifier.width(282.dp).height(48.dp),
                    "Поиск по номеру заказа", "Поиск по номеру заказа")
            }
            key(filter, page) {
                OrdersTable(rows.subList(first, end), history, descending, { descending = !descending },
                    onAction, { detail = it.number }, Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Text(if (rows.isEmpty()) "0 заказов" else "${first + 1}–$end из ${rows.size} ${orderNoun(rows.size)}",
                    Modifier.weight(1f), color = colors.fontDisabled, style = Theme.typography.labelSmall)
                Arrow(false, "Предыдущая страница", page > 0) { requestedPage = page - 1 }
                Text("Страница ${page + 1} из ${last + 1}", color = colors.fontTertiary,
                    style = Theme.typography.labelSmall)
                Arrow(true, "Следующая страница", page < last) { requestedPage = page + 1 }
            }
        }
    }
}

@Composable
private fun <T> Filter(
    title: String, options: List<T>, value: T?, label: (T) -> String, modifier: Modifier, select: (T?) -> Unit,
) {
    OrderDropdown(value?.let(label) ?: title, listOf(title) + options.map(label),
        if (value == null) 0 else options.indexOf(value) + 1,
        { select(options.getOrNull(it - 1)) }, modifier, onWhite = false, minMenuWidth = 210.dp)
}

private val dateFormat = DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"))
@Composable
private fun DateControl(date: LocalDate, change: (LocalDate) -> Unit) {
    val today = LocalDate.now()
    val title = when (date) {
        today -> "Сегодня, ${date.format(dateFormat)}"
        today.minusDays(1) -> "Вчера, ${date.format(dateFormat)}"
        else -> "${date.format(dateFormat)} ${date.year}"
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Arrow(false, "Предыдущий день", true) { change(date.minusDays(1)) }
        Box(Modifier.size(220.dp, 48.dp).background(Theme.color.backgroundPrimary, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center) {
            Text(title, style = Theme.typography.labelSmall, color = Theme.color.fontTertiary)
        }
        Arrow(true, "Следующий день", date < today) { change(date.plusDays(1)) }
    }
}

@Composable
private fun Arrow(forward: Boolean, description: String, enabled: Boolean, click: () -> Unit) {
    AppButton(text = null, onClick = click, enabled = enabled, type = ButtonType.Surface, size = ComponentSize.Small,
        icon = painterResource(if (forward) R.drawable.ic_chevron_right else R.drawable.ic_chevron_left),
        iconDescription = description)
}
