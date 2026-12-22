package com.example.gastroflow.pos.database.tables

import androidx.room.*

@Entity(tableName = "modifier_groups", indices = [Index("dishId")],
    foreignKeys = [ForeignKey(entity = DishRow::class, parentColumns = ["id"],
        childColumns = ["dishId"], onDelete = ForeignKey.CASCADE)])
data class ModifierGroupRow(
    @PrimaryKey val id: String,
    val dishId: String,
    val title: String,
    val kind: String,
    val position: Int,
)

@Entity(tableName = "modifier_options", indices = [Index("groupId")],
    foreignKeys = [ForeignKey(entity = ModifierGroupRow::class, parentColumns = ["id"],
        childColumns = ["groupId"], onDelete = ForeignKey.CASCADE)])
data class ModifierOptionRow(
    @PrimaryKey val id: String,
    val groupId: String,
    val title: String,
    val priceDelta: Long,
    val isDefault: Boolean,
    val position: Int,
    val exclusion: String? = null,
)

// Снимок принадлежит строке заказа и сохраняется при удалении варианта из меню.
@Entity(tableName = "line_modifiers", primaryKeys = ["lineId", "optionId"],
    foreignKeys = [ForeignKey(entity = LineRow::class, parentColumns = ["id"],
        childColumns = ["lineId"], onDelete = ForeignKey.CASCADE)])
data class LineModifierRow(
    val lineId: String,
    val optionId: String,
    val title: String,
    val priceDelta: Long,
    val count: Int,
    val excluded: Boolean,
    val isDefault: Boolean,
    val position: Int,
)
