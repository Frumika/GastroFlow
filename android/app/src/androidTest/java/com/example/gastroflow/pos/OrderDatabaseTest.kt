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
                val repository = OrderRepository(db)
                repository.initialize()
                repeat(2) { repository.add("coffee", "Кофе", 24_000) }
                repository.add("coffee", "Кофе", 25_000)
                repository.addGuest()
                assertEquals(OrderType.DineIn, repository.order.first().type)
                repository.selectTable(17)
                repository.selectType(OrderType.Takeaway)
                repository.selectTable(3)
                repository.add("coffee", "Кофе", 24_000)
            }
            withDatabase { db ->
                val repository = OrderRepository(db)
                repository.initialize()
                assertEquals(OrderType.Takeaway, repository.order.first().type)
                repository.selectType(OrderType.DineIn)
                val order = repository.order.first()
                assertEquals(OrderType.DineIn, order.type)
                assertEquals(2L, order.selected)
                assertEquals(17, order.tableNumber)
                assertEquals(97_000L, order.total)
                assertEquals(2, order.guests.first().lines.size)
                val line = requireNotNull(order.guest).lines.single()
                repository.change(line.id, 1)
                assertEquals(121_000L, repository.order.first().total)
                repository.remove(line.id)
                assertEquals(73_000L, repository.order.first().total)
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
            val repository = OrderRepository(db)
            repository.initialize()
            repository.add("coffee", "Кофе", 24_000)
            repository.addGuest()
            repository.addGuest()
            repository.add("tea", "Чай", 15_000)
            repository.select(2)
            assertEquals(null, repository.removeGuest(2))
            assertEquals(3L, repository.order.first().selected)
            repository.select(1)
            val pending = requireNotNull(repository.removeGuest(1))
            assertEquals(39_000L, repository.order.first().total)
            repository.add("coffee", "Кофе", 24_000)
            val updated = requireNotNull(repository.removeGuest(1, pending))
            assertEquals(48_000L, updated.total)
            repository.select(3)
            repository.removeGuest(1, updated)
            assertEquals(2, repository.order.first().guests.size)
            repository.select(1)
            repository.removeGuest(1, updated)
            repository.initialize()
            val remaining = repository.order.first()
            assertEquals(3L, remaining.guests.single().number)
            assertEquals(3L, remaining.selected)
            assertEquals(15_000L, remaining.total)
            repository.removeGuest(3, remaining.guest)
            val empty = repository.order.first()
            assertEquals(0L, empty.total)
            assertEquals(empty.guests.single().number, empty.selected)
            repository.add("tea", "Чай", 15_000)
            assertEquals(15_000L, repository.order.first().total)
        } finally {
            db.close()
        }
    }
}
