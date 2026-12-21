package com.example.gastroflow.pos.database.dao

import androidx.room.*
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.tables.OrderRow
import com.example.gastroflow.pos.database.tables.PaymentRow
import com.example.gastroflow.pos.database.tables.GuestProfileRow
import com.example.gastroflow.pos.database.tables.GuestProfileLink
import kotlinx.coroutines.flow.Flow

data class ProfileName(val firstName: String, val lastName: String)

data class GuestWithLines(
    @Embedded val guest: GuestRow,
    @Relation(parentColumn = "number", entityColumn = "guestNumber")
    val rows: List<LineRow>,
    @Relation(
        parentColumn = "number", entityColumn = "id", entity = GuestProfileRow::class,
        associateBy = Junction(GuestProfileLink::class, parentColumn = "guestNumber", entityColumn = "profileId"),
        projection = ["firstName", "lastName"],
    )
    val profile: ProfileName?,

)

data class OrderWithGuests(
    @Embedded val order: OrderRow,
    @Relation(parentColumn = "id", entityColumn = "orderId", entity = GuestRow::class)
    val guests: List<GuestWithLines>,
    @Relation(parentColumn = "id", entityColumn = "orderId")
    val payments: List<PaymentRow>,
)

@Dao
abstract class OrderDao {
    @Query("SELECT * FROM guest_profiles ORDER BY id DESC")
    abstract suspend fun profiles(): List<GuestProfileRow>

    @Insert
    abstract suspend fun insertProfile(profile: GuestProfileRow): Long

    @Upsert
    abstract suspend fun linkProfile(link: GuestProfileLink)

    @Query("DELETE FROM guest_profile_links WHERE guestNumber = :guest")
    abstract suspend fun unlinkProfile(guest: Long)

    @Insert
    abstract suspend fun insertPayment(payment: PaymentRow)

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    abstract suspend fun read(id: Int): OrderWithGuests?

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :id")
    abstract fun observe(id: Int): Flow<OrderWithGuests?>

    @Transaction
    @RawQuery
    abstract suspend fun batch(query: SupportSQLiteQuery): List<OrderWithGuests>

    @Query("SELECT DISTINCT employee FROM orders WHERE closedAt IS NOT NULL AND employee != '' ORDER BY employee")
    abstract fun employees(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM guests JOIN order_lines ON guestNumber = number WHERE orderId = :id)")
    abstract suspend fun hasItems(id: Int): Boolean

    // Сравниваем блюда по гостям и количеству. UUID строки меняется при повторном добавлении.
    @Query("""
        SELECT COALESCE(group_concat(label || ':' || hex(dishId) || ':' || qty, ','), '')
        FROM (
            SELECT g.label, l.dishId, SUM(l.quantity) AS qty
            FROM guests g JOIN order_lines l ON l.guestNumber = g.number
            WHERE g.orderId = :id
            GROUP BY g.label, l.dishId ORDER BY g.label, l.dishId
        )
    """)
    abstract suspend fun kitchenItems(id: Int): String

    @Query("SELECT * FROM orders WHERE id = :id")
    abstract suspend fun findOrder(id: Int): OrderRow?

    @Query("SELECT MAX(id) FROM orders")
    abstract suspend fun lastNumber(): Int?

    @Insert
    abstract suspend fun insertOrder(row: OrderRow)

    @Update
    abstract suspend fun updateOrder(row: OrderRow)

    @Query("UPDATE orders SET takeaway = :takeaway WHERE id = :id")
    abstract suspend fun setTakeaway(id: Int, takeaway: Boolean)

    @Query("UPDATE orders SET tableNumber = :number WHERE id = :id AND takeaway = 0")
    abstract suspend fun selectTable(id: Int, number: Int)

    @Query("""SELECT id FROM orders WHERE closedAt IS NULL AND paymentStatus = 'Unpaid' AND NOT EXISTS
        (SELECT 1 FROM guests JOIN order_lines ON guestNumber = number WHERE orderId = orders.id)""")
    abstract suspend fun emptyOrders(): List<Int>

    @Query("DELETE FROM guests WHERE orderId = :id")
    abstract suspend fun clearGuests(id: Int)

    @Query("DELETE FROM orders WHERE id = :id")
    abstract suspend fun deleteOrder(id: Int)

    @Insert
    abstract suspend fun insertGuest(guest: GuestRow): Long

    @Query("SELECT label FROM guests WHERE orderId = :id ORDER BY number")
    abstract suspend fun guestNumbers(id: Int): List<Long>

    @Transaction
    @Query("SELECT * FROM guests WHERE orderId = :id AND selected = 1")
    abstract suspend fun currentGuest(id: Int): GuestWithLines

    @Query("DELETE FROM guests WHERE number = :number")
    abstract suspend fun deleteGuest(number: Long)

    @Query("""
        UPDATE guests SET selected = (label = :number)
        WHERE orderId = :id AND (:number = 0 OR EXISTS
            (SELECT 1 FROM guests WHERE orderId = :id AND label = :number))
    """)
    abstract suspend fun select(id: Int, number: Long)

    @Transaction
    open suspend fun addGuest(id: Int) {
        select(id, 0)
        insertGuest(GuestRow(orderId = id, label = (guestNumbers(id).lastOrNull() ?: 0L) + 1))
    }

    @Query("SELECT number FROM guests WHERE orderId = :id AND selected = 1")
    abstract suspend fun selected(id: Int): Long

    @Query("SELECT * FROM order_lines WHERE guestNumber = :guest AND dishId = :dish AND unitPrice = :price AND name = :name LIMIT 1")
    abstract suspend fun matching(guest: Long, dish: String, name: String, price: Long): LineRow?

    @Query("SELECT * FROM order_lines WHERE id = :id AND guestNumber IN (SELECT number FROM guests WHERE orderId = :orderId)")
    abstract suspend fun find(orderId: Int, id: String): LineRow?

    @Upsert
    abstract suspend fun save(row: LineRow)

    @Query("DELETE FROM order_lines WHERE id = :id AND guestNumber IN (SELECT number FROM guests WHERE orderId = :orderId)")
    abstract suspend fun remove(orderId: Int, id: String)
}
