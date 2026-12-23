package com.example.gastroflow.pos.database.dao

import androidx.room.*
import com.example.gastroflow.pos.database.tables.*
import kotlinx.coroutines.flow.Flow

data class RegisterInfo(val venueName: String, val registerName: String)

@Dao
interface RegisterDao {
    @Query("""SELECT v.name AS venueName, r.name AS registerName
        FROM registers r JOIN venues v ON v.id = r.venueId WHERE r.id = :registerId""")
    fun observeRegister(registerId: Long): Flow<RegisterInfo?>
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertVenue(venue: VenueRow)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRegister(register: RegisterRow): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTables(tables: List<DiningTableRow>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEmployees(employees: List<EmployeeRow>)

    @Query("SELECT * FROM employees WHERE id = :id")
    suspend fun employee(id: Long): EmployeeRow?

    @Query("UPDATE employees SET darkTheme = :dark WHERE id = :id")
    suspend fun setDark(id: Long, dark: Boolean)

    @Query("SELECT * FROM shifts WHERE registerId = :registerId AND closedAt IS NULL LIMIT 1")
    suspend fun openShift(registerId: Long): ShiftRow?

    @Insert
    suspend fun insertShift(shift: ShiftRow): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun joinShift(link: ShiftEmployeeRow)

    @Query("UPDATE shifts SET closedAt = :now WHERE id = :id AND closedAt IS NULL")
    suspend fun close(id: Long, now: Long): Int

    @Query("""SELECT number FROM dining_tables JOIN registers USING(venueId)
        WHERE registers.id = :registerId AND number BETWEEN 1 AND $DEMO_TABLE_COUNT ORDER BY number""")
    fun tables(registerId: Long): Flow<List<Int>>

    @Query("""SELECT number FROM dining_tables JOIN registers USING(venueId)
        WHERE registers.id = :registerId AND number BETWEEN 1 AND $DEMO_TABLE_COUNT ORDER BY number != :preferred, number LIMIT 1""")
    suspend fun defaultTable(registerId: Long, preferred: Int): Int?

    @Insert
    suspend fun log(row: ActionRow)

    @Query("SELECT * FROM action_log WHERE orderId = :id ORDER BY id")
    fun history(id: Int): Flow<List<ActionRow>>
}
