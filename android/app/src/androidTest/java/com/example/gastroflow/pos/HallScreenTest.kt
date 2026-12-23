package com.example.gastroflow.pos

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gastroflow.pos.app.ui.appcontent.AppContent
import com.example.gastroflow.pos.database.PosDatabase
import com.example.gastroflow.pos.database.tables.DiningTableRow
import com.example.gastroflow.pos.entities.employee.data.EmployeeRepository
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.shared.theme.AppTheme
import kotlinx.coroutines.cancel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HallScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun createFromHallThenChangeTableWithoutReplacingOrder() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val db = Room.inMemoryDatabaseBuilder(context, PosDatabase::class.java).build()
        val employee = runBlocking {
            val session = EmployeeRepository(db, context).start(2)
            // Дополнительные столы могли остаться на кассе со старым тестовым меню.
            db.register().insertTables((11..20).map { DiningTableRow(it, 1) })
            session.employee
        }
        val store = OrderRepository(db)
        val orders = OrderViewModel(MenuRepository(db.menu()), store)
        val history = HistoryViewModel(store)
        try {
            compose.setContent {
                AppTheme { AppContent(employee, orders, history, false, {}, {}) }
            }
            compose.waitUntil(5_000) { !orders.uiState.value.loading }
            assertEquals((1..10).toList(), orders.uiState.value.tables)
            compose.onNodeWithText("Зал").performClick()
            compose.onNodeWithContentDescription("Стол 11").assertDoesNotExist()
            compose.onNodeWithContentDescription("Стол 8").performScrollTo().performClick()
            compose.waitUntil(5_000) { orders.uiState.value.order.tableNumber == 8 }
            val id = requireNotNull(orders.uiState.value.editing)
            compose.onNodeWithText("+ Гость").performClick()
            compose.waitUntil(5_000) { orders.uiState.value.order.guests.size == 2 }
            val original = orders.uiState.value.order

            fun openPlan() {
                compose.onNodeWithText("Стол 8").performClick()
                compose.onNodeWithText("Схема зала").performClick()
                compose.onNodeWithContentDescription("Стол 8").assertIsSelected()
            }
            openPlan()
            compose.onNodeWithText("К заказу").performClick()
            assertEquals(original, orders.uiState.value.order)
            openPlan()
            compose.onNodeWithContentDescription("Стол 3").performScrollTo().performClick()
            compose.waitUntil(5_000) { orders.uiState.value.order.tableNumber == 3 }
            compose.onNodeWithText("Стол 3").assertIsDisplayed()
            assertEquals(id, orders.uiState.value.editing)
            assertEquals(original.copy(tableNumber = 3), orders.uiState.value.order)
            assertEquals(id, runBlocking { db.order().lastNumber() })
        } finally {
            orders.viewModelScope.cancel()
            history.viewModelScope.cancel()
            db.close()
        }
    }
}
