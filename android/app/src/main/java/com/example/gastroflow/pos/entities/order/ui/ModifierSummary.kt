package com.example.gastroflow.pos.entities.order.ui

import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.shared.format.money

internal val OrderLine.summary: String get() = buildList {
    for (item in modifiers) add(buildString {
        append(item.title)
        if (item.count > 1) append(" × ${item.count}")
        if (item.total > 0) append(" +${item.total.money()}")
    })
    if (comment.isNotBlank()) add(comment)
}.joinToString(" · ")
