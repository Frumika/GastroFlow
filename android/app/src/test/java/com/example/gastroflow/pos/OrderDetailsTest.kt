package com.example.gastroflow.pos

import com.example.gastroflow.pos.database.tables.OrderRow
import com.example.gastroflow.pos.entities.order.data.withoutPaidKitchenDraft
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.ui.details.guestCount
import org.junit.Assert.*
import org.junit.Test

class OrderDetailsTest {
    private val order = Order(listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000, 3)))), 1)

    @Test
    fun fullPaymentClearsKitchenDraftButPartialPaymentKeepsIt() {
        val edited = OrderRow(148, 5, 0, "Кассир", status = OrderStatus.Cooking.name,
            kitchenBaseline = "original", statusBeforeEdit = OrderStatus.Ready.name)
        for (status in PaymentStatus.entries) {
            val row = edited.copy(paymentStatus = status.name)
            val actual = row.withoutPaidKitchenDraft()
            if (status == PaymentStatus.Paid) {
                assertEquals(row.copy(kitchenBaseline = null, statusBeforeEdit = null), actual)
            } else assertEquals(row, actual)
        }
    }

    @Test
    fun fulfillmentCanAdvanceWithoutEditingTheOrder() {
        for (payment in PaymentStatus.entries) {
            val current = order.copy(paymentStatus = payment)
            assertEquals(OrderStatus.Cooking, current.nextStatus)
            assertEquals(OrderStatus.Cooking, current.copy(status = OrderStatus.Placed).nextStatus)
            assertEquals(OrderStatus.Ready, current.copy(status = OrderStatus.Cooking).nextStatus)
            val issued = current.copy(status = OrderStatus.Ready).nextStatus
            assertEquals(if (payment == PaymentStatus.Paid) OrderStatus.Closed else OrderStatus.Issued, issued)
            assertNull(current.copy(status = OrderStatus.Issued).nextStatus)
        }
    }

    @Test
    fun onlyActiveOrdersWithOutstandingPaymentAreEditable() {
        for (status in OrderStatus.entries) {
            for (payment in PaymentStatus.entries) {
                val current = order.copy(status = status, paymentStatus = payment, partialPaid = 10_000)
                val editable = !status.historical && payment != PaymentStatus.Paid
                assertEquals(editable, current.canEdit)
                assertEquals(when {
                    !editable -> null
                    payment == PaymentStatus.Partial -> 35_000L
                    else -> 45_000L
                }, current.balance)
            }
        }
        assertNull(order.copy(paymentStatus = PaymentStatus.Partial).balance)
    }

    @Test
    fun initialAndRepeatedKitchenSubmissionsRequireItems() {
        assertEquals(listOf(OrderStatus.Open, OrderStatus.Placed),
            OrderStatus.entries.filter { order.copy(status = it).canSendToKitchen })
        assertFalse(order.copy(guests = emptyList()).canSendToKitchen)
        val changed = order.copy(status = OrderStatus.Cooking, kitchenChanges = true)
        assertTrue(changed.canSendToKitchen)
        assertEquals(OrderStatus.Cooking, changed.nextStatus)
        assertFalse(changed.copy(guests = emptyList()).canSendToKitchen)
        assertEquals(OrderStatus.Ready, changed.copy(kitchenChanges = false).nextStatus)
    }

    @Test
    fun guestCountUsesRussianPluralForms() {
        assertEquals(listOf("1 гость", "2 гостя", "5 гостей", "11 гостей", "14 гостей", "21 гость", "22 гостя"),
            listOf(1, 2, 5, 11, 14, 21, 22).map(::guestCount))
    }
}
