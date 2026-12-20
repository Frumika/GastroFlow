package com.example.gastroflow.pos.pages.order.ui.list

import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.ui.money

internal val OrderStatus.label get() = when (this) {
    OrderStatus.Open -> "Открыт"
    OrderStatus.Placed -> "Оформлен"
    OrderStatus.Cooking -> "Готовится"
    OrderStatus.Ready -> "Готов"
    OrderStatus.Issued -> "Выдан"
    OrderStatus.Closed -> "Закрыт"
    OrderStatus.Cancelled -> "Отменён"
    OrderStatus.Refund -> "Возврат"
}

internal val OrderStatus.group get() = when (this) {
    OrderStatus.Open -> "Открытые"
    OrderStatus.Placed -> "Оформлены"
    OrderStatus.Cooking -> "Готовятся"
    OrderStatus.Ready -> "Готовые"
    OrderStatus.Issued -> "Выданные"
    OrderStatus.Closed -> "Закрытые"
    OrderStatus.Cancelled -> "Отменённые"
    OrderStatus.Refund -> "Возвраты"
}

internal val PaymentStatus.label get() = when (this) {
    PaymentStatus.Paid -> "Оплачен"
    PaymentStatus.Unpaid -> "Не оплачен"
    PaymentStatus.Partial -> "Частично оплачен"
}

internal val Payment.label get() = when (this) {
    Payment.Cash -> "Наличные"
    Payment.Card -> "Картой"
    Payment.Mixed -> "Смешанный"
}

internal val OrderType.label get() = if (this == OrderType.Takeaway) "С собой" else "В зале"
internal val Order.location get() = if (type == OrderType.DineIn) "В зале · Стол $tableNumber" else type.label
internal val Order.amount get() = when (status) {
    OrderStatus.Cancelled -> 0L.money()
    OrderStatus.Refund -> "−" + total.money()
    else -> total.money()
}
