package com.example.gastroflow.pos.database.tables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "order_draft")
data class OrderDraftRow(
    @PrimaryKey val id: Int = 1,
    val tableNumber: Int,
    @ColumnInfo(defaultValue = "0") val takeaway: Boolean = false,
)

@Entity(tableName = "guests")
data class GuestRow(
    @PrimaryKey(autoGenerate = true) val number: Long = 0,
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
)
