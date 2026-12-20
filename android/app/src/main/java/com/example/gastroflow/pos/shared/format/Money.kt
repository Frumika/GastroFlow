package com.example.gastroflow.pos.shared.format

internal fun Long.money(): String {
    val rubles = (this / 100).toString().reversed().chunked(3).joinToString(" ").reversed()
    val cents = this % 100
    return if (cents == 0L) "$rubles ₽" else "$rubles,${cents.toString().padStart(2, '0')} ₽"
}
