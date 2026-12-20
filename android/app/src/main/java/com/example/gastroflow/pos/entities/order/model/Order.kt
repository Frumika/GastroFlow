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

data class Guest(val number: Long, val lines: List<OrderLine>) {
    val count get() = lines.sumOf { it.quantity }
    val total get() = lines.sumOf { it.total }

    fun requiresRemovalConfirmation(confirmed: Guest?): Boolean =
        lines.isNotEmpty() && this != confirmed
}

enum class OrderType { DineIn, Takeaway }

const val DEFAULT_TABLE = 5

data class Order(
    val guests: List<Guest>,
    val selected: Long,
    val tableNumber: Int = DEFAULT_TABLE,
    val type: OrderType = OrderType.DineIn,
) {
    val guest get() = guests.firstOrNull { it.number == selected }
    val count get() = guests.sumOf { it.count }
    val total get() = guests.sumOf { it.total }
}
