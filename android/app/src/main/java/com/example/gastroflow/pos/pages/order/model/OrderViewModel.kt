package com.example.gastroflow.pos.pages.order.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.entities.order.data.BelowPaidAmount
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderFilter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class OrderViewModel(
    private val menu: MenuRepository,
    private val orders: OrderRepository,
) : ViewModel() {
    private val state = MutableStateFlow(OrderUiState())
    val uiState = state.asStateFlow()
    // Смена гостя и следующие нажатия на блюда должны попасть в БД по порядку.
    private val writes = Mutex()
    private var observation: Job? = null

    init {
        load()
    }

    fun observeDetails(number: Int) = orders.observe(number).catch {
        if (it is CancellationException) throw it
        Log.e("Order", "Cannot load order details", it)
        state.update { current -> current.copy(error = "Не удалось загрузить заказ") }
    }

    fun list(filter: OrderFilter, limit: StateFlow<Int>) = orders.list(filter, limit).catch {
        if (it is CancellationException) throw it
        Log.e("Order", "Cannot load orders", it)
        state.update { current -> current.copy(error = "Не удалось загрузить заказы") }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    private fun load() {
        observation?.cancel()
        state.update { it.copy(loading = true, error = null) }
        observation = runDatabase {
            menu.seed()
            orders.initialize()
            val editing = state.map { it.editing }.distinctUntilChanged().flatMapLatest { id ->
                if (id == null) flowOf(null) else orders.observe(id)
            }
            val selection = state.map { it.category }.distinctUntilChanged().flatMapLatest { category ->
                menu.dishes(category).map { category to it }
            }
            combine(selection, editing, menu.categories, orders.tables) { (category, dishes), order, names, tables ->
                state.update {
                    if (it.editing != order?.number || it.category != category) it
                    else if (names.isNotEmpty() && category !in names) it.selectCategory(names.first(), false)
                    else if (order != null && !order.canEdit) it.copy(editing = null, choosingTable = false, draft = null, loading = false,
                        guestProfiles = null, pendingGuestRemoval = null, search = "", category = HITS)
                    else {
                        val draft = it.draft?.takeIf { draft ->
                            order?.selected == it.order.selected && (draft.original == null ||
                                order?.guest?.lines?.contains(draft.original) == true)
                        }
                        it.copy(menuCategories = names, tables = tables, dishes = dishes,
                            order = order ?: Order(emptyList(), 1), loading = false, draft = draft)
                    }
                }
            }.collect()
        }
    }

    private var creating: Job? = null

    fun resetSessionUi() {
        creating?.cancel()
        state.update {
            it.copy(editing = null, choosingTable = false, draft = null, details = null, paymentOrder = null, loading = it.loading && it.editing == null, search = "",
                category = HITS, promotedCategories = emptyList(), guestProfiles = null, pendingGuestRemoval = null)
        }
    }

    fun handle(action: OrderAction) {
        val editor = state.value.editing?.let(orders::editor)
        when (action) {
            is OrderAction.Create -> if (creating?.isActive != true) {
                creating = write {
                    val id = orders.create(action.employee, action.tableNumber)
                    state.update { it.copy(editing = id, loading = true) }
                }
            }
            is OrderAction.OpenPayment -> state.update {
                it.copy(paymentOrder = action.number, payByGuest = action.byGuest)
            }
            is OrderAction.AcceptPayment -> acceptPayment(action)
            OrderAction.ClearPaymentNotice -> state.update { it.copy(paymentNotice = null) }
            OrderAction.ClosePayment -> state.update { it.copy(paymentOrder = null) }
            OrderAction.ClearBalanceWarning -> state.update { it.copy(balanceWarning = false) }
            is OrderAction.ShowDetails -> state.update { it.copy(details = action.number) }
            OrderAction.CloseDetails -> state.update { it.copy(details = null) }
            is OrderAction.Resume -> if (action.order.canEdit) {
                state.update { it.copy(editing = action.order.number, details = null, loading = true) }
            }
            OrderAction.CancelOrder, OrderAction.PlaceWithoutPayment -> {
                val id = state.value.editing ?: state.value.details ?: return
                if (state.value.editing != null) state.update { it.copy(loading = true) }
                write {
                    if (action == OrderAction.CancelOrder) orders.cancel(id) else orders.placeWithoutPayment(id)
                    if (state.value.editing == id) resetSessionUi()
                    else state.update { if (it.details == id) it.copy(details = null) else it }
                }
            }
            is OrderAction.Advance -> write { orders.advance(action.order) }
            is OrderAction.Search -> state.update { it.copy(search = action.value) }
            is OrderAction.Category -> state.update { it.selectCategory(action.value, action.fromOverflow) }
            is OrderAction.SelectType -> write { editor?.selectType(action.type) }
            OrderAction.OpenHall -> if (editor != null) state.update { it.copy(choosingTable = true) }
            OrderAction.CloseHall -> state.update { it.copy(choosingTable = false) }
            is OrderAction.SelectTable -> {
                if (action.number !in state.value.tables) return
                state.update { it.copy(choosingTable = false) }
                write { editor?.selectTable(action.number) }
            }
            is OrderAction.SelectGuest -> write { editor?.select(action.number) }
            OrderAction.OpenGuestProfile -> {
                val id = state.value.editing ?: return
                write {
                    val profiles = orders.profiles()
                    state.update { if (it.editing == id) it.copy(guestProfiles = profiles) else it }
                }
            }
            OrderAction.CloseGuestProfile -> state.update { it.copy(guestProfiles = null) }
            is OrderAction.SetGuestProfile -> {
                if (state.value.guestProfiles == null || editor == null) return
                state.update { it.copy(guestProfiles = null) }
                write { editor.setProfile(action.number, action.profileId, action.draft) }
            }
            OrderAction.AddGuest -> write { editor?.addGuest() }
            is OrderAction.RemoveGuest -> removeGuest(action.number)
            OrderAction.CancelGuestRemoval -> state.update { it.copy(pendingGuestRemoval = null) }
            OrderAction.ConfirmGuestRemoval -> {
                val guest = state.value.pendingGuestRemoval ?: return
                state.update { it.copy(pendingGuestRemoval = null) }
                removeGuest(guest.number, guest)
            }
            is OrderAction.Configure -> write {
                // Строка заказа может относиться к другой категории.
                val dish = menu.find(action.dishId) ?: return@write
                state.update { current ->
                    if (current.editing == null) return@update current
                    val line = action.lineId?.let { id ->
                        current.order.guest?.lines?.find { it.id == id && it.dishId == dish.id } ?: return@update current
                    }
                    current.copy(draft = ModifierDraft(dish, line))
                }
            }
            is OrderAction.SelectOption -> state.update {
                it.copy(draft = it.draft?.select(action.id, action.delta))
            }
            OrderAction.CancelModifiers -> state.update { it.copy(draft = null) }
            OrderAction.SaveModifiers -> {
                val line = state.value.draft?.toLine() ?: return
                state.update { it.copy(draft = null) }
                write { editor?.configure(line) }
            }
            is OrderAction.Add -> write { editor?.configure(ModifierDraft(action.dish).toLine()) }
            is OrderAction.Change -> write { editor?.change(action.id, action.delta) }
            is OrderAction.Remove -> write { editor?.remove(action.id) }
            OrderAction.Retry -> load()
        }
    }

    private fun acceptPayment(action: OrderAction.AcceptPayment) {
        val number = action.order.number
        if (state.value.paying || state.value.paymentOrder != number) return
        state.update { it.copy(paying = true) }
        write {
            try {
                val result = orders.pay(action.order, action.request)
                if (state.value.paymentOrder != number) return@write
                if (result?.complete == true) resetSessionUi()
                val message = when {
                    result == null -> "Счёт изменился. Проверьте сумму перед оплатой"
                    result.complete -> "Заказ № $number оплачен"
                    else -> {
                        val payer = action.order.guests.find { it.number == action.request.guest }
                        payer?.let { "Оплата принята · ${it.displayName}" } ?: "Оплата принята"
                    }
                }
                state.update { it.copy(paymentNotice = message) }
            } finally {
                state.update { it.copy(paying = false) }
            }
        }
    }

    private fun removeGuest(number: Long, confirmed: Guest? = null) {
        val id = state.value.editing ?: return
        write {
            val pending = orders.editor(id).removeGuest(number, confirmed)
            state.update { if (it.editing == id) it.copy(pendingGuestRemoval = pending) else it }
        }
    }

    private fun write(block: suspend () -> Unit) = runDatabase {
        writes.withLock { block() }
    }

    private fun runDatabase(block: suspend () -> Unit) = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (_: BelowPaidAmount) {
            state.update { it.copy(pendingGuestRemoval = null, balanceWarning = true) }
        } catch (e: Exception) {
            Log.e("Order", "Local database operation failed", e)
            state.update { it.copy(loading = false, error = "Не удалось обновить заказ") }
        }
    }
}
