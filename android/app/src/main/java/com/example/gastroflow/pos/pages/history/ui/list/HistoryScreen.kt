package com.example.gastroflow.pos.pages.history.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.order.model.Payment
import com.example.gastroflow.pos.entities.order.ui.label
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.widgets.orderlist.ui.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun HistoryScreen(list: OrderListState, employees: List<String>, onDetails: (Int) -> Unit) {
    val filter = list.filter
    OrderListLayout(
        title = "История заказов",
        list = list,
        onDetails = onDetails,
        headerAction = { DateControl(filter.date) { list.onFilter(filter.copy(date = it)) } },
    ) {
        TypeFilter(filter, list.onFilter)
        Filter("Сотрудник", employees, filter.employee, { it }, Modifier.weight(1.1f)) {
            list.onFilter(filter.copy(employee = it))
        }
        Filter("Способ оплаты", Payment.entries, filter.method, { it.label }, Modifier.weight(1.15f)) {
            list.onFilter(filter.copy(method = it))
        }
        StatusFilter(filter, list.onFilter)
        Spacer(Modifier.weight(.1f))
    }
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
