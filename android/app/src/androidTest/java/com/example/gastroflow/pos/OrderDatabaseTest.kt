package com.example.gastroflow.pos

import androidx.room.Room
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.pages.order.model.ModifierDraft
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import com.example.gastroflow.pos.entities.order.model.OrderColumn
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import com.example.gastroflow.pos.entities.order.model.OrderStatus
import com.example.gastroflow.pos.entities.order.model.OrderType
import com.example.gastroflow.pos.entities.order.model.Payment
import com.example.gastroflow.pos.entities.order.model.PaymentRequest
import com.example.gastroflow.pos.entities.order.model.PaymentStatus
import java.time.LocalDate
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Test

class OrderDatabaseTest {
    private suspend fun OrderRepository.current(id: Int = 148) = requireNotNull(observe(id).first())

    @Test
    fun modifiersPersistMergeAndChangeKitchenState() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val menu = MenuRepository(db.menu())
            menu.seed()
            val store = OrderRepository(db)
            store.initialize()
            val id = store.create("Кассир")
            val editor = store.editor(id)
            val draft = ModifierDraft(menu.dishes("Все").first().first { it.id == "burger" })
            val onion = draft.dish.groups.flatMap { it.options }.single { it.title == "Лук" }
            val changed = draft.select(onion.id, 1)
            editor.configure(draft.toLine())
            repeat(2) { editor.configure(changed.toLine()) }
            val lines = store.current(id).guest!!.lines
            assertEquals(2, lines.size)
            val edited = lines.single { it.quantity == 2 }
            assertEquals(changed.toLine().copy(id = edited.id, quantity = 2), edited)
            store.advance(store.current(id))
            editor.configure(ModifierDraft(draft.dish, edited).select(onion.id, 1).toLine())
            val merged = store.current(id)
            assertEquals(3, merged.guest!!.lines.single().quantity)
            assertEquals(true, merged.kitchenChanges)
            assertEquals(117_000L, merged.total)
        } finally {
            db.close()
        }
    }

    @Test
    fun payingEditedOrderAllowsMarkingReadyWithoutResending() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            for (id in listOf(145, 140, 141)) {
                val editor = store.editor(id)
                val split = id == 145
                if (split) editor.addGuest()
                editor.add("tea", "Чай", 15_000)
                val edited = store.current(id)
                assertEquals(true, edited.kitchenChanges)
                if (split) {
                    assertEquals(false, store.pay(edited, PaymentRequest(2, 0, Payment.Card, 0))?.complete)
                    assertEquals(true, store.current(id).kitchenChanges)
                }
                val payment = PaymentRequest(null, 0, Payment.Card, 0)
                assertEquals(true, store.pay(store.current(id), payment)?.complete)
                val paidRow = requireNotNull(db.order().findOrder(id))
                assertEquals(null, paidRow.kitchenBaseline)
                assertEquals(null, paidRow.statusBeforeEdit)
                if (id == 141) {
                    // Старые версии сохраняли черновик после полной оплаты.
                    db.order().updateOrder(paidRow.copy(kitchenBaseline = "old", statusBeforeEdit = "Issued"))
                }
                val paid = OrderRepository(db).current(id)
                assertEquals(OrderStatus.Cooking, paid.status)
                assertEquals(false, paid.kitchenChanges)
                store.advance(paid)
                assertEquals(OrderStatus.Ready, store.current(id).status)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun guestProfilesSurviveRemovalAndCanBeReusedWithoutMovingItems() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            val id = store.create("Кассир")
            val editor = store.editor(id)
            editor.add("tea", "Чай", 15_000)
            editor.addGuest()
            editor.add("juice", "Сок", 12_000)
            store.advance(store.current(id))
            val draft = NewGuestProfile(" Мария ", "", "+7 900 123-45-67")
            assertEquals(false, editor.setProfile(1, null, draft))
            assertEquals(0, store.profiles().size)
            assertEquals(true, editor.setProfile(2, null, draft))
            val named = store.current(id)
            assertEquals(listOf("Гость 1", "Мария"), named.guests.map { it.displayName })
            assertEquals(27_000L, named.total)
            assertEquals(false, named.kitchenChanges)
            val profile = store.profiles().single()
            editor.setProfile(2, null)
            assertEquals("Гость 2", store.current(id).guest?.displayName)
            editor.setProfile(2, profile.id)
            editor.removeGuest(2, store.current(id).guest)
            val next = store.create("Кассир")
            store.editor(next).setProfile(1, profile.id)
            assertEquals("Мария", store.current(next).guest?.displayName)
            assertEquals(listOf(profile), store.profiles())
        } finally {
            db.close()
        }
    }

    @Test
    fun guestPaymentsAreAtomicAndRejectStaleRequests() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            val id = store.create("Кассир")
            val editor = store.editor(id)
            editor.add("tea", "Чай", 15_000)
            editor.addGuest()
            editor.add("cake", "Торт", 25_000)
            val initial = store.current(id)
            val request = PaymentRequest(1, 1_500, Payment.Card, 0)
            assertEquals(false, store.pay(initial, request)?.complete)
            assertEquals(null, store.pay(initial, request))
            val partial = OrderRepository(db).current(id)
            assertEquals(25_000L, partial.balance)
            assertEquals(13_500L, partial.partialPaid)
            assertEquals(null, store.pay(partial, request))
            store.cancel(id)
            assertEquals(partial, store.current(id))
            assertEquals(true, runCatching { editor.remove(initial.guests.first().lines.single().id) }.isFailure)
            val rest = PaymentRequest(null, 0, Payment.Cash, 30_000)
            assertEquals(true, store.pay(partial, rest)?.complete)
            val paid = store.current(id)
            assertEquals(Payment.Mixed, paid.payment)
            assertEquals(PaymentStatus.Paid, paid.paymentStatus)
            assertEquals(38_500, paid.netTotal)
            assertEquals(2, paid.receipts.size)
            assertEquals(null, store.pay(paid, rest))
        } finally {
            db.close()
        }
    }

    @Test
    fun kitchenChangesSurviveReopeningAndUndoRestoresPreviousStage() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            for (id in listOf(145, 140, 141)) {
                val editor = store.editor(id)
                val before = store.current(id)
                assertEquals(false, before.canSendToKitchen)
                editor.addGuest()
                editor.select(1)
                assertEquals(false, store.current(id).canSendToKitchen)
                val line = before.guests.first().lines.first()
                editor.change(line.id, 1)
                assertEquals(true, store.current(id).canSendToKitchen)
                editor.change(line.id, -1)
                assertEquals(before.status, store.current(id).status)
                assertEquals(false, store.current(id).canSendToKitchen)
                editor.add("tea", "Чай", 15_000)
                val changed = OrderRepository(db).current(id)
                assertEquals(true, changed.canSendToKitchen)
                assertEquals(OrderStatus.Cooking, changed.status)
                store.placeWithoutPayment(id)
                val placed = store.current(id)
                assertEquals(OrderStatus.Placed, placed.status)
                assertEquals(false, placed.kitchenChanges)
                assertEquals(changed.paymentStatus, placed.paymentStatus)
                store.advance(placed)
                val sent = store.current(id)
                assertEquals(OrderStatus.Cooking, sent.status)
                assertEquals(false, sent.canSendToKitchen)
                assertEquals(before.count + 1, sent.count)
                store.advance(changed)
                assertEquals(OrderStatus.Cooking, store.current(id).status)
            }
        } finally {
            db.close()
        }
    }

    @Test
    fun detailActionsRespectPaymentAndPreparation() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            for (id in listOf(144, 139)) {
                val before = store.current(id)
                store.editor(id).add("tea", "Чай", 15_000)
                store.cancel(id)
                assertEquals(before, store.current(id))
            }
            store.advance(store.current(147))
            assertEquals(OrderStatus.Cooking, store.current(147).status)
            store.editor(147).add("tea", "Чай", 15_000)
            assertEquals(OrderStatus.Cooking, store.current(147).status)
            store.cancel(147)
            assertEquals(OrderStatus.Cancelled, store.current(147).status)
            val partial = store.current(129)
            assertEquals(24_000L, partial.balance)
            val line = partial.guests.single().lines.single()
            val removal = runCatching { store.editor(129).remove(line.id) }
            assertEquals(true, removal.isFailure)
            assertEquals(partial, store.current(129))
            store.editor(129).change(line.id, -1)
            assertEquals(PaymentStatus.Paid, store.current(129).paymentStatus)
        } finally {
            db.close()
        }
    }

    @Test
    fun paymentFiltersAreExclusiveAndEmptyCancellationLeavesNoRecord() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            val limit = MutableStateFlow(24)
            for (status in PaymentStatus.entries) {
                val rows = store.list(OrderFilter(false, paymentStatus = status), limit).first().rows
                assertEquals(true, rows.isNotEmpty())
                assertEquals(setOf(status), rows.map { it.paymentStatus }.toSet())
            }
            val id = store.create("Анна")
            val editor = store.editor(id)
            editor.add("tea", "Чай", 15_000)
            editor.remove(store.current(id).guests.single().lines.single().id)
            editor.addGuest()
            store.cancel(id)
            assertEquals(null, store.observe(id).first())
            assertEquals(true, store.list(OrderFilter(true, query = id.toString()), limit).first().rows.isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun listLoadsMoreAndCheckoutMovesOrdersBetweenLists() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            val active = OrderFilter(false, LocalDate.now().minusDays(10))
            val limit = MutableStateFlow(4)
            val sizes = mutableListOf<Int>()
            withTimeout(5000) {
                store.list(active, limit).take(3).collect {
                    sizes.add(it.rows.size)
                    assertEquals(it.rows.size, it.rows.distinctBy { row -> row.number }.size)
                    limit.value += 4
                }
            }
            assertEquals(listOf(4, 8, 10), sizes)
            val first = store.create("Анна")
            store.editor(first).add("tea", "Чай", 15_000)
            store.placeWithoutPayment(first)
            val placed = store.current(first)
            assertEquals(OrderStatus.Placed, placed.status)
            assertEquals(PaymentStatus.Unpaid, placed.paymentStatus)
            assertEquals(15_000L, placed.balance)
            assertEquals(emptyList<Any>(), placed.receipts)
            assertEquals(null, placed.closedAt)
            store.advance(placed)
            assertEquals(OrderStatus.Cooking, store.current(first).status)
            val second = store.create("Анна")
            store.editor(second).add("coffee", "Кофе", 24_000)
            store.cancel(second)
            val rows = store.list(active.toggle(OrderColumn.Amount), limit).first().rows
            assertEquals(rows.sortedByDescending { it.total }, rows)
            assertEquals(false, rows.any { it.number == second })
            val history = OrderFilter(true, query = second.toString(), employee = "Анна")
            assertEquals(OrderStatus.Cancelled, store.list(history, limit).first().rows.single().status)
            assertEquals(true, store.list(history.copy(date = active.date), limit).first().rows.isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun activeOrdersKeepSeparateGuestsLinesAndTables() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            val first = store.create("Анна")
            val editor = store.editor(first)
            editor.add("tea", "Чай", 15_000)
            editor.selectTable(7)
            editor.addGuest()
            val second = store.create("Илья")
            val other = store.editor(second)
            other.add("coffee", "Кофе", 24_000)
            other.selectType(OrderType.Takeaway)
            other.remove(store.current(first).guests.first().lines.single().id)
            editor.add("tea", "Чай", 15_000)
            assertEquals(30_000L, store.current(first).total)
            assertEquals(7, store.current(first).tableNumber)
            assertEquals(2L, store.current(first).selected)
            assertEquals(1L, store.current(second).selected)
            assertEquals(OrderType.Takeaway, store.current(second).type)
            assertEquals(24_000L, store.current(second).total)
            val empty = store.create("Анна")
            store.create("Анна")
            assertEquals(null, store.observe(empty).first())
        } finally {
            db.close()
        }
    }

    @Test
    fun draftSurvivesReopeningAndKeepsSeparateGuestsAndPrices() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val file = "test-${UUID.randomUUID()}.db"
        suspend fun withDatabase(block: suspend (PosDatabase) -> Unit) {
            val db = Room.databaseBuilder(context, PosDatabase::class.java, file).build()
            try {
                block(db)
            } finally {
                db.close()
            }
        }
        try {
            withDatabase { db ->
                val store = OrderRepository(db)
                store.initialize()
                val repository = store.editor(store.create("Анна Котова"))
                repeat(2) { repository.add("coffee", "Кофе", 24_000) }
                repository.add("coffee", "Кофе", 25_000)
                repository.addGuest()
                assertEquals(OrderType.DineIn, store.current().type)
                repository.selectTable(17)
                repository.selectType(OrderType.Takeaway)
                repository.selectTable(3)
                repository.add("coffee", "Кофе", 24_000)
            }
            withDatabase { db ->
                val store = OrderRepository(db)
                store.initialize()
                val repository = store.editor(148)
                assertEquals(OrderType.Takeaway, store.current().type)
                repository.selectType(OrderType.DineIn)
                val order = store.current()
                assertEquals(OrderType.DineIn, order.type)
                assertEquals(2L, order.selected)
                assertEquals(17, order.tableNumber)
                assertEquals(97_000L, order.total)
                assertEquals(2, order.guests.first().lines.size)
                val line = requireNotNull(order.guest).lines.single()
                repository.change(line.id, 1)
                assertEquals(121_000L, store.current().total)
                repository.remove(line.id)
                assertEquals(73_000L, store.current().total)
            }
        } finally {
            context.deleteDatabase(file)
        }
    }

    @Test
    fun guestRemovalIsAtomicAndDoesNotRestoreDeletedGuests() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        try {
            val store = OrderRepository(db)
            store.initialize()
            val repository = store.editor(store.create("Анна Котова"))
            repository.add("coffee", "Кофе", 24_000)
            repository.addGuest()
            repository.addGuest()
            repository.add("tea", "Чай", 15_000)
            repository.select(2)
            assertEquals(null, repository.removeGuest(2))
            assertEquals(3L, store.current().selected)
            repository.select(1)
            val pending = requireNotNull(repository.removeGuest(1))
            assertEquals(39_000L, store.current().total)
            repository.add("coffee", "Кофе", 24_000)
            val updated = requireNotNull(repository.removeGuest(1, pending))
            assertEquals(48_000L, updated.total)
            repository.select(3)
            repository.removeGuest(1, updated)
            assertEquals(2, store.current().guests.size)
            repository.select(1)
            repository.removeGuest(1, updated)
            store.initialize()
            val remaining = store.current()
            assertEquals(3L, remaining.guests.single().number)
            assertEquals(3L, remaining.selected)
            assertEquals(15_000L, remaining.total)
            repository.removeGuest(3, remaining.guest)
            val empty = store.current()
            assertEquals(0L, empty.total)
            assertEquals(empty.guests.single().number, empty.selected)
            repository.add("tea", "Чай", 15_000)
            assertEquals(15_000L, store.current().total)
        } finally {
            db.close()
        }
    }
}
