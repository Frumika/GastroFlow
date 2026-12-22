package com.example.gastroflow.pos.widgets.orderlist.ui

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import com.example.gastroflow.pos.entities.order.model.OrderWindow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val BATCH_SIZE = 24

internal data class OrderListState(
    val window: OrderWindow?,
    val filter: OrderFilter,
    val onFilter: (OrderFilter) -> Unit,
    val onMore: (Int) -> Unit,
)

@Composable
internal fun rememberOrderListState(
    history: Boolean,
    load: (OrderFilter, StateFlow<Int>) -> Flow<OrderWindow>,
): OrderListState {
    var filter by rememberSaveable(history) { mutableStateOf(OrderFilter(history)) }
    var requested by rememberSaveable(filter) { mutableIntStateOf(BATCH_SIZE) }
    val limit = remember(filter) { MutableStateFlow(requested) }
    val source = remember(filter) { load(filter, limit) }
    val window by key(filter) { source.collectAsStateWithLifecycle<OrderWindow?>(null) }
    return OrderListState(window, filter, onFilter = { filter = it }, onMore = { size ->
        if (limit.compareAndSet(size, size + BATCH_SIZE)) requested = size + BATCH_SIZE
    })
}
