package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.pages.order.model.OrderUiState
import com.example.gastroflow.pos.shared.format.money
import org.junit.Assert.*
import org.junit.Test

class OrderTest {
    private val categories = listOf("Хиты", "Бургеры", "Закуски", "Напитки", "Десерты", "Все", "Салаты")
    private val coffee = OrderLine("1", "coffee", "Кофе", 24_050)

    @Test
    fun totalsIncludeEveryGuestAndEveryUnit() {
        val first = Guest(1, listOf(coffee.copy(quantity = 2), OrderLine("2", "fries", "Фри", 19_000)))
        val second = Guest(2, listOf(coffee.copy(id = "3")))
        val order = Order(listOf(first, second), 2)
        assertEquals(67_100L, first.total)
        assertEquals(3, first.count)
        assertEquals(91_150L, order.total)
        assertEquals(4, order.count)
        assertEquals(second, order.guest)
        assertEquals(order.total, order.copy(selected = 1).total)
    }

    @Test
    fun incrementAndDecrementKeepOriginalPrice() {
        val two = requireNotNull(coffee.changeQuantity(1))
        assertEquals(48_100L, two.total)
        assertEquals(coffee, two.changeQuantity(-1))
        assertNull(coffee.changeQuantity(-1))
    }

    @Test
    fun emptyOrderIsZero() {
        val empty = Order(listOf(Guest(1, emptyList())), 1)
        assertEquals(0, empty.count)
        assertEquals(0L, empty.total)
    }

    @Test
    fun largeTotalsAndFractionalPricesUseLong() {
        assertEquals(6_000_000_000L, coffee.copy(unitPrice = 3_000_000_000L, quantity = 2).total)
        assertEquals("1 340 ₽", 134_000L.money())
        assertEquals("240,05 ₽", 24_005L.money())
    }

    @Test
    fun searchRespectsCategoryAndCase() {
        val dish = Dish("coffee", "Капучино", 24_000)
        val state = OrderUiState(dishes = listOf(dish), search = "  ПУЧ ")
        assertEquals(listOf(dish), state.visibleDishes)
        assertTrue(state.selectCategory("Закуски", false).visibleDishes.isEmpty())
        assertTrue(state.copy(search = "латте").visibleDishes.isEmpty())
    }

    @Test
    fun overflowSelectionMovesToFrontAndDisplacesLastVisibleCategory() {
        val salad = Dish("caesar", "Цезарь", 38_000)
        val state = OrderUiState(menuCategories = categories, dishes = listOf(salad))
        val selected = state.selectCategory("Салаты", fromOverflow = true)
        assertEquals(listOf("Салаты", "Хиты", "Бургеры", "Закуски", "Напитки"), selected.categories.take(5))
        assertEquals(listOf("Десерты", "Все"), selected.categories.drop(5))
        assertTrue(selected.visibleDishes.isEmpty())
        val regular = selected.selectCategory("Хиты", fromOverflow = false)
        assertEquals(selected.categories, regular.categories)
        assertEquals("Хиты", regular.category)
    }

    @Test
    fun repeatedlyPromotingCategoriesKeepsEveryCategoryExactlyOnce() {
        val state = OrderUiState(menuCategories = categories)
        val reordered = listOf("Все", "Десерты", "Напитки", "Закуски", "Бургеры", "Хиты", "Все")
            .fold(state) { current, value -> current.selectCategory(value, fromOverflow = true) }
        assertEquals("Все", reordered.categories.first())
        assertEquals(state.categories.sorted(), reordered.categories.sorted())
    }

    @Test
    fun onlyEmptyGuestCanBeRemovedWithoutConfirmation() {
        assertFalse(Guest(1, emptyList()).requiresRemovalConfirmation(null))
        assertTrue(Guest(1, listOf(coffee)).requiresRemovalConfirmation(null))
        assertTrue(Guest(1, listOf(coffee.copy(unitPrice = 0))).requiresRemovalConfirmation(null))
    }

    @Test
    fun confirmationOnlyAppliesToTheSameGuestAndItems() {
        val confirmed = Guest(2, listOf(coffee))
        assertFalse(confirmed.copy().requiresRemovalConfirmation(confirmed))
        assertTrue(confirmed.copy(number = 3).requiresRemovalConfirmation(confirmed))
        val changed = Guest(2, listOf(coffee.copy(quantity = 2)))
        assertTrue(changed.requiresRemovalConfirmation(confirmed))
    }
}
