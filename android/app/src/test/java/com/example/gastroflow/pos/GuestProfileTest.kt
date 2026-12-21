package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import org.junit.Assert.*
import org.junit.Test

class GuestProfileTest {
    @Test fun nameAndPhoneRequiredButSurnameOptional() {
        val draft = NewGuestProfile("Мария", "", "+7 (900) 123-45-67")
        assertTrue(draft.valid)
        assertFalse(draft.copy(firstName = "  ").valid)
        for (invalid in listOf("", "123", "1234567890123456", "1234567а", "7+9123456789")) {
            assertFalse(draft.copy(phone = invalid).valid)
        }
    }

    @Test fun searchIgnoresCaseAndPhoneFormatting() {
        val profile = GuestProfile(1, "Мария Соколова", "+7 (900) 123-45-67")
        assertTrue(profile.matches("  МАРИ "))
        assertTrue(profile.matches("сокол"))
        assertTrue(profile.matches("900123"))
        assertTrue(profile.matches("123 45"))
        assertFalse(profile.matches("Николай"))
    }

    @Test fun namingGuestPreservesTheirOrderNumber() {
        val guest = Guest(5, emptyList())
        assertEquals("Гость 5", guest.displayName)
        assertEquals("Мария", guest.copy(profileName = "Мария").displayName)
    }
}
