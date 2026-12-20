package com.example.gastroflow.pos

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.list.OrdersScreen
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OrdersListScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun pageSearchResumeAndDate() {
        val order = Order(listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))),
            selected = 1, createdAt = System.currentTimeMillis())
        val rows = (141..148).map { order.copy(number = it) } + order.copy(number = 149, guests = emptyList())
        var action: OrderAction? = null
        compose.setContent {
            AppTheme {
                AppNotifierHost {
                    OrdersScreen(rows, history = false, onCreate = {}, onAction = { action = it })
                }
            }
        }
        compose.onNodeWithText("№ 149").assertDoesNotExist()
        compose.onNodeWithText("№ 148").assertIsDisplayed()
        compose.onNodeWithContentDescription("Следующая страница").performClick()
        compose.onNodeWithText("№ 141").assertIsDisplayed()
        compose.onNodeWithContentDescription("Поиск по номеру заказа").performTextInput("148")
        compose.onNodeWithText("Продолжить").performClick()
        compose.runOnIdle { assertEquals(OrderAction.Resume(order), action) }
        compose.onNodeWithContentDescription("Предыдущий день").performClick()
        compose.onNodeWithText("Заказов не найдено").assertExists()
        compose.onNodeWithContentDescription("Следующий день").performClick()
        compose.onNodeWithText("№ 148").assertExists()
    }
}
