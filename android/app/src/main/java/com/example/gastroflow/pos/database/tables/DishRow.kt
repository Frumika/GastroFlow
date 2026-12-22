package com.example.gastroflow.pos.database.tables

import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dishes")
data class DishRow(
    @PrimaryKey val id: String,
    val name: String,
    val price: Long,
)

@Entity(tableName = "categories")
data class CategoryRow(@PrimaryKey val name: String, val position: Int)

@Entity(tableName = "dish_categories", primaryKeys = ["dishId", "category"],
    indices = [Index("category")], foreignKeys = [
        ForeignKey(DishRow::class, ["id"], ["dishId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(CategoryRow::class, ["name"], ["category"], onDelete = ForeignKey.CASCADE),
    ])
data class DishCategoryRow(val dishId: String, val category: String)
