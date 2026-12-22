package com.example.gastroflow.pos.database.dao

import androidx.room.*
import com.example.gastroflow.pos.database.tables.LineModifierRow
import androidx.sqlite.db.SupportSQLiteQuery
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.tables.OrderRow
import com.example.gastroflow.pos.database.tables.PaymentRow
import com.example.gastroflow.pos.database.tables.GuestProfileRow
import com.example.gastroflow.pos.database.tables.GuestProfileLink
import kotlinx.coroutines.flow.Flow

data class ProfileName(val firstName: String, val lastName: String)

data class LineWithModifiers(
    @Embedded val line: LineRow,
    @Relation(parentColumn = "id", entityColumn = "lineId")
    val modifiers: List<LineModifierRow>,
)

data class GuestWithLines(
    @Embedded val guest: GuestRow,
    @Relation(parentColumn = "number", entityColumn = "guestNumber", entity = LineRow::class)
    val rows: List<LineWithModifiers>,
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

    @Query("""SELECT trim(name || ' ' || surname) AS employee FROM employees
        UNION SELECT employee FROM orders WHERE closedAt IS NOT NULL AND employee != ''
        ORDER BY employee""")
    abstract fun employees(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM guests JOIN order_lines ON guestNumber = number WHERE orderId = :id)")
    abstract suspend fun hasItems(id: Int): Boolean

    @Insert
    abstract suspend fun saveModifiers(rows: List<LineModifierRow>)

    @Query("DELETE FROM line_modifiers WHERE lineId = :lineId")
    abstract suspend fun clearModifiers(lineId: String)

    // Для активных строк, созданных до появления модификаторов, фиксируем стандартную порцию.
    @Query("""
        INSERT OR IGNORE INTO line_modifiers(lineId, optionId, title, priceDelta, count, excluded, isDefault, position)
        SELECT l.id, opt.id, opt.title, 0, 1, 0, 1, 0
        FROM order_lines l JOIN guests g ON g.number = l.guestNumber
        JOIN orders o ON o.id = g.orderId
        JOIN modifier_groups mg ON mg.dishId = l.dishId AND mg.kind = 'Size'
        JOIN modifier_options opt ON opt.groupId = mg.id AND opt.isDefault = 1
        WHERE o.closedAt IS NULL AND NOT EXISTS (SELECT 1 FROM line_modifiers m WHERE m.lineId = l.id)
    """)
    abstract suspend fun seedSizes()

    @Query("SELECT * FROM orders WHERE id = :id")
    abstract suspend fun findOrder(id: Int): OrderRow?

    // Удалённые черновики тоже имеют историю. Не переиспользуем их номера.
    @Query("""SELECT MAX(id) FROM (
        SELECT MAX(id) AS id FROM orders UNION ALL SELECT MAX(orderId) FROM action_log
    )""")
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

    @Query("SELECT * FROM order_lines WHERE id = :id AND guestNumber IN (SELECT number FROM guests WHERE orderId = :orderId)")
    abstract suspend fun find(orderId: Int, id: String): LineRow?

    @Upsert
    abstract suspend fun save(row: LineRow)

    @Query("DELETE FROM order_lines WHERE id = :id AND guestNumber IN (SELECT number FROM guests WHERE orderId = :orderId)")
    abstract suspend fun remove(orderId: Int, id: String)
}
