package com.example.gastroflow.pos.pages.login.model

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gastroflow.pos.entities.employee.data.EmployeeSessions
import kotlinx.coroutines.*
import com.example.gastroflow.pos.entities.employee.data.DemoEmployees
import com.example.gastroflow.pos.entities.employee.model.Employee
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch

internal const val PIN_LENGTH = 4

data class LoginUiState(
    val employee: Employee? = null,
    val darkTheme: Boolean = false,
    val digitCount: Int = 0,
    val error: String? = null,
    val invalidPin: Boolean = false,
)

class LoginViewModel(
    private val sessions: EmployeeSessions,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
) : ViewModel() {
    private val state = MutableStateFlow(LoginUiState())
    val uiState = state.asStateFlow()
    val registerLabel = sessions.registerLabel.catch { emit(null) }

    // В UI передаём только длину PIN. Сам код не сохраняем при завершении процесса.
    private var pin = ""

    private var busy = false

    private fun perform(block: suspend () -> Unit) {
        if (busy) return
        busy = true
        viewModelScope.launch(dispatcher) {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state.value = state.value.copy(digitCount = 0, error = "Ошибка базы данных. Повторите действие")
            } finally {
                busy = false
            }
        }
    }

    fun clearError() {
        state.value = state.value.copy(error = null)
    }

    fun enterDigit(digit: Int) {
        if (busy || state.value.employee != null || digit !in 0..9) return
        pin += digit
        if (pin.length < PIN_LENGTH) {
            state.value = LoginUiState(digitCount = pin.length)
            return
        }

        val id = DemoEmployees.idFor(pin)
        pin = ""
        if (id == null) state.value = LoginUiState(invalidPin = true)
        else perform {
            val session = sessions.start(id)
            state.value = LoginUiState(employee = session.employee, darkTheme = session.darkTheme)
        }
    }

    fun toggleTheme() {
        val current = state.value
        val employee = current.employee ?: return
        val dark = !current.darkTheme
        perform {
            sessions.setDark(employee.id, dark)
            state.value = current.copy(darkTheme = dark)
        }
    }

    fun erase() {
        if (busy || state.value.employee != null) return
        pin = pin.dropLast(1)
        state.value = LoginUiState(digitCount = pin.length)
    }

    fun reset() {
        if (busy || state.value.employee != null) return
        pin = ""
        state.value = LoginUiState()
    }

    fun signOut() {
        val employee = state.value.employee ?: return
        perform {
            sessions.finish(employee)
            state.value = LoginUiState()
        }
    }
}
