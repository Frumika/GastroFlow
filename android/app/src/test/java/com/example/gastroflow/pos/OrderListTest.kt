package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.entities.order.data.queryBatch
import com.example.gastroflow.pos.entities.order.ui.amount
import com.example.gastroflow.pos.entities.order.ui.location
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
    fun everyColumnCyclesThroughDescendingAscendingAndDefault() {
        OrderColumn.entries.forEach { column ->
            val desc = active.toggle(column)
            val asc = desc.toggle(column)
            assertEquals(OrderSort(column, Direction.Descending), desc.sort)
            assertEquals(OrderSort(column, Direction.Ascending), asc.sort)
            assertEquals(active, asc.toggle(column))
        }
        assertEquals(OrderSort(OrderColumn.Status), active.toggle(OrderColumn.Time).toggle(OrderColumn.Status).sort)
    }

    @Test
    fun activeHasNoDateBoundaryAndHistoryUsesClosingDate() {
        val query = active.queryBatch(25, 0)
        assertEquals(query.sql, active.copy(date = day.minusDays(1)).queryBatch(25, 0).sql)
        assertEquals(2, query.argCount)
        assertTrue(query.sql.contains("closedAt IS NULL"))
        val history = active.copy(history = true, employee = "Анна", query = "№ 148",
            type = OrderType.Takeaway, method = Payment.Card, status = OrderStatus.Closed).queryBatch(25, 24)
        assertEquals(9, history.argCount)
        assertTrue(history.sql.contains("closedAt >= ? AND closedAt < ?"))
        assertFalse(history.sql.contains("Анна"))
        assertFalse(history.sql.contains("148"))
    }

    @Test
    fun refundAndCancelledOrdersShowSignedTotals() {
        val refund = order.copy(createdAt = midnight - 1, closedAt = midnight,
            status = OrderStatus.Refund, payment = Payment.Card, type = OrderType.Takeaway)
        assertEquals("С собой", refund.location)
        assertEquals("В зале · Стол 5", order.location)
        assertTrue(refund.amount.startsWith("−150"))
        assertTrue(refund.copy(status = OrderStatus.Cancelled).amount.startsWith("0"))
    }

    @Test
    fun splitRequiresAtLeastTwoGuestsAndItemsForEveryone() {
        val first = order.guests.single()
        val second = first.copy(number = 2)
        val empty = Guest(3, emptyList())
        assertFalse(order.canSplit)
        assertFalse(order.copy(guests = listOf(first, empty)).canSplit)
        assertTrue(order.copy(guests = listOf(first, second)).canSplit)
        assertFalse(order.copy(guests = listOf(first, second, empty)).canSplit)
    }

    @Test
    fun issuedOrdersCloseOnlyWhenPaid() {
        val ready = order.copy(status = OrderStatus.Ready)
        val paid = ready.copy(payment = Payment.Mixed, paymentStatus = PaymentStatus.Paid)
        val partial = ready.copy(payment = Payment.Card, paymentStatus = PaymentStatus.Partial)
        assertEquals(OrderStatus.Issued, partial.workflow.next())
        assertEquals(OrderStatus.Issued, ready.workflow.next())
        assertEquals(OrderStatus.Closed, paid.workflow.next())
        assertEquals(OrderStatus.Cooking, order.workflow.next())
    }
}
