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
}
