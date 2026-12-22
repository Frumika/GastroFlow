package com.example.gastroflow.pos.widgets.orderlist.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.entities.order.ui.*
import com.example.gastroflow.pos.shared.ui.search.AppSearchField
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.dropdown.AppDropdown

@Composable
internal fun OrderListLayout(
    title: String,
    list: OrderListState,
    onDetails: (Int) -> Unit,
    headerAction: @Composable () -> Unit,
    rowAction: (@Composable (Order) -> Unit)? = null,
    filters: @Composable RowScope.() -> Unit,
) {
    val filter = list.filter
    val onFilter = list.onFilter
    val colors = Theme.color
    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .background(colors.backgroundSecondary)
    ) {
        val width = (maxWidth - 56.dp).coerceAtLeast(970.dp)
        Column(
            Modifier
                .fillMaxSize()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 16.dp)
                .width(width),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    title,
                    Modifier.weight(1f),
                    color = colors.fontTertiary,
                    style = Theme.typography.labelLarge.copy(fontSize = 30.sp)
                )
                headerAction()
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                filters()
                AppSearchField(
                    filter.query, { onFilter(filter.copy(query = it)) },
                    Modifier
                        .width(282.dp)
                        .height(48.dp), "Поиск по номеру заказа"
                )
            }
            key(filter) {
                OrdersTable(
                    list.window, filter, { onFilter(filter.toggle(it)) }, list.onMore,
                    rowAction, onDetails, Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
internal fun RowScope.TypeFilter(filter: OrderFilter, onFilter: (OrderFilter) -> Unit) {
    Filter(
        title = "Тип заказа",
        options = OrderType.entries,
        value = filter.type,
        label = { it.label },
        modifier = Modifier.weight(.9f)
    ) {
        onFilter(filter.copy(type = it))
    }
}

@Composable
internal fun RowScope.StatusFilter(filter: OrderFilter, onFilter: (OrderFilter) -> Unit) {
    Filter(
        title = "Статус заказа",
        options = OrderStatus.entries.filter { it.historical == filter.history },
        value = filter.status,
        label = { it.group },
        modifier = Modifier.weight(1f)
    ) { onFilter(filter.copy(status = it)) }
}

@Composable
internal fun <T> Filter(
    title: String,
    options: List<T>,
    value: T?,
    label: (T) -> String,
    modifier: Modifier,
    select: (T?) -> Unit,
) {
    AppDropdown(
        value?.let(label) ?: title, listOf(title) + options.map(label),
        if (value == null) 0 else options.indexOf(value) + 1,
        { select(options.getOrNull(it - 1)) }, modifier, minMenuWidth = 210.dp
    )
}
