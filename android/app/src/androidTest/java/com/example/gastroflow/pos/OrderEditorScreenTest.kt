package com.example.gastroflow.pos

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import com.example.gastroflow.pos.entities.menu.model.*
import com.example.gastroflow.pos.pages.order.model.ModifierDraft
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderStatus
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.entities.order.model.OrderType
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderUiState
import com.example.gastroflow.pos.pages.order.ui.editor.OrderEditorScreen
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class OrderEditorScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun modifiersReplaceOnlyMenuAndCancelRestoresSearch() {
        val dish = Dish("coffee", "Капучино", 24_000, listOf(
            ModifierGroup("Объём", ModifierKind.Size, listOf(
                ModifierOption("small", "300 мл", 0, true), ModifierOption("large", "400 мл", 6_000, false))),
        ))
        val state = mutableStateOf(OrderUiState(order = Order(listOf(Guest(1, emptyList())), 1),
            dishes = listOf(dish), search = "Кап", loading = false))
        compose.setContent {
            AppTheme { AppNotifierHost {
                OrderEditorScreen(state.value) { action ->
                    val current = state.value
                    state.value = when (action) {
                        is OrderAction.Configure -> current.copy(draft = ModifierDraft(dish))
                        is OrderAction.SelectOption -> current.copy(draft = current.draft?.select(action.id))
                        OrderAction.CancelModifiers -> current.copy(draft = null)
                        else -> current
                    }
                }
            } }
        }
        compose.onNodeWithContentDescription("Настроить состав: Капучино").performClick()
        compose.onNodeWithText("Меню").assertDoesNotExist()
        compose.onNodeWithText("Заказ № 148").assertIsDisplayed()
        compose.onNodeWithText("400 мл", substring = true).performClick()
        compose.onNodeWithText("Добавить в заказ · 300", substring = true).assertIsDisplayed()
        compose.onNodeWithText("Отмена").performClick()
        compose.onNodeWithText("Кап").assertIsDisplayed()
        compose.onNodeWithText("Оплатить").assertIsNotEnabled()
    }

    @Test
    fun longProfileNameIsEllipsizedWithoutHidingTheAmount() {
        val name = "Александра " + "Константинова".repeat(6)
        val guest = Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)), name)
        val state = OrderUiState(order = Order(listOf(guest), 1), loading = false)
        compose.setContent { AppTheme { AppNotifierHost { OrderEditorScreen(state) {} } } }
        compose.onNodeWithText(name, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read ->
                val layouts = mutableListOf<TextLayoutResult>()
                read(layouts)
                assertTrue(layouts.single().isLineEllipsized(0))
            }
        compose.onNodeWithText(" · 1 поз. · 150 ₽", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun profileFormAssignsOnlyTheSelectedGuestAndSupportsLookup() {
        val guest = Guest(2, emptyList())
        val order = Order(listOf(Guest(1, emptyList()), guest), 2)
        val state = mutableStateOf(OrderUiState(order = order, loading = false))
        val profile = GuestProfile(42, "Мария", "1234567")
        val actions = mutableListOf<OrderAction>()
        compose.setContent {
            AppTheme {
                AppNotifierHost {
                    OrderEditorScreen(state.value) {
                        actions.add(it)
                        state.value = state.value.copy(
                            guestProfiles = if (it == OrderAction.OpenGuestProfile) listOf(profile) else null)
                    }
                }
            }
        }
        compose.onNodeWithText("Профиль гостя").performClick()
        compose.onNodeWithText("Добавить").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Имя").performTextInput("Анна")
        val field = compose.onNodeWithContentDescription("Номер телефона")
        field.performClick()
        compose.onNodeWithText("+7", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithText("Добавить").assertIsEnabled()
        field.performTextInput("999")
        compose.onNodeWithText("Добавить").assertIsNotEnabled()
        field.performTextInput("1234567")
        compose.onNodeWithText("Добавить").assertIsEnabled()
        field.performTextClearance()
        compose.onNodeWithText("Добавить").performScrollTo().performClick()
        compose.runOnIdle {
            assertEquals(OrderAction.SetGuestProfile(2, null, NewGuestProfile("Анна", "")), actions.last())
        }
        compose.onNodeWithText("Профиль гостя").performClick()
        compose.onNodeWithText("Выбрать").performClick()
        compose.onNodeWithText("Мария").performClick()
        compose.runOnIdle { assertEquals(OrderAction.SetGuestProfile(2, 42), actions.last()) }
    }

    @Test
    fun checkoutButtonsFollowItemsAndGuests() {
        val empty = Guest(1, emptyList())
        val filled = Guest(1, listOf(OrderLine("1", "tea", "Чай", 15_000)))
        val order = mutableStateOf(Order(listOf(empty), 1))
        var action: OrderAction? = null
        compose.setContent {
            AppTheme {
                AppNotifierHost { OrderEditorScreen(OrderUiState(order = order.value, loading = false)) { action = it } }
            }
        }
        val pay = compose.onNodeWithText("Оплатить")
        compose.onNodeWithText("Разделить счёт").assertDoesNotExist()
        val profile = compose.onNodeWithText("Профиль гостя")
        compose.onNodeWithText("На кухню").assertDoesNotExist()
        val place = compose.onNodeWithText("Оформить без оплаты")
        place.assertIsNotEnabled()
        pay.assertIsNotEnabled()
        profile.assertIsEnabled()
        compose.runOnIdle { order.value = Order(listOf(filled, empty.copy(number = 2)), 1) }
        pay.assertIsEnabled()
        profile.assertIsEnabled()
        compose.runOnIdle { order.value = Order(listOf(filled, filled.copy(number = 2)), 1) }
        profile.assertIsEnabled()
        place.assertIsEnabled().performClick()
        compose.runOnIdle { assertEquals(OrderAction.PlaceWithoutPayment, action) }
        compose.runOnIdle { order.value = order.value.copy(status = OrderStatus.Ready) }
        place.assertIsDisplayed().assertIsNotEnabled()
        compose.runOnIdle { order.value = order.value.copy(status = OrderStatus.Cooking, kitchenChanges = true) }
        place.assertIsEnabled()
    }

    @Test
    fun tabletOrderHasReadableTextAndSeparateEditAndAddActions() {
        val dish = Dish("wrap_chicken", "Ролл с курицей", 34_000)
        val lines = List(12) { OrderLine(it.toString(), "fries", "Картофель фри", 19_000) }
        val state = OrderUiState(
            order = Order(listOf(Guest(1, lines)), 1),
            dishes = listOf(dish),
            loading = false,
        )
        val actions = mutableListOf<OrderAction>()
        compose.setContent { AppTheme { AppNotifierHost { OrderEditorScreen(state) { actions.add(it) } } } }
        compose.onNodeWithContentDescription("Настроить состав: Ролл с курицей").performClick()
        compose.runOnIdle {
            assertEquals(listOf(OrderAction.Configure(dish.id)), actions)
            actions.clear()
        }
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
            tables = (1..20).toList(),
            order = Order(listOf(Guest(1, listOf(line)), Guest(2, emptyList())), 1),
            loading = false,
        )
        val actions = mutableListOf<OrderAction>()
        compose.setContent { AppTheme { AppNotifierHost { OrderEditorScreen(state) { actions.add(it) } } } }
        compose.onNodeWithText("Стол 5").performClick()
        val footer = compose.onNodeWithText("Схема зала").assertIsDisplayed()
        val before = footer.getUnclippedBoundsInRoot()
        val last = compose.onNodeWithText("Стол 20")
        last.performScrollTo().assertIsDisplayed()
        assertEquals(before, footer.assertIsDisplayed().getUnclippedBoundsInRoot())
        last.performClick()
        compose.onNode(hasText("Гость 1") and hasText(" · 1 поз. · 380 ₽")).performClick()
        compose.onNode(hasText("Гость 2") and hasText(" · 0 поз. · 0 ₽")).performClick()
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
                    OrderEditorScreen(OrderUiState(order = order.value, loading = false)) { action ->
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
                    OrderEditorScreen(state.value) { action ->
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
