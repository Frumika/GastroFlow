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

// У стандартной порции нет суффикса, чтобы сохранить сравнение с черновиками до версии 10.
internal fun OrderLine.kitchenKey(): String = buildString {
    append(dishId.hex())
    for (item in modifiers.filterNot { it.isDefault }.sortedBy { it.optionId }) {
        append("/${item.optionId.hex()}=${if (item.excluded) 0 else item.count}")
    }
    if (comment.isNotEmpty()) append("#${comment.hex()}")
}

private fun String.hex() = encodeToByteArray().joinToString("") {
    (it.toInt() and 255).toString(16).padStart(2, '0').uppercase()
}
