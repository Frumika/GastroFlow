package com.example.gastroflow.pos.pages.order.model

import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.entities.order.model.Order

const val HITS = "Хиты"
const val ALL = "Все"

data class OrderUiState(
    val order: Order = Order(emptyList(), 1),
    val dishes: List<Dish> = emptyList(),
    val search: String = "",
    val category: String = HITS,
    val loading: Boolean = true,
    val error: String? = null,
) {
    val visibleDishes get() = dishes.filter {
        val matches = when (category) {
            ALL -> true
            HITS -> it.hit
            else -> it.category == category
        }
        matches && it.name.contains(search.trim(), ignoreCase = true)
    }
}

sealed interface OrderAction {
    data class Search(val value: String) : OrderAction
    data class Category(val value: String) : OrderAction
    data class SelectGuest(val number: Long) : OrderAction
    data object AddGuest : OrderAction
    data class Add(val dish: Dish) : OrderAction
    data class Change(val id: String, val delta: Int) : OrderAction
    data class Remove(val id: String) : OrderAction
    data object Retry : OrderAction
}
