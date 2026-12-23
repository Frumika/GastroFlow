package com.example.gastroflow.pos.pages.order.model

import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderType
import com.example.gastroflow.pos.entities.order.model.PaymentRequest

const val HITS = "Хиты"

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
    val choosingTable: Boolean = false,
    val tables: List<Int> = emptyList(),
    val menuCategories: List<String> = emptyList(),
    val dishes: List<Dish> = emptyList(),
    val search: String = "",
    val category: String = HITS,
    val promotedCategories: List<String> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null,
) {
    val categories: List<String>
        get() = (promotedCategories.filter { it in menuCategories } + menuCategories).distinct()

    fun selectCategory(value: String, fromOverflow: Boolean): OrderUiState = copy(
        category = value,
        dishes = if (category == value) dishes else emptyList(),
        promotedCategories = if (fromOverflow) listOf(value) + (promotedCategories - value)
            else promotedCategories,
    )

    val visibleDishes get() = dishes.filter {
        it.name.contains(search.trim(), ignoreCase = true)
    }
}

sealed interface OrderAction {
    data class OpenPayment(val number: Int, val byGuest: Boolean = false) : OrderAction
    data class AcceptPayment(val order: Order, val request: PaymentRequest) : OrderAction
    data object ClearPaymentNotice : OrderAction
    data object ClosePayment : OrderAction
    data object PlaceWithoutPayment : OrderAction
    data object CancelOrder : OrderAction
    data class Create(val employee: String, val tableNumber: Int? = null) : OrderAction
    data class ShowDetails(val number: Int) : OrderAction
    data object ClearBalanceWarning : OrderAction
    data object CloseDetails : OrderAction
    data class Resume(val order: Order) : OrderAction
    data class Advance(val order: Order) : OrderAction
    data class Search(val value: String) : OrderAction
    data class Category(val value: String, val fromOverflow: Boolean = false) : OrderAction
    data class SelectType(val type: OrderType) : OrderAction
    data object OpenHall : OrderAction
    data object CloseHall : OrderAction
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
    data object SaveModifiers : OrderAction
    data object CancelModifiers : OrderAction
    data class Add(val dish: Dish) : OrderAction
    data class Change(val id: String, val delta: Int) : OrderAction
    data class Remove(val id: String) : OrderAction
    data object Retry : OrderAction
}
