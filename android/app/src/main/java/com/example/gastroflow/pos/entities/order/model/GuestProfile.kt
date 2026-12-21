package com.example.gastroflow.pos.entities.order.model

private const val PHONE_CHARS = "0123456789 +-()"

// В поле редактируются только десять цифр после +7. При вставке принимаем и полный номер.
internal fun String.localPhoneDigits(): String? {
    val input = trim()
    if (input.any { it !in PHONE_CHARS } || '+' in input.drop(1)) return null
    val digits = input.filter(Char::isDigit)
    return when {
        input.startsWith("+7") && digits.length <= 11 -> digits.drop(1)
        input.startsWith('+') -> null
        digits.length <= 10 -> digits
        digits.length == 11 && digits.first() in "78" -> digits.drop(1)
        else -> null
    }
}

data class GuestProfile(val id: Long, val fullName: String, val phone: String) {
    fun matches(query: String): Boolean {
        val text = query.trim()
        if (fullName.contains(text, ignoreCase = true)) return true
        val digits = text.filter(Char::isDigit)
        if (digits.isEmpty() || text.any { it !in PHONE_CHARS }) return false
        val stored = phone.filter(Char::isDigit)
        if (stored.contains(digits)) return true
        val local = phone.localPhoneDigits()
        return local?.length == 10 && text.localPhoneDigits() == local
    }
}

data class NewGuestProfile(val firstName: String, val lastName: String, val phone: String = "") {
    val validPhone get() = phone.isBlank() || phone.localPhoneDigits()?.length == 10
    val valid get() = firstName.isNotBlank() && validPhone
    val storedPhone get() = if (phone.isBlank()) "" else "+7" + requireNotNull(phone.localPhoneDigits())
}
