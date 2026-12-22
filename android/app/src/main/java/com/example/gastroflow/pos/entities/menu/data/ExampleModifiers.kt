package com.example.gastroflow.pos.entities.menu.data

import com.example.gastroflow.pos.database.tables.ModifierGroupRow
import com.example.gastroflow.pos.database.tables.ModifierOptionRow
import com.example.gastroflow.pos.entities.menu.model.ModifierKind
import com.example.gastroflow.pos.entities.menu.model.ModifierKind.*

internal class ExampleModifiers {
    val groups = mutableListOf<ModifierGroupRow>()
    val options = mutableListOf<ModifierOptionRow>()

    private val exclusions = mapOf(
        "Лук" to "Без лука", "Сыр" to "Без сыра", "Огурцы" to "Без огурцов", "Соус" to "Без соуса",
        "Соль" to "Без соли", "Лёд" to "Без льда", "Томаты" to "Без томатов", "Салат" to "Без салата",
        "Сухарики" to "Без сухариков", "Пармезан" to "Без пармезана", "Мята" to "Без мяты",
    )

    private fun group(dish: String, kind: ModifierKind, title: String, vararg choices: Pair<String, Long>) {
        val id = "$dish/$kind"
        groups += ModifierGroupRow(id, dish, title, kind.name, groups.size)
        choices.forEachIndexed { index, (name, price) ->
            val selected = kind == Ingredients || ((kind == Size || kind == Single) && index == 0)
            options += ModifierOptionRow("$id/$index", id, name, price, selected, index,
                if (kind == Ingredients) exclusions.getValue(name) else null)
        }
    }

    private fun volumes(dish: String, medium: Int = 300, large: Int = 400, largePrice: Long = 6_000L) {
        val id = "$dish/$Size"
        groups += ModifierGroupRow(id, dish, "Объём", Size.name, groups.size)
        // Сохраняем идентификаторы прежних объёмов для уже оформленных позиций.
        options += ModifierOptionRow("$id/250ml", id, "250 мл", 0, true, 0)
        options += ModifierOptionRow("$id/0", id, "$medium мл", 3_000, false, 1)
        options += ModifierOptionRow("$id/1", id, "$large мл", largePrice, false, 2)
    }

    private fun ingredients(dish: String, vararg names: String) =
        group(dish, Ingredients, "Состав", *names.map { it to 0L }.toTypedArray())

    private fun extras(dish: String, vararg options: Pair<String, Long>) =
        group(dish, Extras, "Добавки", *options)

    init {
        group("burger", Size, "Размер", "Обычный" to 0L, "Двойной" to 20_000L)
        ingredients("burger", "Лук", "Сыр", "Огурцы", "Соус")
        extras("burger", "Сыр" to 5_000L, "Бекон" to 8_000L, "Котлета" to 15_000L)

        group("fries", Size, "Размер", "Средний" to 0L, "Большой" to 6_000L)
        ingredients("fries", "Соль")
        group("fries", Multiple, "Соусы", "Кетчуп" to 3_000L, "Сырный" to 4_000L, "Барбекю" to 4_000L)

        for (coffee in listOf("cappuccino", "iced_latte", "latte", "raf", "flat_white")) {
            volumes(coffee)
            group(coffee, Single, "Молоко", "Обычное" to 0L, "Кокосовое" to 7_000L, "Миндальное" to 9_000L)
            if (coffee == "iced_latte") ingredients(coffee, "Лёд")
            extras(coffee, "Ванильный сироп" to 4_000L, "Карамельный сироп" to 4_000L, "Эспрессо" to 6_000L)
        }
        volumes("espresso")
        extras("espresso", "Ванильный сироп" to 4_000L, "Эспрессо" to 6_000L)
        ingredients("wrap_chicken", "Томаты", "Салат", "Соус")
        extras("wrap_chicken", "Сыр" to 5_000L, "Курица" to 9_000L)
        ingredients("caesar", "Сухарики", "Пармезан", "Соус")
        extras("caesar", "Курица" to 9_000L, "Пармезан" to 6_000L)
        volumes("lemonade", medium = 400, large = 500, largePrice = 5_000)
        ingredients("lemonade", "Лёд", "Мята")
        extras("lemonade", "Лимон" to 2_000L, "Ягоды" to 5_000L)
        extras("croissant", "Джем" to 4_000L, "Шоколад" to 5_000L)
        extras("cheesecake", "Ягоды" to 5_000L, "Карамель" to 4_000L)
    }
}
