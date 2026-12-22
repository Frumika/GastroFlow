package com.example.gastroflow.pos.widgets.orderlist.ui

import com.example.gastroflow.pos.entities.order.model.Order
import java.time.Instant
import java.time.ZoneId

internal fun Order.localTime() = Instant.ofEpochMilli(closedAt ?: createdAt).atZone(ZoneId.systemDefault())
