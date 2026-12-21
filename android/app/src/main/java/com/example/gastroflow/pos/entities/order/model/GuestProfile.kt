package com.example.gastroflow.pos.entities.order.model

data class GuestProfile(val id: Long, val fullName: String, val phone: String) {
    fun matches(query: String): Boolean {
        val text = query.trim()
        return fullName.contains(text, ignoreCase = true) ||
            (text.all { it in PHONE_CHARS } && phone.filter(Char::isDigit).contains(text.filter(Char::isDigit)))
    }
}

private const val PHONE_CHARS = "0123456789 +-()"

data class NewGuestProfile(val firstName: String, val lastName: String, val phone: String) {
    val digits get() = phone.filter(Char::isDigit)
    val validPhone get() = digits.length in 7..15 && phone.trim().removePrefix("+").all {
        it in PHONE_CHARS && it != '+'
    }
    val valid get() = firstName.isNotBlank() && validPhone
}
