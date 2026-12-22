package com.example.gastroflow.pos

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.details.ActiveOrderDetailsScreen
import com.example.gastroflow.pos.pages.history.ui.details.HistoryOrderDetailsScreen
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OrderDetailsScreenTest {
    @get:Rule val compose = createComposeRule()
    private val order = Order(listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))), 1)

    @Test
    fun activeAndHistoryShowNamedAndAnonymousGuests() {
        val first = order.guests.single()
        val second = Guest(2, listOf(OrderLine("2", "cake", "Торт", 25_000)), "Мария Соколова")
        val current = order.copy(guests = listOf(first, second))
        var history by mutableStateOf(false)
        compose.setContent {
            AppTheme {
                AppNotifierHost {
                    if (history) HistoryOrderDetailsScreen(current.copy(status = OrderStatus.Closed,
                        paymentStatus = PaymentStatus.Paid, payment = Payment.Card, closedAt = 1L)) {}
                    else ActiveOrderDetailsScreen(current) {}
                }
            }
        }
        fun checkGuests() {
            compose.onNodeWithText("Гость 1").assertIsDisplayed()
            compose.onNodeWithText("Мария Соколова").assertIsDisplayed()
            compose.onNodeWithText("Гость 2").assertDoesNotExist()
        }
        checkGuests()
        compose.runOnIdle { history = true }
        checkGuests()
    }

    @Test
    fun fulfillmentRemainsAvailableRegardlessOfPayment() {
        var current by mutableStateOf(order)
        var action: OrderAction? = null
        compose.setContent {
            AppTheme { AppNotifierHost { ActiveOrderDetailsScreen(current) { action = it } } }
        }
        for (payment in PaymentStatus.entries) {
            for ((stage, label) in listOf(
                OrderStatus.Open to "На кухню", OrderStatus.Placed to "На кухню",
                OrderStatus.Cooking to "Готов", OrderStatus.Ready to "Выдать",
            )) {
                compose.runOnIdle { current = order.copy(paymentStatus = payment, status = stage) }
                compose.onNodeWithText(label).assertIsEnabled().performClick()
                compose.runOnIdle { assertEquals(OrderAction.Advance(current), action) }
            }
        }
        compose.runOnIdle { current = order.copy(status = OrderStatus.Issued) }
        compose.onNode(hasText("Выдан") and hasClickAction()).assertIsNotEnabled()
        compose.onNodeWithText("Оплатить").assertIsEnabled()
    }

    @Test
    fun editingAndPaymentAreHiddenAfterPayment() {
        var current by mutableStateOf(order)
        val actions = mutableListOf<OrderAction>()
        compose.setContent {
            AppTheme { AppNotifierHost { ActiveOrderDetailsScreen(current) { actions.add(it) } } }
        }
        compose.onNodeWithText("Редактировать заказ").performClick()
        compose.onNodeWithText("К оплате").assertExists()
        compose.onNodeWithText("На кухню").performClick()
        compose.onNodeWithText("Разделить счёт").assertIsNotEnabled()
        compose.onNodeWithText("Отменить заказ").performClick()
        compose.runOnIdle { current = order.copy(paymentStatus = PaymentStatus.Paid) }
        compose.onNodeWithText("Редактировать заказ").assertDoesNotExist()
        compose.onNodeWithText("К оплате").assertDoesNotExist()
        compose.onNodeWithText("К заказам").performClick()
        compose.runOnIdle {
            assertEquals(listOf(OrderAction.Resume(order), OrderAction.Advance(order),
                OrderAction.CancelOrder, OrderAction.CloseDetails), actions)
        }
    }

    @Test
    fun historyShowsMethodAndOnlyAllowsGoingBack() {
        val closed = order.copy(status = OrderStatus.Closed, payment = Payment.Card,
            paymentStatus = PaymentStatus.Paid, closedAt = System.currentTimeMillis())
        var returned = false
        compose.setContent { AppTheme { HistoryOrderDetailsScreen(closed) { returned = true } } }
        compose.onNodeWithText("Состав заказа").assertExists()
        compose.onNodeWithText("Картой").assertExists()
        compose.onNodeWithText("К оплате").assertDoesNotExist()
        compose.onNodeWithText("Редактировать заказ").assertDoesNotExist()
        compose.onNodeWithText("В историю").performClick()
        compose.runOnIdle { assertEquals(true, returned) }
    }
}
