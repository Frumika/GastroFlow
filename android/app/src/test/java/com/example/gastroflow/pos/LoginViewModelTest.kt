package com.example.gastroflow.pos

import com.example.gastroflow.pos.pages.login.model.LoginUiState
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import com.example.gastroflow.pos.entities.employee.data.*
import com.example.gastroflow.pos.entities.employee.model.Employee
import kotlinx.coroutines.Dispatchers
import org.junit.Assert.*
import org.junit.Test

class LoginViewModelTest {
    private val saved = mutableMapOf<Long, Boolean>()
    private val themes = object : EmployeeSessions {
        override val registerLabel = kotlinx.coroutines.flow.flowOf("Касса № 7")
        override suspend fun start(id: Long): LoginSession {
            val row = DemoEmployees.rows.first { it.id == id }
            return LoginSession(Employee(id, row.name, row.surname, row.role, "09:00", 1), saved[id] ?: false)
        }
        override suspend fun finish(employee: Employee) = Unit
        override suspend fun setDark(id: Long, dark: Boolean) {
            saved[id] = dark
        }
    }
    private val login = LoginViewModel(themes, Dispatchers.Unconfined)
    private val state get() = login.uiState.value
    private fun enter(code: String) = code.forEach { login.enterDigit(it.digitToInt()) }

    @Test
    fun themeFollowsEmployeeAcrossSessionsAndViewModelRecreation() {
        login.toggleTheme()
        assertTrue(saved.isEmpty())
        enter("1234")
        assertFalse(state.darkTheme)
        login.toggleTheme()
        assertTrue(state.darkTheme)
        login.signOut()
        assertFalse(state.darkTheme)
        enter("1111")
        assertFalse(state.darkTheme)
        login.toggleTheme()
        login.toggleTheme()
        login.signOut()
        enter("0000")
        assertFalse(state.darkTheme)
        val restored = LoginViewModel(themes, Dispatchers.Unconfined)
        "1234".forEach { restored.enterDigit(it.digitToInt()) }
        assertTrue(restored.uiState.value.darkTheme)
        restored.signOut()
        "1111".forEach { restored.enterDigit(it.digitToInt()) }
        assertFalse(restored.uiState.value.darkTheme)
    }

    @Test
    fun ownerPinKeepsLeadingZerosAndRequiresFourDigits() {
        enter("000")
        assertEquals(LoginUiState(digitCount = 3), state)
        enter("0")
        assertEquals("Владелец", state.employee?.role)
        assertEquals(0, state.digitCount)
        assertFalse(state.invalidPin)
    }

    @Test
    fun anotherEmployeeCanEnterOnlyAfterSignOut() {
        enter("1234")
        val first = requireNotNull(state.employee)
        assertEquals("Кассир", first.role)
        enter("1111")
        assertEquals(first, state.employee)
        login.signOut()
        assertEquals(LoginUiState(), state)
        enter("1111")
        assertEquals("Кассир", state.employee?.role)
        assertNotEquals(first.fullName, state.employee?.fullName)
    }

    @Test
    fun firstDigitAfterErrorStartsNewAttempt() {
        enter("9999")
        assertEquals(LoginUiState(invalidPin = true), state)
        enter("1")
        assertEquals(LoginUiState(digitCount = 1), state)
        enter("234")
        assertEquals("Анна Котова", state.employee?.fullName)
    }

    @Test
    fun eraseOnlyRemovesLastDigitAndResetStartsOver() {
        login.erase()
        enter("199")
        login.reset()
        assertEquals(LoginUiState(), state)
        enter("129")
        login.erase()
        assertEquals(2, state.digitCount)
        enter("34")
        assertNotNull(state.employee)
    }

    @Test
    fun resetOrEraseClearsErrorWithoutRestoringWrongPin() {
        enter("9999")
        login.reset()
        assertEquals(LoginUiState(), state)
        enter("9999")
        login.erase()
        assertEquals(LoginUiState(), state)
    }
}
