package com.example.gastroflow.pos.entities.menu.model

data class Dish(
    val id: String,
    val name: String,
    val price: Long,
    val category: String,
    val hit: Boolean,
)
