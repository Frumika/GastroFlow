package com.example.gastroflow.pos.entities.menu.data

import com.example.gastroflow.pos.database.dao.MenuDao
import com.example.gastroflow.pos.database.tables.DishRow
import com.example.gastroflow.pos.entities.menu.model.Dish
import kotlinx.coroutines.flow.map

class MenuRepository(private val dao: MenuDao) {
    val dishes = dao.observe().map { rows ->
        rows.map { Dish(it.id, it.name, it.price, it.category, it.hit) }
    }

    suspend fun seed() = dao.seed(
        listOf(
            DishRow("burger", "Чизбургер", 39_000, "Бургеры"),
            DishRow("fries", "Картофель фри", 19_000, "Закуски"),
            DishRow("cappuccino", "Капучино", 24_000, "Напитки"),
            DishRow("wrap_chicken", "Ролл с курицей", 34_000, "Закуски"),
            DishRow("caesar", "Цезарь", 38_000, "Салаты"),
            DishRow("lemonade", "Лимонад", 23_000, "Напитки"),
            DishRow("croissant", "Круассан", 16_000, "Десерты"),
            DishRow("cheesecake", "Чизкейк", 31_000, "Десерты"),
            DishRow("iced_latte", "Айс-латте", 27_000, "Напитки"),
        )
    )
}
