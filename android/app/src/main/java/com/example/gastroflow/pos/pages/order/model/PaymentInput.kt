package com.example.gastroflow.pos.pages.order.model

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
