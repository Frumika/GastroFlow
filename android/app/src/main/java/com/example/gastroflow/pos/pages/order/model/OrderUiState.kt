package com.example.gastroflow.pos.pages.order.model

import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderType
import com.example.gastroflow.pos.entities.order.model.PaymentRequest

const val HITS = "Хиты"
const val ALL = "Все"

data class OrderUiState(
    val order: Order = Order(emptyList(), 1),
    val editing: Int? = null,
    val details: Int? = null,
    val paymentOrder: Int? = null,
    val payByGuest: Boolean = false,
    val paying: Boolean = false,
    val paymentNotice: String? = null,
    val balanceWarning: Boolean = false,
    val guestProfiles: List<GuestProfile>? = null,
    val pendingGuestRemoval: Guest? = null,
    val draft: ModifierDraft? = null,
    val dishes: List<Dish> = emptyList(),
    val search: String = "",
    val category: String = HITS,
    val promotedCategories: List<String> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
) {
    val categories: List<String>
        get() {
            val initial = listOf(HITS, "Бургеры", "Закуски", "Напитки", "Десерты", ALL)
            return (promotedCategories + initial + dishes.map { it.category }).distinct()
        }

    fun selectCategory(value: String, fromOverflow: Boolean): OrderUiState = copy(
        category = value,
        promotedCategories = if (fromOverflow) listOf(value) + (promotedCategories - value)
            else promotedCategories,
    )

    val visibleDishes get() = dishes.filter {
        val matches = when (category) {
            ALL -> true
            HITS -> it.hit
            else -> it.category == category
        }
        matches && it.name.contains(search.trim(), ignoreCase = true)
    }
}

sealed interface OrderAction {
    data class OpenPayment(val number: Int, val byGuest: Boolean = false) : OrderAction
    data class AcceptPayment(val order: Order, val request: PaymentRequest) : OrderAction
    data object ClearPaymentNotice : OrderAction
    data object ClosePayment : OrderAction
    data object SendToKitchen : OrderAction
    data object CancelOrder : OrderAction
    data class Create(val employee: String) : OrderAction
    data class ShowDetails(val number: Int) : OrderAction
    data object ClearBalanceWarning : OrderAction
    data object CloseDetails : OrderAction
    data class Resume(val order: Order) : OrderAction
    data class Advance(val order: Order) : OrderAction
    data class Search(val value: String) : OrderAction
    data class Category(val value: String, val fromOverflow: Boolean = false) : OrderAction
    data class SelectType(val type: OrderType) : OrderAction
    data class SelectTable(val number: Int) : OrderAction
    data class SelectGuest(val number: Long) : OrderAction
    data object OpenGuestProfile : OrderAction
    data object CloseGuestProfile : OrderAction
    data class SetGuestProfile(val number: Long, val profileId: Long?, val draft: NewGuestProfile? = null) : OrderAction
    data object AddGuest : OrderAction
    data class RemoveGuest(val number: Long) : OrderAction
    data object ConfirmGuestRemoval : OrderAction
    data object CancelGuestRemoval : OrderAction
    data class Configure(val dishId: String, val lineId: String? = null) : OrderAction
    data class SelectOption(val id: String, val delta: Int = 1) : OrderAction
    data class Comment(val value: String) : OrderAction
    data object SaveModifiers : OrderAction
    data object CancelModifiers : OrderAction
    data class Add(val dish: Dish) : OrderAction
    data class Change(val id: String, val delta: Int) : OrderAction
    data class Remove(val id: String) : OrderAction
    data object Retry : OrderAction
}
