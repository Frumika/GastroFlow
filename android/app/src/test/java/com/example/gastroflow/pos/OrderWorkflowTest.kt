package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.order.model.*
import org.junit.Assert.*
import org.junit.Test

class OrderWorkflowTest {
    private val open = Order(listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))), 1)

    private fun Order.advance(step: OrderStep): Order {
        assertEquals(step, workflow.primaryAction)
        return copy(status = requireNotNull(workflow.next()), kitchenChanges = false)
    }

    private fun Order.pay(): Order {
        val result = requireNotNull(settle(PaymentRequest(null, 0, Payment.Card, 0)))
        assertTrue(result.complete)
        return copy(status = result.status, paymentStatus = PaymentStatus.Paid, kitchenChanges = false)
    }

    @Test
    fun paymentFirstClosesOnIssue() {
        assertEquals(OrderStep.Continue, open.workflow.primaryAction)
        val placed = open.pay()
        assertEquals(OrderStatus.Placed, placed.status)
        val cooking = placed.advance(OrderStep.SendToKitchen)
        assertEquals(OrderStatus.Cooking, cooking.status)
        val ready = cooking.advance(OrderStep.MarkReady)
        assertEquals(OrderStatus.Ready, ready.status)
        assertEquals(OrderStatus.Closed, ready.advance(OrderStep.Issue).status)
    }

    @Test
    fun issueFirstWaitsForFinalPayment() {
        val cooking = open.copy(status = requireNotNull(open.workflow.toCooking()))
        val issued = cooking.advance(OrderStep.MarkReady).advance(OrderStep.Issue)
        assertEquals(OrderStatus.Issued, issued.status)
        assertEquals(OrderStep.Pay, issued.workflow.primaryAction)
        assertEquals(OrderStatus.Issued, issued.workflow.afterPayment(complete = false))
        val partial = issued.copy(paymentStatus = PaymentStatus.Partial, partialPaid = 5_000)
        assertNull(partial.workflow.toCancelled())
        assertEquals(OrderStep.Pay, partial.workflow.primaryAction)
        assertEquals(OrderStatus.Closed, partial.pay().status)
    }

    @Test
    fun editingReadyOrIssuedRequiresResubmissionUntilPaidOrReverted() {
        for (original in listOf(OrderStatus.Ready, OrderStatus.Issued)) {
            val current = open.copy(status = original)
            assertNull(current.workflow.toCooking())
            val changed = current.copy(status = current.workflow.afterKitchenEdit(original, true), kitchenChanges = true)
            assertEquals(OrderStatus.Cooking, changed.status)
            assertEquals(original, changed.workflow.afterKitchenEdit(original, false))
            assertEquals(OrderStep.SendToKitchen, changed.workflow.primaryAction)
            assertEquals(OrderStep.MarkReady, changed.advance(OrderStep.SendToKitchen).workflow.primaryAction)
            assertEquals(OrderStep.MarkReady, changed.pay().workflow.primaryAction)
            assertEquals(OrderStep.SendToKitchen, changed.copy(paymentStatus = PaymentStatus.Partial).workflow.primaryAction)
        }
    }

    @Test
    fun archivedOrdersHaveNoAvailableTransitions() {
        assertEquals(OrderStatus.Cancelled, open.workflow.toCancelled())
        for (status in OrderStatus.entries.filter { it.historical }) {
            val flow = open.copy(status = status).workflow
            assertNull(flow.primaryAction)
            assertNull(flow.next())
            assertNull(flow.toCooking())
            assertNull(flow.toCancelled())
            assertEquals(status, flow.afterKitchenEdit(status, true))
        }
    }

    @Test
    fun placingWithoutPaymentLeavesKitchenAndPaymentPending() {
        for (payment in listOf(PaymentStatus.Unpaid, PaymentStatus.Partial)) {
            val current = open.copy(paymentStatus = payment)
            assertTrue(current.canPlaceWithoutPayment)
            val placed = current.copy(status = requireNotNull(current.workflow.toPlaced()))
            assertEquals(OrderStatus.Placed, placed.status)
            assertEquals(OrderStep.SendToKitchen, placed.workflow.primaryAction)
            assertEquals(OrderStatus.Cooking, placed.workflow.next())
            assertEquals(OrderStatus.Placed, current.copy(status = OrderStatus.Cooking,
                kitchenChanges = true).workflow.toPlaced())
        }
        assertFalse(open.copy(guests = emptyList()).canPlaceWithoutPayment)
        assertFalse(open.copy(paymentStatus = PaymentStatus.Paid).canPlaceWithoutPayment)
        for (status in OrderStatus.entries - setOf(OrderStatus.Open, OrderStatus.Placed)) {
            assertNull(open.copy(status = status).workflow.toPlaced())
        }
    }
}
