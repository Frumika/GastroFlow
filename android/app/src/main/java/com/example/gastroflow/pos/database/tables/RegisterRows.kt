package com.example.gastroflow.pos.database.tables

import androidx.room.*

@Entity(tableName = "employees")
data class EmployeeRow(
    @PrimaryKey val id: Long,
    val name: String,
    val surname: String,
    val role: String,
    val darkTheme: Boolean = false,
)

@Entity(tableName = "venues")
data class VenueRow(@PrimaryKey val id: Long, val name: String)

@Entity(tableName = "registers", indices = [Index("venueId")],
    foreignKeys = [ForeignKey(VenueRow::class, ["id"], ["venueId"])])
data class RegisterRow(@PrimaryKey val id: Long, val venueId: Long, val name: String)

@Entity(tableName = "dining_tables", indices = [Index("venueId")],
    foreignKeys = [ForeignKey(VenueRow::class, ["id"], ["venueId"])])
data class DiningTableRow(@PrimaryKey val number: Int, val venueId: Long)

@Entity(tableName = "shifts", indices = [Index("registerId")],
    foreignKeys = [ForeignKey(RegisterRow::class, ["id"], ["registerId"])])
data class ShiftRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val registerId: Long,
    val openedAt: Long,
    val closedAt: Long? = null,
)

@Entity(tableName = "shift_employees", primaryKeys = ["shiftId", "employeeId"],
    indices = [Index("employeeId")], foreignKeys = [
        ForeignKey(ShiftRow::class, ["id"], ["shiftId"]),
        ForeignKey(EmployeeRow::class, ["id"], ["employeeId"]),
    ])
data class ShiftEmployeeRow(val shiftId: Long, val employeeId: Long)

// Номер заказа остаётся в журнале даже после удаления пустого черновика.
@Entity(tableName = "action_log", indices = [Index("shiftId", "employeeId"), Index("orderId")],
    foreignKeys = [ForeignKey(ShiftEmployeeRow::class, ["shiftId", "employeeId"], ["shiftId", "employeeId"])])
data class ActionRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shiftId: Long,
    val employeeId: Long,
    val action: String,
    val orderId: Int? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

const val DEMO_TABLE_COUNT = 10
const val LOCAL_REGISTER = 1L
