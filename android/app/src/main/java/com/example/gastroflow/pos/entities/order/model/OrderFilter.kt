package com.example.gastroflow.pos.entities.order.model

import java.time.LocalDate

data class OrderWindow(val rows: List<Order>, val hasMore: Boolean)

enum class OrderColumn { Time, Type, Status, Employee, Payment, Amount }
enum class Direction { Descending, Ascending }

data class OrderSort(val column: OrderColumn, val direction: Direction = Direction.Descending) : java.io.Serializable

data class OrderFilter(
    val history: Boolean,
    val date: LocalDate = LocalDate.now(),
    val status: OrderStatus? = null,
    val type: OrderType? = null,
    val employee: String? = null,
    val method: Payment? = null,
    val paymentStatus: PaymentStatus? = null,
    val query: String = "",
    val sort: OrderSort? = null,
) : java.io.Serializable {
    fun toggle(column: OrderColumn) = copy(sort = when {
        sort?.column != column -> OrderSort(column)
        sort.direction == Direction.Descending -> OrderSort(column, Direction.Ascending)
        else -> null
    })
}
