package com.example.gastroflow.pos.app.ui.gastroflowapp

import androidx.compose.runtime.*
import com.example.gastroflow.pos.app.ui.appcontent.AppContent
import com.example.gastroflow.pos.pages.login.model.LoginUiState
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.shared.theme.ThemeMode
import com.example.gastroflow.pos.pages.login.ui.LoginRoute
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.shared.theme.AppTheme


@Composable
fun GastroFlowApp(
    loginViewModel: LoginViewModel,
    login: LoginUiState,
    orderViewModel: () -> OrderViewModel,
    historyViewModel: () -> HistoryViewModel,
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(login.error) {
        if (login.employee != null && login.error != null) {
            android.widget.Toast.makeText(context, login.error, android.widget.Toast.LENGTH_LONG).show()
            loginViewModel.clearError()
        }
    }
    AppTheme(if (login.darkTheme) ThemeMode.Dark else ThemeMode.Light) {
        LoginRoute(loginViewModel, login) { employee ->
            val orders = orderViewModel()
            val history = historyViewModel()
            AppContent(employee, orders, history, login.darkTheme, loginViewModel::toggleTheme) { closeShift ->
                orders.resetSessionUi()
                history.reset()
                loginViewModel.signOut(closeShift)
            }
        }
    }
}
