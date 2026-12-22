package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.menu.model.*
import com.example.gastroflow.pos.entities.order.model.kitchenKey
import com.example.gastroflow.pos.entities.order.ui.summary
import com.example.gastroflow.pos.pages.order.model.ModifierDraft
import org.junit.Assert.*
import org.junit.Test

class ModifierDraftTest {
    private val dish = Dish("burger", "Чизбургер", 39_000, "Бургеры", true, listOf(
        ModifierGroup("Размер", ModifierKind.Size, listOf(
            ModifierOption("normal", "Обычный", 0, true), ModifierOption("double", "Двойной", 20_000, false))),
        ModifierGroup("Состав", ModifierKind.Ingredients, listOf(
            ModifierOption("onion", "Лук", 0, true, "Без лука"))),
        ModifierGroup("Добавки", ModifierKind.Extras, listOf(ModifierOption("cheese", "Сыр", 5_000, false))),
        ModifierGroup("Соусы", ModifierKind.Multiple, listOf(
            ModifierOption("s1", "Острый", 0, false), ModifierOption("s2", "Мягкий", 0, false))),
    ))
    private val draft = ModifierDraft(dish)

    @Test fun defaultsAndExclusion() {
        val standard = draft.toLine()
        assertEquals("Обычный", standard.summary)
        assertEquals(39_000L, standard.total)
        val changed = draft.select("onion", 1)
        assertEquals("Обычный · Без лука", changed.toLine().summary)
        assertNotEquals(standard.kitchenKey(), changed.toLine().kitchenKey())
        assertEquals(standard, changed.select("onion", 1).toLine())
        assertNotEquals(standard.kitchenKey(), standard.copy(comment = "Отдельно").kitchenKey())
    }

    @Test fun repeatedExtrasAndSizeRoundTrip() {
        val changed = draft.select("double", 1).select("cheese", 1).select("cheese", 1)
            .copy(comment = "  С собой  ")
        val line = changed.toLine().copy(id = "id", quantity = 2)
        assertEquals(138_000L, line.total)
        assertEquals("Двойной +200 ₽ · Сыр × 2 +100 ₽ · С собой", line.summary.replace('\u00a0', ' '))
        assertEquals(line, ModifierDraft(dish, line).toLine())
        assertEquals(64_000L, changed.select("cheese", -1).toLine().total)
        assertEquals(59_000L, changed.select("cheese", -2).toLine().total)
    }

    @Test fun selectionOrderIsIrrelevant() {
        val one = draft.select("s1", 1).select("s2", 1).toLine()
        assertEquals(3, one.modifiers.size)
        assertEquals(one, draft.select("s2", 1).select("s1", 1).toLine())
    }

    @Test fun mergeRequiresSameSelectionPriceAndComment() {
        val standard = draft.toLine()
        assertTrue(standard.canMergeWith(standard.copy(id = "2", quantity = 4)))
        assertFalse(standard.canMergeWith(draft.select("onion").toLine()))
        assertFalse(standard.canMergeWith(standard.copy(unitPrice = 42_000)))
        assertFalse(standard.canMergeWith(standard.copy(comment = "Отдельно")))
    }

    @Test fun defaultMilkIsHiddenAndCustomMilkCanBeReset() {
        val coffee = dish.copy(groups = listOf(ModifierGroup("Молоко", ModifierKind.Single, listOf(
            ModifierOption("milk", "Обычное", 0, true), ModifierOption("oat", "Овсяное", 4_000, false)))))
        val regular = ModifierDraft(coffee)
        assertEquals("", regular.toLine().summary)
        val custom = regular.select("oat").toLine()
        assertEquals(43_000L, custom.total)
        assertEquals(regular.toLine(), ModifierDraft(coffee, custom).select("milk").toLine())
    }
}
