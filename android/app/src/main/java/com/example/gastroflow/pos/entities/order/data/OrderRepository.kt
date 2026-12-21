package com.example.gastroflow.pos.entities.order.data

import androidx.room.withTransaction
import com.example.gastroflow.pos.database.tables.GuestProfileRow
import com.example.gastroflow.pos.database.tables.GuestProfileLink
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import com.example.gastroflow.pos.database.tables.PaymentRow
import com.example.gastroflow.pos.entities.order.model.PaymentRequest
import com.example.gastroflow.pos.entities.order.model.Receipt
import com.example.gastroflow.pos.entities.order.model.Settlement
import com.example.gastroflow.pos.entities.order.model.settle
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.database.dao.GuestWithLines
import com.example.gastroflow.pos.database.dao.OrderWithGuests
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.tables.OrderRow
import com.example.gastroflow.pos.entities.order.model.DEFAULT_TABLE
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.entities.order.model.OrderStatus
import com.example.gastroflow.pos.entities.order.model.OrderType
import com.example.gastroflow.pos.entities.order.model.OrderWindow
import com.example.gastroflow.pos.entities.order.model.Payment
import com.example.gastroflow.pos.entities.order.model.PaymentStatus
import com.example.gastroflow.pos.entities.order.model.nextStatus
import java.util.UUID
import kotlinx.coroutines.flow.*

// Полная оплата фиксирует изменения уже отправленного на кухню заказа.
// Применяем правило и при чтении заказов, оплаченных в предыдущих версиях.
internal fun OrderRow.withoutPaidKitchenDraft(): OrderRow =
    if (paymentStatus == PaymentStatus.Paid.name && (kitchenBaseline != null || statusBeforeEdit != null))
        copy(kitchenBaseline = null, statusBeforeEdit = null)
    else this

class OrderRepository(private val database: PosDatabase) {
    private val dao = database.order()

    fun observe(id: Int) = dao.observe(id).map { it?.toModel() }
    val employees = dao.employees()

    // При изменении данных перечитываем уже показанное окно, чтобы сдвиг строк
    // между порциями не оставлял дубликатов и пропусков.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun list(filter: OrderFilter, limit: StateFlow<Int>): Flow<OrderWindow> =
        database.invalidationTracker.createFlow("orders", "guests", "order_lines", "payments",
            "guest_profiles", "guest_profile_links").flatMapLatest {
            flow {
                var loaded = emptyList<Order>()
                limit.collect { target ->
                    val count = target - loaded.size
                    if (count > 0) {
                        val batch = dao.batch(filter.queryBatch(count + 1, loaded.size))
                        loaded = loaded + batch.take(count).map { it.toModel() }
                        emit(OrderWindow(loaded, batch.size > count))
                    }
                }
            }
        }

    private fun OrderWithGuests.toModel(): Order {
        val row = order.withoutPaidKitchenDraft()
        val sorted = guests.sortedBy { it.guest.number }
        return Order(
            receipts = payments.sortedBy { it.id }.map { Receipt(it.guest, it.cash, it.card, it.discount) },
            kitchenChanges = row.kitchenBaseline != null,
            number = row.id, createdAt = row.createdAt, employee = row.employee,
            status = OrderStatus.valueOf(row.status), payment = row.payment?.let(Payment::valueOf),
            paymentStatus = PaymentStatus.valueOf(row.paymentStatus),
            closedAt = row.closedAt, partialPaid = row.partialPaid, tableNumber = row.tableNumber,
            type = if (row.takeaway) OrderType.Takeaway else OrderType.DineIn,
            guests = sorted.map(GuestWithLines::toModel),
            selected = sorted.first { it.guest.selected }.guest.label,
        )
    }

    suspend fun pay(expected: Order, request: PaymentRequest): Settlement? = database.withTransaction {
        val current = dao.read(expected.number) ?: return@withTransaction null
        val order = current.toModel()
        if (order != expected) return@withTransaction null
        val result = order.settle(request) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        with(result.receipt) {
            dao.insertPayment(PaymentRow(orderId = order.number, guest = guest, cash = cash,
                card = card, received = request.received, discount = discount, createdAt = now))
        }
        dao.updateOrder(current.order.copy(
            status = result.status.name,
            payment = result.method.name,
            paymentStatus = if (result.complete) PaymentStatus.Paid.name else PaymentStatus.Partial.name,
            partialPaid = result.totalPaid.takeUnless { result.complete },
            closedAt = now.takeIf { result.status.historical },
        ).withoutPaidKitchenDraft())
        result
    }

    suspend fun finish(id: Int, cancel: Boolean) = database.withTransaction {
        val row = dao.findOrder(id) ?: return@withTransaction
        if (row.closedAt != null || row.paymentStatus == PaymentStatus.Paid.name) return@withTransaction
        if (cancel && row.paymentStatus == PaymentStatus.Partial.name) return@withTransaction
        if (!cancel && row.kitchenBaseline == null &&
            row.status != OrderStatus.Open.name && row.status != OrderStatus.Placed.name) {
            return@withTransaction
        }
        if (!dao.hasItems(id)) {
            if (cancel) discardEmpty(id)
            return@withTransaction
        }
        dao.updateOrder(row.copy(
            kitchenBaseline = null, statusBeforeEdit = null,
            status = if (cancel) OrderStatus.Cancelled.name else OrderStatus.Cooking.name,
            closedAt = if (cancel) System.currentTimeMillis() else null,
        ))
    }

    suspend fun initialize() = database.withTransaction {
        if (dao.findOrder(147) == null) {
            seedExampleOrders(dao)
        }
        if (dao.findOrder(129) == null) seedPartialOrder(dao)
    }

    suspend fun create(employee: String): Int = database.withTransaction {
        val id = (dao.lastNumber() ?: 147) + 1
        for (empty in dao.emptyOrders()) discardEmpty(empty)
        dao.insertOrder(OrderRow(id, DEFAULT_TABLE, System.currentTimeMillis(), employee))
        dao.addGuest(id)
        id
    }

    private suspend fun discardEmpty(id: Int) {
        dao.clearGuests(id)
        dao.deleteOrder(id)
    }

    suspend fun profiles() = dao.profiles().map {
        GuestProfile(it.id, "${it.firstName} ${it.lastName}".trim(), it.phone)
    }

    fun editor(id: Int) = OrderEditor(database, id)

    suspend fun advance(order: Order) = database.withTransaction {
        val row = dao.findOrder(order.number)?.withoutPaidKitchenDraft() ?: return@withTransaction
        if (row.status != order.status.name || row.paymentStatus != order.paymentStatus.name) return@withTransaction
        if (order.kitchenChanges != (row.kitchenBaseline != null) || !dao.hasItems(order.number)) return@withTransaction
        val next = order.nextStatus ?: return@withTransaction
        dao.updateOrder(row.copy(
            status = next.name, kitchenBaseline = null, statusBeforeEdit = null,
            closedAt = if (next.historical) System.currentTimeMillis() else null,
        ))
    }
}

internal class BelowPaidAmount : IllegalStateException()

class OrderEditor(private val database: PosDatabase, private val orderId: Int) {
    private val dao = database.order()

    private suspend fun kitchenSnapshot(row: OrderRow): String {
        val destination = if (row.takeaway) "takeaway" else "table-${row.tableNumber}"
        return "$destination|${dao.kitchenItems(orderId)}"
    }

    // Проверяем сохранённое состояние в той же транзакции, что и изменение.
    private suspend fun <T> edit(affectsKitchen: Boolean = true, block: suspend () -> T): T? = database.withTransaction {
        val row = dao.findOrder(orderId) ?: return@withTransaction null
        if (row.closedAt != null || row.paymentStatus == PaymentStatus.Paid.name) return@withTransaction null
        val track = affectsKitchen && row.status in listOf(
            OrderStatus.Cooking.name, OrderStatus.Ready.name, OrderStatus.Issued.name,
        )
        val baseline = if (track) row.kitchenBaseline ?: kitchenSnapshot(row) else null
        val result = block()
        var updated = requireNotNull(dao.findOrder(orderId))
        if (baseline != null) {
            val changed = kitchenSnapshot(updated) != baseline
            val original = row.statusBeforeEdit ?: row.status
            updated = updated.copy(
                status = if (changed) OrderStatus.Cooking.name else original,
                kitchenBaseline = baseline.takeIf { changed },
                statusBeforeEdit = original.takeIf { changed },
            )
        }
        if (row.paymentStatus == PaymentStatus.Partial.name && row.partialPaid != null) {
            val current = requireNotNull(dao.read(orderId))
            val totals = current.guests.associate { group ->
                group.guest.label to group.rows.sumOf { it.quantity * it.unitPrice }
            }
            val covered = current.payments.groupBy { it.guest }.mapValues { (_, rows) ->
                rows.sumOf { it.cash + it.card + it.discount }
            }
            if (covered.any { (guest, amount) -> (totals[guest] ?: 0L) < amount }) throw BelowPaidAmount()
            val total = totals.values.sum() - current.payments.sumOf { it.discount }
            if (total < row.partialPaid) throw BelowPaidAmount()
            if (total == row.partialPaid) {
                val issued = updated.status == OrderStatus.Issued.name
                updated = updated.copy(
                    paymentStatus = PaymentStatus.Paid.name, partialPaid = null,
                    status = when (updated.status) {
                        OrderStatus.Issued.name -> OrderStatus.Closed.name
                        OrderStatus.Open.name -> OrderStatus.Placed.name
                        else -> updated.status
                    },
                    closedAt = if (issued) System.currentTimeMillis() else null,
                ).withoutPaidKitchenDraft()
            }
        }
        if (updated != row) dao.updateOrder(updated)
        result
    }

    // Возвращаем актуальный заказ гостя, если его удаление ещё нужно подтвердить.
    suspend fun removeGuest(number: Long, confirmed: Guest? = null): Guest? = edit {
        val current = dao.currentGuest(orderId)
        val guest = current.toModel()
        if (guest.number != number) return@edit null
        if (guest.requiresRemovalConfirmation(confirmed)) return@edit guest

        // Внешний ключ удаляет строки гостя в той же транзакции.
        dao.deleteGuest(current.guest.number)
        val remaining = dao.guestNumbers(orderId)
        val next = remaining.firstOrNull { it > number } ?: remaining.lastOrNull()
        if (next == null) dao.addGuest(orderId) else dao.select(orderId, next)
        null
    }

    suspend fun setProfile(number: Long, profileId: Long?, draft: NewGuestProfile? = null) =
        edit(affectsKitchen = false) {
            val guest = dao.currentGuest(orderId).guest
            if (guest.label != number) return@edit false
            val id = if (draft == null) profileId else {
                if (!draft.valid || profileId != null) return@edit false
                dao.insertProfile(GuestProfileRow(firstName = draft.firstName.trim(),
                    lastName = draft.lastName.trim(), phone = draft.storedPhone))
            }
            if (id == null) dao.unlinkProfile(guest.number)
            else dao.linkProfile(GuestProfileLink(guest.number, id))
            true
        }

    suspend fun selectType(type: OrderType) = edit { dao.setTakeaway(orderId, type == OrderType.Takeaway) }
    suspend fun selectTable(number: Int) = edit { dao.selectTable(orderId, number) }
    suspend fun addGuest() = edit(affectsKitchen = false) { dao.addGuest(orderId) }
    suspend fun select(number: Long) = edit(affectsKitchen = false) { dao.select(orderId, number) }
    suspend fun remove(id: String) = edit { dao.remove(orderId, id) }

    suspend fun add(dishId: String, name: String, price: Long) = edit {
        val guest = dao.selected(orderId)
        val existing = dao.matching(guest, dishId, name, price)
        val line = existing?.toModel()?.changeQuantity(1)
            ?: OrderLine(UUID.randomUUID().toString(), dishId, name, price)
        dao.save(line.toRow(guest))
    }

    suspend fun change(id: String, delta: Int) = edit {
        val row = dao.find(orderId, id) ?: return@edit
        val updated = row.toModel().changeQuantity(delta)
        if (updated == null) dao.remove(orderId, id) else dao.save(updated.toRow(row.guestNumber))
    }
}

private fun GuestWithLines.toModel() = Guest(
    guest.label, rows.map(LineRow::toModel), profile?.let { "${it.firstName} ${it.lastName}".trim() },
)

private fun LineRow.toModel() = OrderLine(id, dishId, name, unitPrice, quantity)

private fun OrderLine.toRow(guest: Long) = LineRow(guest, id, dishId, name, unitPrice, quantity)
