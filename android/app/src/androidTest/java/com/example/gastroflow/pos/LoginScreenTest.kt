package com.example.gastroflow.pos

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.example.gastroflow.pos.app.MainActivity
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun enter(pin: String) {
        pin.forEach { compose.onNodeWithText(it.toString()).performClick() }
    }

    @Test
    fun exitShiftReturnsToKeypadAndAllowsAnotherEmployee() {
        compose.onNodeWithText("Заказы").assertDoesNotExist()
        enter("0000")
        compose.onNodeWithText("Алексей Орлов").performClick()
        compose.onNodeWithText("Владелец", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Завершить смену").performClick()
        compose.onNodeWithText("Вход сотрудника").assertIsDisplayed()
        compose.onNodeWithText("Заказы").assertDoesNotExist()
        enter("1111")
        compose.onNodeWithText("Илья Соколов").assertIsDisplayed()
    }

    @Test
    fun errorExpiresAndNewInputCancelsPreviousTimeout() {
        val error = compose.onNodeWithText("Код введен неправильно")
        enter("9999")
        error.assertIsDisplayed()
        compose.mainClock.advanceTimeBy(1_600)
        error.assertDoesNotExist()
        enter("8888")
        error.assertIsDisplayed()
        enter("1")
        error.assertDoesNotExist()
        compose.mainClock.advanceTimeBy(1_600)
        enter("234")
        compose.onNodeWithText("Анна Котова").assertIsDisplayed()
    }
}
