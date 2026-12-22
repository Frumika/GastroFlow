package com.example.gastroflow.pos

import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.entities.order.model.GuestProfile
import com.example.gastroflow.pos.entities.order.model.NewGuestProfile
import androidx.compose.ui.text.AnnotatedString
import com.example.gastroflow.pos.entities.order.model.localPhoneDigits
import com.example.gastroflow.pos.pages.order.ui.editor.orderpanel.GuestPhoneMask
import com.example.gastroflow.pos.pages.order.ui.editor.orderpanel.displayGuestPhone
import org.junit.Assert.*
import org.junit.Test

class GuestProfileTest {
    @Test fun onlyFirstNameIsRequired() {
        val draft = NewGuestProfile("Мария", "", "+7 (900) 123-45-67")
        assertTrue(draft.valid)
        assertFalse(draft.copy(firstName = "  ").valid)
        assertTrue(NewGuestProfile("Мария", "").valid)
        assertEquals("", NewGuestProfile("Мария", "").storedPhone)
        assertEquals("+79001234567", draft.storedPhone)
        for (invalid in listOf("+7", "123", "1234567", "1234567890123456", "1234567а", "7+9123456789")) {
            assertFalse(draft.copy(phone = invalid).valid)
        }
    }

    @Test fun phoneFormattingAndCursorFollowTheEnteredDigits() {
        val digits = "9991234567"
        val expected = listOf("", "+7 (9", "+7 (99", "+7 (999", "+7 (999) 1", "+7 (999) 12",
            "+7 (999) 12-3", "+7 (999) 12-34", "+7 (999) 12-34-5", "+7 (999) 12-34-56", "+7 (999) 12-34-567")
        expected.forEachIndexed { count, text ->
            val transformed = GuestPhoneMask.filter(AnnotatedString(digits.take(count)))
            assertEquals(text, transformed.text.text)
            val mapping = transformed.offsetMapping
            for (i in 0..count) assertEquals(i, mapping.transformedToOriginal(mapping.originalToTransformed(i)))
            for (i in 0..text.length) assertTrue(mapping.transformedToOriginal(i) in 0..count)
        }
    }

    @Test fun acceptsPastedAndLegacyNumbers() {
        for (value in listOf("+7 (999) 123-45-67", "89991234567", "9991234567", "+79991234567")) {
            assertEquals("9991234567", value.localPhoneDigits())
            assertEquals("+7 (999) 12-34-567", value.displayGuestPhone())
        }
        assertEquals("1234567", "1234567".displayGuestPhone())
        assertFalse(GuestProfile(1, "Анна", "").matches("999"))
    }

    @Test fun searchIgnoresCaseAndPhoneFormatting() {
        val profile = GuestProfile(1, "Мария Соколова", "+7 (900) 123-45-67")
        assertTrue(profile.matches("  МАРИ "))
        assertTrue(profile.matches("сокол"))
        assertTrue(profile.matches("900123"))
        assertTrue(profile.matches("89001234567"))
        assertTrue(profile.matches("123 45"))
        assertFalse(profile.matches("Николай"))
    }

    @Test fun namingGuestPreservesTheirOrderNumber() {
        val guest = Guest(5, emptyList())
        assertEquals("Гость 5", guest.displayName)
        assertEquals("Мария", guest.copy(profileName = "Мария").displayName)
    }
}
