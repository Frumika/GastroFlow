package com.example.gastroflow.pos

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderUiState
import com.example.gastroflow.pos.pages.order.ui.OrderScreen
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class OrderScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun tabletOrderHasReadableTextAndSeparateEditAndAddActions() {
        val dish = Dish("wrap_chicken", "Ролл с курицей", 34_000, "Закуски", true)
        val lines = List(12) { OrderLine(it.toString(), "fries", "Картофель фри", 19_000) }
        val state = OrderUiState(
            order = Order(listOf(Guest(1, lines)), 1),
            dishes = listOf(dish),
            loading = false,
        )
        val actions = mutableListOf<OrderAction>()
        compose.setContent { AppTheme { AppNotifierHost { OrderScreen(state) { actions.add(it) } } } }
        compose.onNodeWithContentDescription("Настроить состав: Ролл с курицей").performClick()
        compose.runOnIdle { assertTrue(actions.isEmpty()) }
        val notice = compose.onNodeWithText("Редактирование блюда пока недоступно")
        notice.assertIsDisplayed().performClick()
        notice.assertDoesNotExist()
        compose.onNodeWithText(dish.name).performClick()
        compose.runOnIdle { assertEquals(listOf(OrderAction.Add(dish)), actions) }

        val pay = compose.onNodeWithText("Оплатить").assertIsDisplayed()
        val before = pay.getUnclippedBoundsInRoot()
        compose.onAllNodesWithText("Картофель фри")[0].performTouchInput { swipeUp() }
        assertEquals(before, pay.assertIsDisplayed().getUnclippedBoundsInRoot())

        val texts = compose.onAllNodes(
            SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),
            useUnmergedTree = true,
        )
        repeat(texts.fetchSemanticsNodes().size) { index ->
            texts[index].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read ->
                val layouts = mutableListOf<TextLayoutResult>()
                read(layouts)
                layouts.forEach { assertFalse(it.layoutInput.text.text, it.hasVisualOverflow) }
            }
        }
    }
}
