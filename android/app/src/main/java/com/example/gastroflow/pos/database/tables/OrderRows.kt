package com.example.gastroflow.pos.database.tables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "orders", indices = [Index("employeeId"), Index("shiftId")],
    foreignKeys = [
        ForeignKey(EmployeeRow::class, ["id"], ["employeeId"]),
        ForeignKey(ShiftRow::class, ["id"], ["shiftId"]),
    ])
data class OrderRow(
    @PrimaryKey val id: Int,
    val tableNumber: Int,
    @ColumnInfo(defaultValue = "0") val createdAt: Long,
    @ColumnInfo(defaultValue = "''") val employee: String,
    @ColumnInfo(defaultValue = "'Open'") val status: String = "Open",
    val payment: String? = null,
    @ColumnInfo(defaultValue = "'Unpaid'") val paymentStatus: String = "Unpaid",
    val partialPaid: Long? = null,
    val kitchenBaseline: String? = null,
    val statusBeforeEdit: String? = null,
    val closedAt: Long? = null,
    @ColumnInfo(defaultValue = "0") val takeaway: Boolean = false,
    val employeeId: Long? = null,
    val shiftId: Long? = null,
)

@Entity(tableName = "guests", indices = [Index("orderId")])
data class GuestRow(
    @PrimaryKey(autoGenerate = true) val number: Long = 0,
    @ColumnInfo(defaultValue = "148") val orderId: Int,
    @ColumnInfo(defaultValue = "1") val label: Long = 1,
    val selected: Boolean = true,
)

@Entity(
    tableName = "order_lines",
    primaryKeys = ["id"],
    foreignKeys = [ForeignKey(
        entity = GuestRow::class,
        parentColumns = ["number"],
        childColumns = ["guestNumber"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("guestNumber")],
)
data class LineRow(
    val guestNumber: Long,
    val id: String,
    val dishId: String,
    val name: String,
    val unitPrice: Long,
    val quantity: Int,
    @ColumnInfo(defaultValue = "''") val comment: String = "",
)
