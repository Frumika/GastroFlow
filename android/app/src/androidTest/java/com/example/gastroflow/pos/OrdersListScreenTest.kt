package com.example.gastroflow.pos

import androidx.compose.runtime.*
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
    fun scrollingNearEndRequestsAnotherBatch() {
        val orders = (1..24).map { Order(emptyList(), 1, number = it) }
        val requests = mutableListOf<Int>()
        compose.setContent {
            AppTheme {
                AppNotifierHost {
                    OrdersScreen(OrderWindow(orders, true), OrderFilter(false), emptyList(),
                        {}, { requests.add(it) }, {}, {})
                }
            }
        }
        compose.runOnIdle { assertEquals(0, requests.size) }
        compose.onNode(hasScrollToIndexAction()).performScrollToIndex(21)
        compose.runOnIdle { assertEquals(listOf(24), requests) }
    }

    @Test
    fun activeHasNoDateAndSupportsResumeAndThreeWaySort() {
        val order = Order(listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))), selected = 1)
        var action: OrderAction? = null
        compose.setContent {
            var filter by remember { mutableStateOf(OrderFilter(false)) }
            AppTheme {
                AppNotifierHost {
                    OrdersScreen(OrderWindow(listOf(order), false), filter, emptyList(),
                        { filter = it }, {}, {}, { action = it })
                }
            }
        }
        compose.onNodeWithContentDescription("Предыдущий день").assertDoesNotExist()
        compose.onNodeWithContentDescription("Следующая страница").assertDoesNotExist()
        val sum = compose.onNodeWithText("Сумма")
        sum.performClick()
        compose.onNodeWithContentDescription("По убыванию").assertExists()
        sum.performClick()
        compose.onNodeWithContentDescription("По возрастанию").assertExists()
        sum.performClick()
        compose.onNodeWithContentDescription("По возрастанию").assertDoesNotExist()
        compose.onNodeWithText("Продолжить").performClick()
        compose.runOnIdle { assertEquals(OrderAction.Resume(order), action) }
    }
}
