package com.example.gastroflow.pos.database.tables

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "payments",
    foreignKeys = [
        ForeignKey(EmployeeRow::class, ["id"], ["employeeId"]),
        ForeignKey(ShiftRow::class, ["id"], ["shiftId"]),
        ForeignKey(entity = OrderRow::class, parentColumns = ["id"], childColumns = ["orderId"]),
    ],
    indices = [Index("orderId"), Index("employeeId"), Index("shiftId")],
)
data class PaymentRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Int,
    val guest: Long?,
    val cash: Long,
    val card: Long,
    val received: Long,
    val discount: Long,
    val createdAt: Long,
    val employeeId: Long? = null,
    val shiftId: Long? = null,
)
