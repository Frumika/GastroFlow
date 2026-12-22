package com.example.gastroflow.pos.entities.menu.data

import com.example.gastroflow.pos.database.dao.MenuDao
import com.example.gastroflow.pos.database.dao.DishWithGroups
import com.example.gastroflow.pos.database.tables.DishRow
import com.example.gastroflow.pos.entities.menu.model.*
import kotlinx.coroutines.flow.map

class MenuRepository(private val dao: MenuDao) {
    val categories = dao.categories()

    fun dishes(category: String) = dao.observe(category).map { rows -> rows.map { it.toModel() } }

    suspend fun find(id: String) = dao.find(id)?.toModel()

    private fun DishWithGroups.toModel() = Dish(
        dish.id, dish.name, dish.price,
        groups.sortedBy { it.group.position }.map { (group, options) ->
            ModifierGroup(group.title, ModifierKind.valueOf(group.kind),
                options.sortedBy { it.position }.map {
                    ModifierOption(it.id, it.title, it.priceDelta, it.isDefault, it.exclusion)
                })
        },
    )

    suspend fun seed() {
        val modifiers = ExampleModifiers()
        val dishes = listOf(
            DishRow("burger", "Чизбургер", 39_000) to "Бургеры",
            DishRow("fries", "Картофель фри", 19_000) to "Закуски",
            DishRow("cappuccino", "Капучино", 24_000) to "Напитки",
            DishRow("wrap_chicken", "Ролл с курицей", 34_000) to "Закуски",
            DishRow("caesar", "Цезарь", 38_000) to "Салаты",
            DishRow("lemonade", "Лимонад", 23_000) to "Напитки",
            DishRow("croissant", "Круассан", 16_000) to "Десерты",
            DishRow("cheesecake", "Чизкейк", 31_000) to "Десерты",
            DishRow("iced_latte", "Айс-латте", 27_000) to "Напитки",
            DishRow("latte", "Латте", 25_000) to "Напитки",
            DishRow("raf", "Раф", 29_000) to "Напитки",
            DishRow("flat_white", "Флэт уайт", 26_000) to "Напитки",
            DishRow("espresso", "Эспрессо", 15_000) to "Напитки",
        )
        dao.seedMenu(dishes, modifiers.groups, modifiers.options)
    }
}
