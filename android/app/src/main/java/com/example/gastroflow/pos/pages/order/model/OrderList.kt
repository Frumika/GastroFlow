package com.example.gastroflow.pos.pages.order.model

import com.example.gastroflow.pos.entities.order.model.*
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

internal const val PAGE_SIZE = 7

internal data class OrderFilter(
    val history: Boolean,
    val date: LocalDate,
    val status: OrderStatus? = null,
    val type: OrderType? = null,
    val employee: String? = null,
    val method: Payment? = null,
    val paid: Boolean? = null,
    val query: String = "",
    val newestFirst: Boolean = true,
) {
    fun apply(orders: List<Order>, zone: ZoneId = ZoneId.systemDefault()): List<Order> {
        val start = date.atStartOfDay(zone).toInstant().toEpochMilli()
        val end = date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
        val number = query.trim().removePrefix("№").trim()
        val sorted = orders.filter {
            it.status.historical == history && it.count > 0 &&
                it.timestamp in start until end && number in it.number.toString() &&
                (status == null || status == it.status) &&
                (type == null || type == it.type) &&
                (employee == null || employee == it.employee) &&
                (method == null || method == it.payment) &&
                (paid == null || paid == (it.payment != null))
        }.sortedWith(compareBy<Order> { it.timestamp }.thenBy { it.number })
        return if (newestFirst) sorted.asReversed() else sorted
    }
}

internal val Order.timestamp get() = closedAt ?: createdAt
internal fun Order.localTime() = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
