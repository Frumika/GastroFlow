package com.example.gastroflow.pos.entities.order.data

import androidx.room.withTransaction
import com.example.gastroflow.pos.database.dao.LineWithModifiers
import com.example.gastroflow.pos.database.tables.LineModifierRow
import com.example.gastroflow.pos.entities.order.model.LineModifier
import com.example.gastroflow.pos.entities.order.model.kitchenKey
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
import com.example.gastroflow.pos.entities.order.model.OrderWorkflow
import com.example.gastroflow.pos.database.tables.ActionRow
import com.example.gastroflow.pos.database.tables.ShiftEmployeeRow
import com.example.gastroflow.pos.database.tables.LOCAL_REGISTER
import java.util.UUID
import kotlinx.coroutines.flow.*

// Полная оплата фиксирует изменения уже отправленного на кухню заказа.
// Применяем правило и при чтении заказов, оплаченных в предыдущих версиях.
internal fun OrderRow.withoutPaidKitchenDraft(): OrderRow =
    if (paymentStatus == PaymentStatus.Paid.name && (kitchenBaseline != null || statusBeforeEdit != null))
        copy(kitchenBaseline = null, statusBeforeEdit = null)
    else this

private fun OrderRow.workflow() = OrderWorkflow(
    OrderStatus.valueOf(status), PaymentStatus.valueOf(paymentStatus), kitchenBaseline != null,
)

private suspend fun PosDatabase.record(actor: ShiftEmployeeRow?, orderId: Int, action: String) {
    if (actor == null) return
    check(register().openShift(LOCAL_REGISTER)?.id == actor.shiftId)
    register().log(ActionRow(shiftId = actor.shiftId, employeeId = actor.employeeId,
        orderId = orderId, action = action))
}

class OrderRepository(
    private val database: PosDatabase,
    private val session: () -> ShiftEmployeeRow? = { null },
) {
    val tables = database.register().tables(LOCAL_REGISTER)
    fun history(orderId: Int) = database.register().history(orderId)

    private val dao = database.order()

    fun observe(id: Int) = dao.observe(id).map { it?.toModel() }
    val employees = dao.employees()

    // При изменении данных перечитываем уже показанное окно, чтобы сдвиг строк
    // между порциями не оставлял дубликатов и пропусков.
    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun list(filter: OrderFilter, limit: StateFlow<Int>): Flow<OrderWindow> =
        database.invalidationTracker.createFlow("orders", "guests", "order_lines", "line_modifiers", "payments",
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
        val actor = session()
        database.record(actor, order.number, if (result.complete) "PAYMENT_COMPLETE" else "PAYMENT_PARTIAL")
        if (result.status != order.status) database.record(actor, order.number, "STATUS_${result.status.name}")
        with(result.receipt) {
            dao.insertPayment(PaymentRow(orderId = order.number, guest = guest, cash = cash,
                card = card, received = request.received, discount = discount, createdAt = now,
                employeeId = actor?.employeeId, shiftId = actor?.shiftId))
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

    suspend fun placeWithoutPayment(id: Int) = finish(id, cancel = false)

    suspend fun cancel(id: Int) = finish(id, cancel = true)

    private suspend fun finish(id: Int, cancel: Boolean) = database.withTransaction {
        val row = dao.findOrder(id) ?: return@withTransaction
        val workflow = row.workflow()
        if (row.closedAt != null || !workflow.canEdit) return@withTransaction
        val next = (if (cancel) workflow.toCancelled() else workflow.toPlaced()) ?: return@withTransaction
        if (!dao.hasItems(id)) {
            if (cancel) {
                database.record(session(), id, "DRAFT_CANCEL")
                discardEmpty(id)
            }
            return@withTransaction
        }
        database.record(session(), id, "STATUS_${next.name}")
        dao.updateOrder(row.copy(
            kitchenBaseline = null, statusBeforeEdit = null,
            status = next.name,
            closedAt = if (cancel) System.currentTimeMillis() else null,
        ))
    }

    suspend fun initialize() = database.withTransaction {
        if (dao.findOrder(147) == null) {
            seedExampleOrders(dao)
        }
        if (dao.findOrder(129) == null) seedPartialOrder(dao)
        dao.seedSizes()
    }

    suspend fun create(employee: String, tableNumber: Int? = null): Int = database.withTransaction {
        val id = (dao.lastNumber() ?: 147) + 1
        val actor = session()
        for (empty in dao.emptyOrders()) {
            database.record(actor, empty, "DRAFT_DISCARD")
            discardEmpty(empty)
        }
        val preferred = tableNumber ?: DEFAULT_TABLE
        val table = database.register().defaultTable(LOCAL_REGISTER, preferred) ?: DEFAULT_TABLE
        require(tableNumber == null || table == tableNumber)
        dao.insertOrder(OrderRow(id, table, System.currentTimeMillis(), employee,
            employeeId = actor?.employeeId, shiftId = actor?.shiftId))
        database.record(actor, id, "ORDER_CREATE")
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

    fun editor(id: Int) = OrderEditor(database, id, session())

    suspend fun advance(order: Order) = database.withTransaction {
        val row = dao.findOrder(order.number)?.withoutPaidKitchenDraft() ?: return@withTransaction
        if (row.status != order.status.name || row.paymentStatus != order.paymentStatus.name) return@withTransaction
        if (order.kitchenChanges != (row.kitchenBaseline != null) || !dao.hasItems(order.number)) return@withTransaction
        val next = order.workflow.next() ?: return@withTransaction
        database.record(session(), order.number, "STATUS_${next.name}")
        dao.updateOrder(row.copy(
            status = next.name, kitchenBaseline = null, statusBeforeEdit = null,
            closedAt = if (next.historical) System.currentTimeMillis() else null,
        ))
    }
}

internal class BelowPaidAmount : IllegalStateException()

class OrderEditor(
    private val database: PosDatabase,
    private val orderId: Int,
    private val actor: ShiftEmployeeRow?,
) {
    private val dao = database.order()

    private suspend fun kitchenSnapshot(row: OrderRow): String {
        val destination = if (row.takeaway) "takeaway" else "table-${row.tableNumber}"
        // Начатые до обновления правки сравниваем в исходном формате до отправки.
        val includeDefaults = row.kitchenBaseline?.startsWith("v2|") ?: true
        val guests = requireNotNull(dao.read(orderId)).guests.sortedBy { it.guest.label }
        val items = guests.flatMap { guest ->
            guest.toModel().lines.groupBy { it.kitchenKey(includeDefaults) }.toSortedMap().map { (key, lines) ->
                "${guest.guest.label}:$key:${lines.sumOf { it.quantity }}"
            }
        }
        val prefix = if (includeDefaults) "v2|" else ""
        return "$prefix$destination|${items.joinToString(",")}"
    }

    // Проверяем сохранённое состояние в той же транзакции, что и изменение.
    private suspend fun <T> edit(action: String?, affectsKitchen: Boolean = true, block: suspend () -> T): T? = database.withTransaction {
        val row = dao.findOrder(orderId) ?: return@withTransaction null
        val workflow = row.workflow()
        if (row.closedAt != null || !workflow.canEdit) return@withTransaction null
        val track = affectsKitchen && workflow.tracksKitchenChanges
        val baseline = if (track) row.kitchenBaseline ?: kitchenSnapshot(row) else null
        val before = if (action != null && actor != null) dao.read(orderId) else null
        val result = block()
        var updated = requireNotNull(dao.findOrder(orderId))
        if (baseline != null) {
            val changed = kitchenSnapshot(updated) != baseline
            val original = row.statusBeforeEdit ?: row.status
            updated = updated.copy(
                status = workflow.afterKitchenEdit(OrderStatus.valueOf(original), changed).name,
                kitchenBaseline = baseline.takeIf { changed },
                statusBeforeEdit = original.takeIf { changed },
            )
        }
        if (row.paymentStatus == PaymentStatus.Partial.name && row.partialPaid != null) {
            val current = requireNotNull(dao.read(orderId))
            val totals = current.guests.associate { group ->
                group.guest.label to group.rows.sumOf { it.line.quantity * it.line.unitPrice }
            }
            val covered = current.payments.groupBy { it.guest }.mapValues { (_, rows) ->
                rows.sumOf { it.cash + it.card + it.discount }
            }
            if (covered.any { (guest, amount) -> (totals[guest] ?: 0L) < amount }) throw BelowPaidAmount()
            val total = totals.values.sum() - current.payments.sumOf { it.discount }
            if (total < row.partialPaid) throw BelowPaidAmount()
            if (total == row.partialPaid) {
                val next = updated.workflow().afterPayment(complete = true)
                updated = updated.copy(
                    paymentStatus = PaymentStatus.Paid.name, partialPaid = null,
                    status = next.name,
                    closedAt = if (next.historical) System.currentTimeMillis() else null,
                ).withoutPaidKitchenDraft()
            }
        }
        if (updated != row) dao.updateOrder(updated)
        if (before != null && action != null && before != dao.read(orderId)) {
            database.record(actor, orderId, action)
            if (updated.status != row.status) database.record(actor, orderId, "STATUS_${updated.status}")
        }
        result
    }

    // Возвращаем актуальный заказ гостя, если его удаление ещё нужно подтвердить.
    suspend fun removeGuest(number: Long, confirmed: Guest? = null): Guest? = edit("GUEST_REMOVE") {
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
        edit("GUEST_PROFILE", affectsKitchen = false) {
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

    suspend fun selectType(type: OrderType) = edit("ORDER_TYPE_${type.name}") { dao.setTakeaway(orderId, type == OrderType.Takeaway) }
    suspend fun selectTable(number: Int) = edit("TABLE_$number") { dao.selectTable(orderId, number) }
    suspend fun addGuest() = edit("GUEST_ADD", affectsKitchen = false) { dao.addGuest(orderId) }
    suspend fun select(number: Long) = edit(null, affectsKitchen = false) { dao.select(orderId, number) }
    suspend fun remove(id: String) = edit("LINE_REMOVE") { dao.remove(orderId, id) }

    suspend fun add(dishId: String, name: String, price: Long) =
        configure(OrderLine("", dishId, name, price))

    // Идентификатор пуст только у новой позиции. Правка применяется ко всей строке.
    suspend fun configure(line: OrderLine) = edit(if (line.id.isEmpty()) "LINE_ADD" else "LINE_EDIT") {
        val current = dao.currentGuest(orderId)
        val guest = current.guest.number
        val lines = current.toModel().lines
        val previous = lines.find { it.id == line.id }
        if (line.id.isNotEmpty() && previous == null) return@edit
        val updated = line.copy(quantity = previous?.quantity ?: 1)
        val match = lines.find { it.id != line.id && it.canMergeWith(updated) }
        if (match != null) {
            if (previous != null) dao.remove(orderId, previous.id)
            dao.save(match.copy(quantity = match.quantity + updated.quantity).toRow(guest))
        } else {
            val position = updated.copy(id = previous?.id ?: UUID.randomUUID().toString())
            dao.save(position.toRow(guest))
            if (previous != null) dao.clearModifiers(position.id)
            dao.saveModifiers(position.modifiers.mapIndexed { index, item ->
                LineModifierRow(position.id, item.optionId, item.title, item.priceDelta, item.count,
                    item.excluded, item.isDefault, index)
            })
        }
    }

    suspend fun change(id: String, delta: Int) = edit("LINE_QUANTITY") {
        val row = dao.find(orderId, id) ?: return@edit
        val updated = row.toModel().changeQuantity(delta)
        if (updated == null) dao.remove(orderId, id) else dao.save(updated.toRow(row.guestNumber))
    }
}

private fun GuestWithLines.toModel() = Guest(
    guest.label, rows.map(LineWithModifiers::toModel), profile?.let { "${it.firstName} ${it.lastName}".trim() },
)

private fun LineWithModifiers.toModel() = line.toModel().copy(
    modifiers = modifiers.sortedBy { it.position }.map {
        LineModifier(it.optionId, it.title, it.priceDelta, it.count, it.excluded, it.isDefault)
    },
)

private fun LineRow.toModel() = OrderLine(id, dishId, name, unitPrice, quantity, comment = comment)

private fun OrderLine.toRow(guest: Long) = LineRow(guest, id, dishId, name, unitPrice, quantity, comment)
