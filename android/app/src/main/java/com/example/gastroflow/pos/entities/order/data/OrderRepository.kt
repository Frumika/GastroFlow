package com.example.gastroflow.pos.entities.order.data

import androidx.room.withTransaction
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.tables.OrderDraftRow
import com.example.gastroflow.pos.entities.order.model.DEFAULT_TABLE
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.entities.order.model.OrderType
import kotlinx.coroutines.flow.combine
import java.util.UUID

class OrderRepository(private val database: PosDatabase) {
    private val dao = database.order()

    val order = combine(dao.observe(), dao.observeDraft()) { data, draft ->
        Order(
            tableNumber = draft?.tableNumber ?: DEFAULT_TABLE,
            type = if (draft?.takeaway == true) OrderType.Takeaway else OrderType.DineIn,
            guests = data.map { Guest(it.guest.number, it.rows.map(LineRow::toModel)) },
            selected = data.firstOrNull { it.guest.selected }?.guest?.number ?: 1L,
        )
    }

    suspend fun initialize() = database.withTransaction {
        dao.insertDraft(OrderDraftRow(tableNumber = DEFAULT_TABLE))
        dao.insertGuest(GuestRow(number = 1))
    }

    suspend fun selectType(type: OrderType) = dao.setTakeaway(type == OrderType.Takeaway)
    suspend fun selectTable(number: Int) = dao.selectTable(number)
    suspend fun addGuest() = dao.addGuest()
    suspend fun select(number: Long) = dao.select(number)
    suspend fun remove(id: String) = dao.remove(id)

    suspend fun add(dishId: String, name: String, price: Long) = database.withTransaction {
        val guest = dao.selected()
        val existing = dao.matching(guest, dishId, name, price)
        val line = existing?.toModel()?.changeQuantity(1)
            ?: OrderLine(UUID.randomUUID().toString(), dishId, name, price)
        dao.save(line.toRow(guest))
    }

    suspend fun change(id: String, delta: Int) = database.withTransaction {
        val row = dao.find(id) ?: return@withTransaction
        val updated = row.toModel().changeQuantity(delta)
        if (updated == null) dao.remove(id) else dao.save(updated.toRow(row.guestNumber))
    }
}

private fun LineRow.toModel() = OrderLine(id, dishId, name, unitPrice, quantity)

private fun OrderLine.toRow(guest: Long) = LineRow(guest, id, dishId, name, unitPrice, quantity)
