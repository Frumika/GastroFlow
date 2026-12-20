package com.example.gastroflow.pos

import com.example.gastroflow.pos.pages.login.model.LoginUiState
import com.example.gastroflow.pos.pages.login.model.LoginViewModel
import org.junit.Assert.*
import org.junit.Test

class LoginViewModelTest {
    private val login = LoginViewModel()
    private val state get() = login.uiState.value
    private fun enter(code: String) = code.forEach { login.enterDigit(it.digitToInt()) }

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
