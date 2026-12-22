package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.menu.data.ExampleModifiers
import com.example.gastroflow.pos.entities.menu.model.*
import com.example.gastroflow.pos.entities.order.model.LineModifier
import com.example.gastroflow.pos.entities.order.model.kitchenKey
import com.example.gastroflow.pos.pages.order.model.ModifierDraft
import org.junit.Assert.*
import org.junit.Test

class DrinkSizeTest {
    private val catalog = ExampleModifiers()

    private fun drink(id: String): Dish {
        val group = catalog.groups.single { it.dishId == id && it.kind == ModifierKind.Size.name }
        val sizes = catalog.options.filter { it.groupId == group.id }.sortedBy { it.position }.map {
            ModifierOption(it.id, it.title, it.priceDelta, it.isDefault)
        }
        return Dish(id, id, 24_000, "Напитки", true, listOf(ModifierGroup(group.title, ModifierKind.Size, sizes)))
    }

    @Test fun allDrinksHaveThreeVolumesWithOneBasePrice() {
        for (id in listOf("cappuccino", "latte", "iced_latte", "flat_white", "raf", "espresso", "lemonade")) {
            val dish = drink(id)
            val options = dish.groups.single().options
            val draft = ModifierDraft(dish)
            assertEquals("250 мл", options.single { it.isDefault }.title)
            assertEquals(dish.price, draft.toLine().unitPrice)
            assertEquals(3, options.size)
            val lines = options.map { draft.select(it.id).toLine() }
            assertEquals(3, lines.map { it.kitchenKey() }.distinct().size)
            assertTrue(lines.zipWithNext().all { (a, b) -> a.unitPrice < b.unitPrice })
        }
    }

    @Test fun oldCappuccinoKeepsVolumeAndPriceUntilSizeChanges() {
        val dish = drink("cappuccino")
        val small = ModifierDraft(dish).toLine()
        val old = small.copy(id = "saved", modifiers = listOf(
            LineModifier("cappuccino/Size/0", "300 мл", 0, 1, false, true)))
        val draft = ModifierDraft(dish, old)
        assertEquals(old, draft.toLine())
        assertNotEquals(old.kitchenKey(), small.kitchenKey())
        assertEquals(small.copy(id = "saved"), draft.select(dish.groups.single().options.first().id).toLine())
    }
}
