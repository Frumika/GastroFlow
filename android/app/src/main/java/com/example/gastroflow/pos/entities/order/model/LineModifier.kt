package com.example.gastroflow.pos.entities.order.model

data class LineModifier(
    val optionId: String,
    val title: String,
    val priceDelta: Long,
    val count: Int,
    val excluded: Boolean,
    val isDefault: Boolean,
) {
    val total get() = priceDelta * count
}

// С версии с изменяемыми базовыми порциями кухня различает и стандартные размеры.
internal fun OrderLine.kitchenKey(includeDefaults: Boolean = true): String = buildString {
    append(dishId.hex())
    for (item in modifiers.filter { includeDefaults || !it.isDefault }.sortedBy { it.optionId }) {
        append("/${item.optionId.hex()}=${if (item.excluded) 0 else item.count}")
    }
    if (comment.isNotEmpty()) append("#${comment.hex()}")
}

private fun String.hex() = encodeToByteArray().joinToString("") {
    (it.toInt() and 255).toString(16).padStart(2, '0').uppercase()
}
