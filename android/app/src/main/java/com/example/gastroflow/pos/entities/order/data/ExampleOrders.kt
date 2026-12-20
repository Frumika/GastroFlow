package com.example.gastroflow.pos.entities.order.data

import com.example.gastroflow.pos.database.dao.OrderDao
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.tables.OrderRow
import com.example.gastroflow.pos.entities.order.model.OrderStatus
import com.example.gastroflow.pos.entities.order.model.Payment
import com.example.gastroflow.pos.entities.order.model.PaymentStatus
import java.time.ZonedDateTime

// Локальные примеры для кассы. Заполняются один раз, включая предыдущий день.
internal suspend fun seedExampleOrders(dao: OrderDao) {
    val now = ZonedDateTime.now()
    val start = now.toLocalDate().atStartOfDay(now.zone)
    val statuses = listOf(
        OrderStatus.Placed, OrderStatus.Placed, OrderStatus.Cooking, OrderStatus.Cooking,
        OrderStatus.Ready, OrderStatus.Cooking, OrderStatus.Issued, OrderStatus.Ready,
        OrderStatus.Closed, OrderStatus.Closed, OrderStatus.Cancelled, OrderStatus.Closed,
        OrderStatus.Refund, OrderStatus.Closed, OrderStatus.Closed, OrderStatus.Closed,
        OrderStatus.Cooking, OrderStatus.Closed,
    )
    statuses.forEachIndexed { index, status ->
        val id = 147 - index
        val time = if (index >= 16) start.minusHours(5).minusMinutes(index.toLong())
            else maxOf(start, now.minusMinutes(index * 3L + 1))
        val paid = status == OrderStatus.Closed || status == OrderStatus.Refund || index in listOf(3, 4)
        dao.insertOrder(OrderRow(
            id = id, tableNumber = index % 7 + 1, takeaway = index % 2 == 1,
            createdAt = time.minusMinutes(if (status.historical) 20 else 0).toInstant().toEpochMilli(),
            employee = if (index % 3 == 0) "Илья Соколов" else "Анна Котова",
            status = status.name,
            paymentStatus = if (paid) PaymentStatus.Paid.name else PaymentStatus.Unpaid.name,
            payment = if (paid) Payment.entries[index % Payment.entries.size].name else null,
            closedAt = if (status.historical) time.toInstant().toEpochMilli() else null,
        ))
        val guest = dao.insertGuest(GuestRow(orderId = id, label = 1))
        dao.save(LineRow(guest, "burger-$id", "burger", "Чизбургер", 39_000, index % 3 + 1))
        if (index % 2 == 0) {
            dao.save(LineRow(guest, "fries-$id", "fries", "Картофель фри", 19_000, 1))
        }
    }
}

// Отдельный пример для новых и уже установленных касс. Существующие заказы не меняем.
internal suspend fun seedPartialOrder(dao: OrderDao) {
    dao.insertOrder(OrderRow(
        id = 129, tableNumber = 4, employee = "Анна Котова",
        createdAt = System.currentTimeMillis() - 3_600_000L,
        status = OrderStatus.Cooking.name, payment = Payment.Card.name,
        paymentStatus = PaymentStatus.Partial.name, partialPaid = 24_000,
    ))
    val guest = dao.insertGuest(GuestRow(orderId = 129))
    dao.save(LineRow(guest, "coffee-129", "cappuccino", "Капучино", 24_000, 2))
}
