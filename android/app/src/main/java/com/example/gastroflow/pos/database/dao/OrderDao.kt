package com.example.gastroflow.pos.database.dao

import androidx.room.*
import com.example.gastroflow.pos.database.tables.GuestRow
import com.example.gastroflow.pos.database.tables.LineRow
import com.example.gastroflow.pos.database.tables.OrderDraftRow
import kotlinx.coroutines.flow.Flow

data class GuestWithLines(
    @Embedded val guest: GuestRow,
    @Relation(parentColumn = "number", entityColumn = "guestNumber")
    val rows: List<LineRow>,
)

@Dao
abstract class OrderDao {
    @Query("SELECT * FROM order_draft WHERE id = 1")
    abstract fun observeDraft(): Flow<OrderDraftRow?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertDraft(draft: OrderDraftRow)

    @Query("UPDATE order_draft SET takeaway = :takeaway WHERE id = 1")
    abstract suspend fun setTakeaway(takeaway: Boolean)

    @Query("UPDATE order_draft SET tableNumber = :number WHERE id = 1 AND takeaway = 0")
    abstract suspend fun selectTable(number: Int)

    @Transaction
    @Query("SELECT * FROM guests ORDER BY number")
    abstract fun observe(): Flow<List<GuestWithLines>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertGuest(guest: GuestRow)

    @Query("SELECT number FROM guests ORDER BY number")
    abstract suspend fun guestNumbers(): List<Long>

    @Transaction
    @Query("SELECT * FROM guests WHERE number = :number AND selected = 1")
    abstract suspend fun currentGuest(number: Long): GuestWithLines?

    @Query("DELETE FROM guests WHERE number = :number")
    abstract suspend fun deleteGuest(number: Long)

    @Query("""
        UPDATE guests SET selected = (number = :number)
        WHERE :number = 0 OR EXISTS (SELECT 1 FROM guests WHERE number = :number)
    """)
    abstract suspend fun select(number: Long)

    @Transaction
    open suspend fun addGuest() {
        select(0)
        insertGuest(GuestRow())
    }

    @Query("SELECT number FROM guests WHERE selected = 1")
    abstract suspend fun selected(): Long

    @Query("SELECT * FROM order_lines WHERE guestNumber = :guest AND dishId = :dish AND unitPrice = :price AND name = :name LIMIT 1")
    abstract suspend fun matching(guest: Long, dish: String, name: String, price: Long): LineRow?

    @Query("SELECT * FROM order_lines WHERE id = :id")
    abstract suspend fun find(id: String): LineRow?

    @Upsert
    abstract suspend fun save(row: LineRow)

    @Query("DELETE FROM order_lines WHERE id = :id")
    abstract suspend fun remove(id: String)
}
