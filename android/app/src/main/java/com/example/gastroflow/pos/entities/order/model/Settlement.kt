package com.example.gastroflow.pos.entities.order.model

data class Receipt(
    val guest: Long?,
    val cash: Long,
    val card: Long,
    val discount: Long,
) {
    val paid get() = cash + card
    val covered get() = paid + discount
    val method get() = when {
        cash > 0 && card > 0 -> Payment.Mixed
        card > 0 -> Payment.Card
        else -> Payment.Cash
    }
}

data class GuestBill(val guest: Guest, val due: Long, val method: Payment?)

// В версии 7 частичная оплата не имела привязки к гостю.
// Зачитываем остаток старой оплаты последовательно, начиная с первого гостя.
fun Order.guestBills(): List<GuestBill> {
    var legacy = ((partialPaid ?: 0L) - receipts.sumOf { it.paid }).coerceAtLeast(0)
    return guests.filter { it.lines.isNotEmpty() }.map { guest ->
        val payments = receipts.filter { it.guest == guest.number }
        val remaining = guest.total - payments.sumOf { it.covered }
        val credit = minOf(remaining.coerceAtLeast(0), legacy)
        legacy -= credit
        val methods = payments.map { it.method }.distinct()
        val method = when {
            methods.size > 1 -> Payment.Mixed
            methods.isNotEmpty() -> methods.first()
            credit > 0 -> payment
            else -> null
        }
        GuestBill(guest, remaining - credit, method)
    }
}

data class PaymentRequest(
    val guest: Long?,
    val discount: Long,
    val method: Payment,
    val received: Long,
)

data class Settlement(
    val receipt: Receipt,
    val totalPaid: Long,
    val method: Payment,
    val complete: Boolean,
    val status: OrderStatus,
)

// Повторная проверка суммы выполняется в транзакции по актуальному заказу.
fun Order.settle(request: PaymentRequest): Settlement? {
    val outstanding = balance ?: return null
    val base = if (request.guest == null) outstanding else
        guestBills().find { it.guest.number == request.guest }?.due ?: return null
    if (base !in 1..outstanding || request.discount !in 0 until base) return null
    val due = base - request.discount
    val cash = when (request.method) {
        Payment.Cash -> if (request.received >= due) due else return null
        Payment.Card -> if (request.received == 0L) 0L else return null
        Payment.Mixed -> if (request.received in 1 until due) request.received else return null
    }
    val complete = base == outstanding
    val combined = if (payment == null || payment == request.method) request.method else Payment.Mixed
    val next = when {
        complete && status == OrderStatus.Issued -> OrderStatus.Closed
        complete && status == OrderStatus.Open -> OrderStatus.Placed
        else -> status
    }
    return Settlement(Receipt(request.guest, cash, due - cash, request.discount),
        (partialPaid ?: 0L) + due, combined, complete, next)
}
