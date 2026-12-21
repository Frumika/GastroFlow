package com.example.gastroflow.pos.entities.order.model

data class OrderLine(
    val id: String,
    val dishId: String,
    val name: String,
    val unitPrice: Long,
    val quantity: Int = 1,
) {
    init {
        require(quantity > 0 && unitPrice >= 0)
    }

    val total get() = unitPrice * quantity

    fun changeQuantity(delta: Int): OrderLine? {
        val next = quantity + delta
        return if (next <= 0) null else copy(quantity = next)
    }
}

data class Guest(val number: Long, val lines: List<OrderLine>, val profileName: String? = null) {
    val displayName get() = profileName ?: "Гость $number"
    val count get() = lines.sumOf { it.quantity }
    val total get() = lines.sumOf { it.total }

    fun requiresRemovalConfirmation(confirmed: Guest?): Boolean =
        lines.isNotEmpty() && this != confirmed
}

enum class OrderType { DineIn, Takeaway }

const val DEFAULT_TABLE = 5

enum class OrderStatus {
    Open, Placed, Cooking, Ready, Issued, Closed, Cancelled, Refund;

    val historical get() = this == Closed || this == Cancelled || this == Refund
}

enum class Payment { Card, Cash, Mixed }
enum class PaymentStatus { Paid, Unpaid, Partial }

data class Order(
    val guests: List<Guest>,
    val selected: Long,
    val tableNumber: Int = DEFAULT_TABLE,
    val type: OrderType = OrderType.DineIn,
    val number: Int = 148,
    val createdAt: Long = 0,
    val employee: String = "",
    val status: OrderStatus = OrderStatus.Open,
    val payment: Payment? = null,
    val paymentStatus: PaymentStatus = PaymentStatus.Unpaid,
    val closedAt: Long? = null,
    val partialPaid: Long? = null,
    val kitchenChanges: Boolean = false,
    val receipts: List<Receipt> = emptyList(),
) {
    val canEdit get() = !status.historical && paymentStatus != PaymentStatus.Paid
    val canCancel get() = canEdit && paymentStatus == PaymentStatus.Unpaid
    val canSendToKitchen get() = !status.historical && count > 0 &&
        (status == OrderStatus.Open || status == OrderStatus.Placed || kitchenChanges)
    val discount get() = receipts.sumOf { it.discount }
    val netTotal get() = total - discount
    val balance: Long? get() = when {
        !canEdit -> null
        paymentStatus == PaymentStatus.Partial -> partialPaid?.let { (netTotal - it).coerceAtLeast(0L) }
        else -> netTotal
    }

    val canSplit get() = guests.size >= 2 && guests.all { it.lines.isNotEmpty() }
    val guest get() = guests.firstOrNull { it.number == selected }
    val count get() = guests.sumOf { it.count }
    val total get() = guests.sumOf { it.total }
}

val Order.nextStatus: OrderStatus?
    get() = when (status) {
        OrderStatus.Open, OrderStatus.Placed -> OrderStatus.Cooking
        OrderStatus.Cooking -> if (kitchenChanges) OrderStatus.Cooking else OrderStatus.Ready
        OrderStatus.Ready -> if (paymentStatus == PaymentStatus.Paid) OrderStatus.Closed else OrderStatus.Issued
        else -> null
    }
