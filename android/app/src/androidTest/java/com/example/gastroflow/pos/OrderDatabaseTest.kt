package com.example.gastroflow.pos

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.entities.order.model.OrderType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.UUID

class OrderDatabaseTest {
    private suspend fun OrderRepository.current(id: Int = 148) = orders.first().single { it.number == id }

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
            assertEquals(false, store.orders.first().any { it.number == empty })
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
