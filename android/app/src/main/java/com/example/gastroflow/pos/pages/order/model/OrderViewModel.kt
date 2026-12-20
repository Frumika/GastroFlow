package com.example.gastroflow.pos.pages.order.model

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gastroflow.pos.entities.menu.data.MenuRepository
import com.example.gastroflow.pos.entities.order.data.OrderRepository
import com.example.gastroflow.pos.entities.order.model.Guest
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

    private fun load() {
        observation?.cancel()
        state.update { it.copy(loading = true, error = null) }
        observation = runDatabase {
            menu.seed()
            orders.initialize()
            combine(menu.dishes, orders.order) { dishes, order -> dishes to order }
                .collect { (dishes, order) ->
                    state.update { it.copy(dishes = dishes, order = order, loading = false) }
                }
        }
    }

    fun resetSessionUi() {
        state.update {
            it.copy(search = "", category = HITS, promotedCategories = emptyList(), pendingGuestRemoval = null)
        }
    }

    fun handle(action: OrderAction) {
        when (action) {
            is OrderAction.Search -> state.update { it.copy(search = action.value) }
            is OrderAction.Category -> state.update { it.selectCategory(action.value, action.fromOverflow) }
            is OrderAction.SelectType -> write { orders.selectType(action.type) }
            is OrderAction.SelectTable -> write { orders.selectTable(action.number) }
            is OrderAction.SelectGuest -> write { orders.select(action.number) }
            OrderAction.AddGuest -> write { orders.addGuest() }
            is OrderAction.RemoveGuest -> removeGuest(action.number)
            OrderAction.CancelGuestRemoval -> state.update { it.copy(pendingGuestRemoval = null) }
            OrderAction.ConfirmGuestRemoval -> {
                val guest = state.value.pendingGuestRemoval ?: return
                state.update { it.copy(pendingGuestRemoval = null) }
                removeGuest(guest.number, guest)
            }
            is OrderAction.Add -> write {
                with(action.dish) { orders.add(id, name, price) }
            }
            is OrderAction.Change -> write { orders.change(action.id, action.delta) }
            is OrderAction.Remove -> write { orders.remove(action.id) }
            OrderAction.Retry -> load()
        }
    }

    private fun removeGuest(number: Long, confirmed: Guest? = null) = write {
        val pending = orders.removeGuest(number, confirmed)
        state.update { it.copy(pendingGuestRemoval = pending) }
    }

    private fun write(block: suspend () -> Unit) = runDatabase {
        writes.withLock { block() }
    }

    private fun runDatabase(block: suspend () -> Unit) = viewModelScope.launch {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Order", "Local database operation failed", e)
            state.update { it.copy(loading = false, error = "Не удалось обновить заказ") }
        }
    }
}
