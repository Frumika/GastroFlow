package com.example.gastroflow.pos.database.tables

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dishes")
data class DishRow(
    @PrimaryKey val id: String,
    val name: String,
    val price: Long,
    val category: String,
    val hit: Boolean = true,
)
