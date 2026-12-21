package com.example.gastroflow.pos

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.payment.PaymentScreen
import com.example.gastroflow.pos.shared.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PaymentScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test fun discountAndMixedPaymentRequireConfirmation() {
        val order = Order(listOf(Guest(1, listOf(OrderLine("1", "tea", "Чай", 20_000)))), 1)
        val actions = mutableListOf<OrderAction>()
        compose.setContent {
            AppTheme { PaymentScreen(order, false, false) { actions.add(it) } }
        }
        compose.onNodeWithText("Принять наличные", substring = true).assertIsNotEnabled()
        compose.onNodeWithText("Применить скидку").performClick()
        compose.onNodeWithText("10 %").performClick()
        compose.onNode(hasText("Применить скидку") and hasAnyAncestor(isDialog())).performClick()
        compose.onNodeWithText("Смешанная").performClick()
        compose.onNodeWithText("50 %").performClick()
        compose.onNodeWithText("Принять оплату", substring = true).performClick()
        compose.onNodeWithText("Отмена").performClick()
        compose.runOnIdle { assertEquals(0, actions.size) }
        compose.onNodeWithText("Принять оплату", substring = true).performClick()
        compose.onNodeWithText("Подтвердить оплату").performClick()
        compose.runOnIdle {
            assertEquals(OrderAction.AcceptPayment(order, PaymentRequest(null, 2_000, Payment.Mixed, 9_000)),
                actions.single())
        }
    }
}
