package com.example.gastroflow.pos.pages.order.ui.editor.orderpanel

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import com.example.gastroflow.pos.entities.order.model.localPhoneDigits

private const val PREFIX = "+7 ("

internal fun formatGuestPhone(digits: String): String = buildString {
    if (digits.isEmpty()) return@buildString
    append(PREFIX)
    digits.forEachIndexed { index, digit ->
        when (index) {
            3 -> append(") ")
            5, 7 -> append('-')
        }
        append(digit)
    }
}

internal fun String.displayGuestPhone(): String {
    val local = localPhoneDigits()
    // Сохраняем исходное отображение старых номеров, не подходящих под маску.
    return if (local?.length == 10) formatGuestPhone(local) else this
}

internal val GuestPhoneMask = VisualTransformation { input ->
    val formatted = formatGuestPhone(input.text)
    // Позиции курсора в исходной строке соответствуют границам цифр после префикса.
    val offsets = IntArray(input.length + 1)
    if (input.isNotEmpty()) offsets[0] = PREFIX.length
    var digit = 0
    for (i in PREFIX.length until formatted.length) {
        if (formatted[i].isDigit()) offsets[++digit] = i + 1
    }
    TransformedText(AnnotatedString(formatted), object : OffsetMapping {
        override fun originalToTransformed(offset: Int) = offsets[offset]
        override fun transformedToOriginal(offset: Int) = offsets.indexOfLast { it <= offset }.coerceAtLeast(0)
    })
}
