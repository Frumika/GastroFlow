package com.example.gastroflow.pos.entities.menu.data

import com.example.gastroflow.pos.database.dao.MenuDao
import com.example.gastroflow.pos.database.tables.DishRow
import com.example.gastroflow.pos.entities.menu.model.*
import kotlinx.coroutines.flow.map

class MenuRepository(private val dao: MenuDao) {
    val dishes = dao.observe().map { rows ->
        rows.map { (dish, groups) ->
            Dish(dish.id, dish.name, dish.price, dish.category, dish.hit,
                groups.sortedBy { it.group.position }.map { (group, options) ->
                    ModifierGroup(group.title, ModifierKind.valueOf(group.kind),
                        options.sortedBy { it.position }.map {
                            ModifierOption(it.id, it.title, it.priceDelta, it.isDefault, it.exclusion)
                        })
                })
        }
    }

    suspend fun seed() {
        val modifiers = ExampleModifiers()
        val dishes = listOf(
            DishRow("burger", "Чизбургер", 39_000, "Бургеры"),
            DishRow("fries", "Картофель фри", 19_000, "Закуски"),
            DishRow("cappuccino", "Капучино", 24_000, "Напитки"),
            DishRow("wrap_chicken", "Ролл с курицей", 34_000, "Закуски"),
            DishRow("caesar", "Цезарь", 38_000, "Салаты"),
            DishRow("lemonade", "Лимонад", 23_000, "Напитки"),
            DishRow("croissant", "Круассан", 16_000, "Десерты"),
            DishRow("cheesecake", "Чизкейк", 31_000, "Десерты"),
            DishRow("iced_latte", "Айс-латте", 27_000, "Напитки"),
            DishRow("latte", "Латте", 25_000, "Напитки"),
            DishRow("raf", "Раф", 29_000, "Напитки"),
            DishRow("flat_white", "Флэт уайт", 26_000, "Напитки"),
            DishRow("espresso", "Эспрессо", 15_000, "Напитки"),
        )
        dao.seedMenu(dishes, modifiers.groups, modifiers.options)
    }
}
