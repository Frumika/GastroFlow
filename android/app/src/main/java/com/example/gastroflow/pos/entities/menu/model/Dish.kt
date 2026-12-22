package com.example.gastroflow.pos.entities.menu.model

data class Dish(
    val id: String,
    val name: String,
    val price: Long,
    val category: String,
    val hit: Boolean,
    val groups: List<ModifierGroup> = emptyList(),
)

enum class ModifierKind { Size, Single, Multiple, Ingredients, Extras }

data class ModifierGroup(
    val title: String,
    val kind: ModifierKind,
    val options: List<ModifierOption>,
)

data class ModifierOption(
    val id: String,
    val title: String,
    val priceDelta: Long,
    val isDefault: Boolean,
    val exclusion: String? = null,
)
