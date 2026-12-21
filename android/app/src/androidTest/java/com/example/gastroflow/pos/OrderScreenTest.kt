package com.example.gastroflow.pos

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderStatus
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.entities.order.model.OrderType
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
    fun checkoutButtonsFollowItemsAndGuests() {
        val empty = Guest(1, emptyList())
        val filled = Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))
        val order = mutableStateOf(Order(listOf(empty), 1))
        compose.setContent {
            AppTheme {
                AppNotifierHost { OrderScreen(OrderUiState(order = order.value, loading = false)) {} }
            }
        }
        val pay = compose.onNodeWithText("Оплатить")
        val split = compose.onNodeWithText("Разделить счёт")
        val kitchen = compose.onNodeWithText("На кухню")
        kitchen.assertIsNotEnabled()
        pay.assertIsNotEnabled()
        split.assertIsNotEnabled()
        compose.runOnIdle { order.value = Order(listOf(filled, empty.copy(number = 2)), 1) }
        pay.assertIsEnabled()
        split.assertIsNotEnabled()
        compose.runOnIdle { order.value = Order(listOf(filled, filled.copy(number = 2)), 1) }
        split.assertIsEnabled()
        kitchen.assertIsEnabled()
        compose.runOnIdle { order.value = order.value.copy(status = OrderStatus.Ready) }
        kitchen.assertIsDisplayed().assertIsNotEnabled()
        compose.runOnIdle { order.value = order.value.copy(status = OrderStatus.Cooking, kitchenChanges = true) }
        kitchen.assertIsEnabled()
    }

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

    @Test
    fun tableListScrollsWithoutMovingFloorPlanAndGuestMenuShowsTotals() {
        val line = OrderLine("1", "fries", "Фри", 19_000, quantity = 2)
        val state = OrderUiState(
            order = Order(listOf(Guest(1, listOf(line)), Guest(2, emptyList())), 1),
            loading = false,
        )
        val actions = mutableListOf<OrderAction>()
        compose.setContent { AppTheme { AppNotifierHost { OrderScreen(state) { actions.add(it) } } } }
        compose.onNodeWithText("Стол 5").performClick()
        val footer = compose.onNodeWithText("Схема зала").assertIsDisplayed()
        val before = footer.getUnclippedBoundsInRoot()
        val last = compose.onNodeWithText("Стол 20")
        last.performScrollTo().assertIsDisplayed()
        assertEquals(before, footer.assertIsDisplayed().getUnclippedBoundsInRoot())
        last.performClick()
        compose.onNodeWithText("Гость 1 · 1 поз. · 380 ₽").performClick()
        compose.onNodeWithText("Гость 2 · 0 поз. · 0 ₽").performClick()
        compose.runOnIdle {
            assertEquals(listOf(OrderAction.SelectTable(20), OrderAction.SelectGuest(2)), actions)
        }
    }

    @Test
    fun takeawayHidesTableAndSwitchingBackRestoresIt() {
        val order = mutableStateOf(Order(listOf(Guest(1, emptyList())), 1, tableNumber = 12))
        compose.setContent {
            AppTheme {
                AppNotifierHost {
                    OrderScreen(OrderUiState(order = order.value, loading = false)) { action ->
                        if (action is OrderAction.SelectType) {
                            order.value = order.value.copy(type = action.type)
                        }
                    }
                }
            }
        }
        compose.onNodeWithText("Стол 12").assertIsDisplayed()
        compose.onNodeWithText("В зале").performClick()
        compose.onNodeWithText("С собой").performClick()
        compose.onNodeWithText("Стол 12").assertDoesNotExist()
        compose.runOnIdle { assertEquals(OrderType.Takeaway, order.value.type) }
        compose.onNodeWithText("С собой").performClick()
        compose.onNodeWithText("В зале").performClick()
        compose.onNodeWithText("Стол 12").assertIsDisplayed()
    }

    @Test
    fun guestRemovalMenuTargetsCurrentGuestAndDialogSupportsCancelAndConfirm() {
        val guest = Guest(7, listOf(OrderLine("1", "tea", "Чай", 15_000)))
        val state = mutableStateOf(OrderUiState(order = Order(listOf(guest), 7), loading = false))
        val actions = mutableListOf<OrderAction>()
        compose.setContent {
            AppTheme {
                AppNotifierHost {
                    OrderScreen(state.value) { action ->
                        actions.add(action)
                        state.value = state.value.copy(
                            pendingGuestRemoval = if (action is OrderAction.RemoveGuest) guest else null,
                        )
                    }
                }
            }
        }
        fun openDialog() {
            compose.onNodeWithContentDescription("Ещё действия").performClick()
            compose.onNodeWithText("Убрать гостя").performClick()
            compose.onNodeWithText("Убрать гостя № 7?").assertIsDisplayed()
            compose.onNodeWithText("Все позиции этого гостя на сумму 150 ₽ будут удалены из заказа.")
                .assertIsDisplayed()
        }
        openDialog()
        compose.onNodeWithText("Отмена").performClick()
        compose.onNodeWithText("Убрать гостя № 7?").assertDoesNotExist()
        openDialog()
        compose.onNodeWithText("Убрать гостя").performClick()
        compose.runOnIdle {
            assertEquals(
                listOf(
                    OrderAction.RemoveGuest(7), OrderAction.CancelGuestRemoval,
                    OrderAction.RemoveGuest(7), OrderAction.ConfirmGuestRemoval,
                ),
                actions,
            )
        }
    }
}
