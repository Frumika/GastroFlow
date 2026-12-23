package com.example.gastroflow.pos.app.ui.appcontent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.app.ui.AppSection
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.pages.hall.ui.HallScreen
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.pages.history.ui.HistoryRoute
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.OrderRoute
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifier
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import com.example.gastroflow.pos.widgets.header.ui.AppHeader
import com.example.gastroflow.pos.widgets.header.ui.profile.ProfileAction


@Composable
fun AppContent(
    employee: Employee,
    orderViewModel: OrderViewModel,
    historyViewModel: HistoryViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onExitShift: () -> Unit,
) {
    val notifier = remember { AppNotifier() }
    var tab by rememberSaveable { mutableStateOf(AppSection.Orders) }
    val state by orderViewModel.uiState.collectAsStateWithLifecycle()
    val section = if (state.choosingTable) AppSection.Hall else tab

    fun returnToOrders() {
        orderViewModel.handle(OrderAction.CloseHall)
        tab = AppSection.Orders
    }
    Scaffold(
        containerColor = AppContentStyle.backgroundColor,
        topBar = {
            AppHeader(
                section = section,
                onSelect = {
                    if (state.choosingTable && it != AppSection.History) {
                        if (it == AppSection.Orders) returnToOrders()
                    } else {
                        orderViewModel.resetSessionUi()
                        historyViewModel.reset()
                        tab = it
                    }
                },
                employee = employee,
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
                onProfileAction = { action ->
                    if (action == ProfileAction.ExitShift) onExitShift()
                    else notifier.show("Действия профиля пока недоступны")
                },
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                ),
            )
        },
    ) { padding ->
        AppNotifierHost(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
            notifier = notifier,
        ) {
            when (section) {
                AppSection.Orders -> OrderRoute(orderViewModel, employee.fullName)
                AppSection.History -> HistoryRoute(historyViewModel)
                AppSection.Hall -> {
                    BackHandler { returnToOrders() }
                    HallScreen(
                        tables = state.tables,
                        selectedTable = state.order.tableNumber.takeIf { state.choosingTable },
                        loading = state.loading,
                        error = state.error,
                        onRetry = { orderViewModel.handle(OrderAction.Retry) },
                        onBack = ::returnToOrders,
                        onSelect = { number ->
                            val action = if (state.choosingTable) OrderAction.SelectTable(number)
                                else OrderAction.Create(employee.fullName, number)
                            orderViewModel.handle(action)
                            tab = AppSection.Orders
                        },
                    )
                }
            }
        }
    }
}
