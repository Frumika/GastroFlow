package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderFilter
import com.example.gastroflow.pos.pages.order.ui.list.amount
import com.example.gastroflow.pos.pages.order.ui.list.location
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.*
import org.junit.Test

class OrderListTest {
    private val zone = ZoneId.of("Europe/Moscow")
    private val day = LocalDate.of(2026, 12, 18)
    private val midnight = day.atStartOfDay(zone).toInstant().toEpochMilli()
    private val order = Order(
        guests = listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))),
        selected = 1, number = 148, createdAt = midnight, employee = "Анна",
    )
    private val active = OrderFilter(false, day)

    @Test
    fun activeExcludesEmptyAndOtherDaysAndSortsByCreation() {
        val next = order.copy(number = 149, createdAt = midnight + 1)
        val rows = listOf(order, next, order.copy(guests = emptyList()),
            order.copy(createdAt = midnight - 1), order.copy(createdAt = midnight + 86_400_000))
        assertEquals(listOf(next, order), active.apply(rows, zone))
        assertEquals(listOf(order, next), active.copy(newestFirst = false).apply(rows, zone))
        assertEquals(listOf(next), active.copy(query = "№ 149").apply(rows, zone))
    }

    @Test
    fun historyUsesClosingDayAndCombinesFilters() {
        val refund = order.copy(createdAt = midnight - 1, closedAt = midnight,
            status = OrderStatus.Refund, payment = Payment.Card, type = OrderType.Takeaway)
        val rows = listOf(order, refund, refund.copy(employee = "Илья"), refund.copy(payment = Payment.Cash))
        val filter = active.copy(history = true, status = OrderStatus.Refund, employee = "Анна",
            method = Payment.Card, type = OrderType.Takeaway)
        assertEquals(listOf(refund), filter.apply(rows, zone))
        assertEquals(listOf(order), active.apply(rows, zone))
        assertEquals("С собой", refund.location)
        assertEquals("В зале · Стол 5", order.location)
        assertTrue(refund.amount.startsWith("−150"))
        assertTrue(refund.copy(status = OrderStatus.Cancelled).amount.startsWith("0"))
    }

    @Test
    fun issuedOrdersCloseOnlyWhenPaid() {
        val ready = order.copy(status = OrderStatus.Ready)
        val paid = ready.copy(payment = Payment.Mixed)
        assertEquals(OrderStatus.Issued, ready.nextStatus)
        assertEquals(OrderStatus.Closed, paid.nextStatus)
        assertEquals(listOf(paid), active.copy(paid = true).apply(listOf(ready, paid), zone))
        assertNull(order.nextStatus)
    }
}
