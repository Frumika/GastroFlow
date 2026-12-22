package com.example.gastroflow.pos.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.pages.login.model.LoginUiState
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.shared.theme.ThemeMode
import com.example.gastroflow.pos.pages.login.ui.LoginRoute
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.OrderRoute
import com.example.gastroflow.pos.pages.history.ui.HistoryRoute
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifier
import com.example.gastroflow.pos.widgets.header.ui.AppHeader
import com.example.gastroflow.pos.widgets.header.ui.AppSection
import com.example.gastroflow.pos.widgets.header.ui.profile.ProfileAction

@Composable
fun GastroFlowApp(
    loginViewModel: LoginViewModel,
    login: LoginUiState,
    orderViewModel: () -> OrderViewModel,
    historyViewModel: () -> HistoryViewModel,
) {
    AppTheme(if (login.darkTheme) ThemeMode.Dark else ThemeMode.Light) {
        LoginRoute(loginViewModel, login) { employee ->
            val orders = orderViewModel()
            val history = historyViewModel()
            AppContent(employee, orders, history, login.darkTheme, loginViewModel::toggleTheme) {
                orders.resetSessionUi()
                history.reset()
                loginViewModel.signOut()
            }
        }
    }
}

@Composable
private fun AppContent(
    employee: Employee,
    orderViewModel: OrderViewModel,
    historyViewModel: HistoryViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onExitShift: () -> Unit,
) {
    val notifier = remember { AppNotifier() }
    var section by rememberSaveable { mutableStateOf(AppSection.Orders) }
    Scaffold(
        containerColor = Theme.color.backgroundPrimary,
        topBar = {
            AppHeader(
                section = section,
                onSelect = {
                    orderViewModel.resetSessionUi()
                    historyViewModel.reset()
                    section = it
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
            modifier = Modifier.padding(padding).consumeWindowInsets(padding),
            notifier = notifier,
        ) {
            when (section) {
                AppSection.Orders -> OrderRoute(orderViewModel, employee.fullName)
                AppSection.History -> HistoryRoute(historyViewModel)
                AppSection.Hall -> Text(
                    "Раздел «${section.title}» в разработке",
                    style = Theme.typography.labelLarge,
                    color = Theme.color.fontTertiary,
                )
            }
        }
    }
}
