package com.example.gastroflow.pos.entities.order.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.shared.format.money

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
    OrderStatus.Refund -> "−" + netTotal.money()
    else -> netTotal.money()
}

@Composable
internal fun statusColor(status: OrderStatus): Color = with(Theme.color) {
    when (status) {
        OrderStatus.Open, OrderStatus.Cooking, OrderStatus.Refund -> fontWarning
        OrderStatus.Placed -> fontSecondary
        OrderStatus.Ready, OrderStatus.Closed -> fontPositive
        OrderStatus.Cancelled -> fontAccent
        OrderStatus.Issued -> fontDisabled
    }
}

@Composable
internal fun paymentColor(status: PaymentStatus): Color = with(Theme.color) {
    when (status) {
        PaymentStatus.Unpaid -> fontAccent
        PaymentStatus.Partial -> fontWarning
        PaymentStatus.Paid -> fontPositive
    }
}

internal fun guestCount(count: Int): String {
    val noun = when {
        count % 100 in 11..14 -> "гостей"
        count % 10 == 1 -> "гость"
        count % 10 in 2..4 -> "гостя"
        else -> "гостей"
    }
    return "$count $noun"
}
