package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.*
import org.junit.Assert.*
import org.junit.Test

class SettlementTest {
    private val order = Order(listOf(
        Guest(1, listOf(OrderLine("1", "food", "Блюда", 111_000))),
        Guest(2, listOf(OrderLine("2", "drink", "Лимонад", 23_000))),
    ), selected = 1)

    @Test fun discountIsRoundedToKopecksAndCannotConsumeEntireBalance() {
        assertEquals(13_400L, discountAmount(order.total, "10", true))
        assertEquals(1L, discountAmount(5, "10", true))
        assertEquals(1_234L, discountAmount(order.total, "12,34", false))
        assertEquals(1_234L, discountAmount(10_000, "12.34", true))
        assertNull(discountAmount(order.total, "100", true))
        assertNull(discountAmount(order.total, "1340", false))
        assertNull(discountAmount(order.total, "-1", false))
        assertNull("1,234".asMinorUnits())
        assertEquals(101L, 101L.asInput().asMinorUnits())
    }

    @Test fun cashExcludesChangeAndCannotBeShort() {
        val cash = PaymentRequest(null, 0, Payment.Cash, 200_000)
        val result = requireNotNull(order.settle(cash))
        assertEquals(66_000, cash.received - result.receipt.cash)
        assertEquals(order.total, result.totalPaid)
        assertEquals(OrderStatus.Placed, result.status)
        assertNull(order.settle(cash.copy(received = 133_999)))
        assertNull(order.settle(cash.copy(discount = -1)))
        assertNull(order.settle(cash.copy(discount = order.total)))
        assertEquals(listOf(150_000L, 200_000L, 500_000L), quickAmounts(order.total))
    }

    @Test fun mixedRequiresBothMethodsAndDiscountIsAppliedOnlyOnce() {
        val request = PaymentRequest(null, 13_400, Payment.Mixed, 50_010)
        val result = requireNotNull(order.settle(request))
        assertEquals(70_590, result.receipt.card)
        assertEquals(order.total, result.receipt.covered)
        assertNull(order.settle(request.copy(received = 0)))
        assertNull(order.settle(request.copy(received = 120_600)))
        assertNull(order.settle(request.copy(method = Payment.Card)))
    }

    @Test fun guestPaymentReducesBalanceAndLastPaymentClosesIssuedOrder() {
        val issued = order.copy(status = OrderStatus.Issued)
        val first = PaymentRequest(1, 11_100, Payment.Card, 0)
        val result = requireNotNull(issued.settle(first))
        assertFalse(result.complete)
        assertEquals(OrderStatus.Issued, result.status)
        val partial = issued.copy(payment = result.method, receipts = listOf(result.receipt),
            paymentStatus = PaymentStatus.Partial, partialPaid = result.totalPaid)
        assertEquals(23_000L, partial.balance)
        assertEquals(listOf(0L, 23_000L), partial.guestBills().map { it.due })
        assertNull(partial.settle(first))
        assertNull(partial.settle(first.copy(guest = 3)))
        val last = requireNotNull(partial.settle(PaymentRequest(2, 0, Payment.Cash, 25_000)))
        assertTrue(last.complete)
        assertEquals(Payment.Mixed, last.method)
        assertEquals(OrderStatus.Closed, last.status)
        assertEquals(partial.netTotal, last.totalPaid)
        assertEquals(last, partial.settle(PaymentRequest(null, 0, Payment.Cash, 25_000))
            ?.let { it.copy(receipt = it.receipt.copy(guest = 2)) })
    }

    @Test fun legacyPartialCreditAndCompletedOrders() {
        val request = PaymentRequest(null, 0, Payment.Card, 0)
        val legacy = order.copy(paymentStatus = PaymentStatus.Partial, partialPaid = 24_000, payment = Payment.Card)
        assertEquals(listOf(87_000L, 23_000L), legacy.guestBills().map { it.due })
        assertEquals(110_000L, legacy.settle(request)?.receipt?.card)
        assertNull(order.copy(paymentStatus = PaymentStatus.Paid).settle(request))
        assertNull(order.copy(status = OrderStatus.Cancelled).settle(request))
    }

    @Test fun eitherFieldCanSetTheSameMixedPayment() {
        val due = 120_600L
        val cash = calculateTender(due, TenderField.Cash, "500,10")
        val card = calculateTender(due, TenderField.Card, "705,90")
        assertEquals(cash, card)
        assertEquals(Payment.Mixed, card.method)
        assertEquals(50_010L, card.cash)
        assertEquals(70_590L, card.card)
        val payment = PaymentRequest(null, 13_400, requireNotNull(card.method), card.cash)
        val result = requireNotNull(order.settle(payment))
        assertEquals(card.card, result.receipt.card)
        assertEquals(Payment.Mixed, result.method)
    }

    @Test fun onlyCashCanExceedDue() {
        val cash = calculateTender(order.total, TenderField.Cash, "2000")
        assertEquals(66_000L, cash.change)
        assertEquals(0L, cash.card)
        assertEquals(Payment.Cash, cash.method)
        val card = calculateTender(order.total, TenderField.Card, "1340,01")
        assertEquals(0L, card.cash)
        assertEquals(0L, card.change)
        assertTrue(card.cardExceedsDue)
        assertNull(card.method)
    }

    @Test fun singleMethodAndEmptyInput() {
        assertNull(calculateTender(order.total, TenderField.Cash, "").method)
        assertEquals(Payment.Cash, calculateTender(order.total, TenderField.Cash, "1340").method)
        assertEquals(Payment.Card, calculateTender(order.total, TenderField.Card, "1340").method)
        assertEquals(Payment.Card, calculateTender(order.total, TenderField.Cash, "0").method)
        assertEquals(Payment.Cash, calculateTender(order.total, TenderField.Card, "0").method)
    }
}
