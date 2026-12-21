package com.example.gastroflow.pos.pages.login.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import com.example.gastroflow.pos.pages.login.model.LoginUiState
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import kotlinx.coroutines.delay

@Composable
fun LoginRoute(
    viewModel: LoginViewModel,
    state: LoginUiState,
    signedIn: @Composable (Employee) -> Unit,
) {
    val employee = state.employee
    if (employee != null) {
        signedIn(employee)
        return
    }

    if (state.invalidPin) {
        LaunchedEffect(Unit) {
            delay(1_500)
            if (viewModel.uiState.value.invalidPin) viewModel.reset()
        }
    }

    LoginScreen(
        state = state,
        onDigit = viewModel::enterDigit,
        onReset = viewModel::reset,
        onErase = viewModel::erase,
    )
}
