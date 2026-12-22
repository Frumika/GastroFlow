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

    private fun awaitText(text: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    private fun awaitTheme(description: String) {
        compose.waitUntil(5_000) {
            compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun themeSwitchPersistsAcrossSignOutWithoutChangingSection() {
        val dark = "Включить тёмную тему"
        val light = "Включить светлую тему"
        enter("1234")
        awaitText("Заказы")
        compose.onNodeWithText("История").performClick()
        val initiallyLight = compose.onAllNodesWithContentDescription(dark).fetchSemanticsNodes().isNotEmpty()
        val toggle = if (initiallyLight) dark else light
        val undo = if (initiallyLight) light else dark
        compose.onNodeWithContentDescription(toggle).performClick()
        awaitTheme(undo)
        compose.onNodeWithText("История заказов").assertIsDisplayed()
        compose.onNodeWithText("Анна Котова").performClick()
        compose.onNodeWithText("Завершить смену").performClick()
        awaitText("Вход сотрудника")
        compose.onNodeWithContentDescription(undo).assertDoesNotExist()
        enter("1234")
        awaitText("Заказы")
        compose.onNodeWithContentDescription(undo).assertIsDisplayed().performClick()
        awaitTheme(toggle)
        compose.onNodeWithContentDescription(toggle).assertIsDisplayed()
    }

    @Test
    fun exitShiftReturnsToKeypadAndAllowsAnotherEmployee() {
        compose.onNodeWithText("Заказы").assertDoesNotExist()
        enter("0000")
        awaitText("Заказы")
        compose.onNodeWithText("Алексей Орлов").performClick()
        compose.onNodeWithText("Владелец", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Завершить смену").performClick()
        awaitText("Вход сотрудника")
        compose.onNodeWithText("Вход сотрудника").assertIsDisplayed()
        compose.onNodeWithText("Заказы").assertDoesNotExist()
        enter("1111")
        awaitText("Заказы")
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
        awaitText("Заказы")
        compose.onNodeWithText("Анна Котова").assertIsDisplayed()
    }
}
