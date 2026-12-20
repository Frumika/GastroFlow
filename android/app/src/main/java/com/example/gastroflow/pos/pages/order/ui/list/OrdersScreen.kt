package com.example.gastroflow.pos.pages.order.ui.list

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.OrderSearch
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.shared.ui.dropdown.AppDropdown
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun OrdersScreen(
    window: OrderWindow?,
    filter: OrderFilter,
    employees: List<String>,
    onFilter: (OrderFilter) -> Unit,
    onMore: (Int) -> Unit,
    onCreate: () -> Unit,
    onAction: (OrderAction) -> Unit,
) {
    val history = filter.history
    var detail by rememberSaveable { mutableStateOf<Int?>(null) }
    val colors = Theme.color
    window?.rows?.find { it.number == detail }?.let { OrderDetails(it) { detail = null } }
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
                if (history) DateControl(filter.date) { onFilter(filter.copy(date = it)) }
                if (!history) AppButton("+  Новый заказ", onCreate)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Filter("Все статусы", OrderStatus.entries.filter { it.historical == history }, filter.status,
                    { it.group }, Modifier.weight(1f)) { onFilter(filter.copy(status = it)) }
                Filter("Тип заказа", OrderType.entries, filter.type, { it.label }, Modifier.weight(.9f)) {
                    onFilter(filter.copy(type = it))
                }
                if (history) {
                    Filter("Сотрудник", employees, filter.employee, { it }, Modifier.weight(1.1f)) {
                        onFilter(filter.copy(employee = it))
                    }
                }
                val options = Payment.entries.map { it.label } +
                    if (history) emptyList() else listOf("Оплачен", "Не оплачен")
                val selected = filter.method?.label ?: filter.paid?.let { if (it) "Оплачен" else "Не оплачен" }
                Filter("Способ оплаты", options, selected, { it }, Modifier.weight(1.15f)) { option ->
                    onFilter(filter.copy(
                        method = Payment.entries.find { it.label == option },
                        paid = when (option) {
                            "Оплачен" -> true
                            "Не оплачен" -> false
                            else -> null
                        },
                    ))
                }
                Spacer(Modifier.weight(if (history) .1f else 1.4f))
                OrderSearch(filter.query, { onFilter(filter.copy(query = it)) }, Modifier.width(282.dp).height(48.dp),
                    "Поиск по номеру заказа", "Поиск по номеру заказа")
            }
            key(filter) {
                OrdersTable(window, filter, { onFilter(filter.toggle(it)) }, onMore,
                    onAction, { detail = it.number }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun <T> Filter(
    title: String, options: List<T>, value: T?, label: (T) -> String, modifier: Modifier, select: (T?) -> Unit,
) {
    AppDropdown(value?.let(label) ?: title, listOf(title) + options.map(label),
        if (value == null) 0 else options.indexOf(value) + 1,
        { select(options.getOrNull(it - 1)) }, modifier, minMenuWidth = 210.dp)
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
