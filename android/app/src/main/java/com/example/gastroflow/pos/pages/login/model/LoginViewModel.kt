package com.example.gastroflow.pos.pages.login.model

import androidx.lifecycle.ViewModel
import com.example.gastroflow.pos.entities.employee.data.EmployeeThemePreferences
import com.example.gastroflow.pos.entities.employee.data.DemoEmployees
import com.example.gastroflow.pos.entities.employee.model.Employee
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal const val PIN_LENGTH = 4

data class LoginUiState(
    val employee: Employee? = null,
    val darkTheme: Boolean = false,
    val digitCount: Int = 0,
    val invalidPin: Boolean = false,
)

class LoginViewModel(private val themes: EmployeeThemePreferences) : ViewModel() {
    private val state = MutableStateFlow(LoginUiState())
    val uiState = state.asStateFlow()

    // В UI передаём только длину PIN. Сам код не сохраняем при завершении процесса.
    private var pin = ""

    fun enterDigit(digit: Int) {
        if (state.value.employee != null || digit !in 0..9) return
        pin += digit
        if (pin.length < PIN_LENGTH) {
            state.value = LoginUiState(digitCount = pin.length)
            return
        }

        val employee = DemoEmployees.authenticate(pin)
        pin = ""
        state.value = LoginUiState(
            employee = employee,
            darkTheme = employee != null && themes.isDark(employee.id),
            invalidPin = employee == null,
        )
    }

    fun toggleTheme() {
        val current = state.value
        val employee = current.employee ?: return
        val dark = !current.darkTheme
        themes.setDark(employee.id, dark)
        state.value = current.copy(darkTheme = dark)
    }

    fun erase() {
        if (state.value.employee != null) return
        pin = pin.dropLast(1)
        state.value = LoginUiState(digitCount = pin.length)
    }

    fun reset() {
        if (state.value.employee != null) return
        pin = ""
        state.value = LoginUiState()
    }

    fun signOut() {
        pin = ""
        state.value = LoginUiState()
    }
}
