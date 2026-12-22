package com.example.gastroflow.pos.pages.order.model

import com.example.gastroflow.pos.entities.menu.model.*
import com.example.gastroflow.pos.entities.order.model.LineModifier
import com.example.gastroflow.pos.entities.order.model.OrderLine

data class ModifierDraft(
    val dish: Dish,
    val original: OrderLine? = null,
    val counts: Map<String, Int> = initialCounts(dish, original),
) {
    fun count(option: ModifierOption) = counts[option.id] ?: 0

    // При повторном открытии сохраняем цену уже выбранной порции.
    fun priceDelta(option: ModifierOption) =
        original?.modifiers?.find { it.optionId == option.id }?.priceDelta ?: option.priceDelta

    fun select(optionId: String, delta: Int = 1): ModifierDraft {
        val group = dish.groups.find { group -> group.options.any { it.id == optionId } } ?: return this
        val updated = counts.toMutableMap()
        val current = counts[optionId] ?: 0
        when (group.kind) {
            ModifierKind.Size, ModifierKind.Single -> {
                group.options.forEach { updated.remove(it.id) }
                updated[optionId] = 1
            }
            ModifierKind.Extras -> updated[optionId] = (current + delta).coerceIn(0, MAX_EXTRA)
            else -> updated[optionId] = 1 - current
        }
        return copy(counts = updated)
    }

    // Порядок задаётся меню, поэтому разные последовательности нажатий дают одну строку.
    fun toLine(): OrderLine {
        val modifiers = dish.groups.flatMap { group ->
            group.options.mapNotNull { option ->
                val count = count(option)
                val excluded = group.kind == ModifierKind.Ingredients && count == 0
                val show = excluded || (count > 0 && (group.kind == ModifierKind.Size || !option.isDefault))
                if (!show) return@mapNotNull null
                val title = if (excluded) option.exclusion ?: "Убрать: ${option.title}" else option.title
                if (group.kind == ModifierKind.Size) {
                    original?.modifiers?.find { it.optionId == option.id }?.let { return@mapNotNull it }
                }
                LineModifier(option.id, title, if (excluded) 0 else option.priceDelta,
                    count.coerceAtLeast(1), excluded, !excluded && option.isDefault)
            }
        }
        val base = original?.let { it.unitPrice - it.modifiers.sumOf { m -> m.total } } ?: dish.price
        return OrderLine(original?.id.orEmpty(), dish.id, original?.name ?: dish.name,
            base + modifiers.sumOf { it.total }, original?.quantity ?: 1, modifiers, original?.comment.orEmpty())
    }

    companion object {
        const val MAX_EXTRA = 99
        private fun initialCounts(dish: Dish, line: OrderLine?) = buildMap {
            for (group in dish.groups) {
                val saved = line?.modifiers.orEmpty().filter { item -> group.options.any { it.id == item.optionId } }
                val single = group.kind == ModifierKind.Size || group.kind == ModifierKind.Single
                if (!single || saved.isEmpty()) group.options.filter { it.isDefault }.forEach { put(it.id, 1) }
                for (item in saved) put(item.optionId, if (item.excluded) 0 else item.count)
            }
        }
    }
}
