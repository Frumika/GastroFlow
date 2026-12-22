package com.example.gastroflow.pos.pages.order.model

import com.example.gastroflow.pos.entities.order.model.Payment

// Суммы вводятся в рублях. Значение процентов хранится в сотых долях процента.
internal fun String.asMinorUnits(): Long? {
    val input = replace(',', '.')
    if (!input.matches(Regex("[0-9]{1,10}(\\.[0-9]{0,2})?"))) return null
    return input.substringBefore('.').toLong() * 100 +
        input.substringAfter('.', "").padEnd(2, '0').toLong()
}

internal fun Long.asInput(): String = if (this % 100 == 0L) (this / 100).toString()
    else "${this / 100},${(this % 100).toString().padStart(2, '0')}"

internal fun discountAmount(base: Long, input: String, percent: Boolean): Long? {
    val value = input.ifEmpty { "0" }.asMinorUnits() ?: return null
    val amount = if (percent) {
        if (value > 10_000) return null
        base / 10_000 * value + (base % 10_000 * value + 5_000) / 10_000
    } else value
    return amount.takeIf { it in 0 until base }
}

internal fun quickAmounts(due: Long): List<Long> {
    val denominations = listOf(10_000L, 50_000L, 100_000L, 200_000L, 500_000L, 1_000_000L)
    val step = denominations.firstOrNull { it * 5 >= due } ?: 1_000_000L
    return (denominations.filter { it >= step }.map { (due / it + 1) * it } +
        (1..3).map { (due / step + it) * step }).distinct().take(3)
}

internal enum class TenderField { Cash, Card }

internal data class Tender(
    val cash: Long,
    val card: Long,
    val change: Long,
    val cardExceedsDue: Boolean,
) {
    val method: Payment? get() = when {
        cardExceedsDue || (cash == 0L && card == 0L) -> null
        card == 0L -> Payment.Cash
        cash == 0L -> Payment.Card
        else -> Payment.Mixed
    }
}

// Храним только введённую сумму. Ноль явно выбирает оплату вторым способом.
internal fun calculateTender(due: Long, field: TenderField, input: String): Tender {
    val amount = input.asMinorUnits()
    if (amount == null || due <= 0) return Tender(0, 0, 0, false)
    val rest = (due - amount).coerceAtLeast(0)
    return when (field) {
        TenderField.Cash -> Tender(amount, rest, (amount - due).coerceAtLeast(0), false)
        TenderField.Card -> Tender(rest, amount, 0, amount > due)
    }
}
