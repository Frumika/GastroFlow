package com.example.gastroflow.pos.entities.order.data

import androidx.sqlite.db.SimpleSQLiteQuery
import com.example.gastroflow.pos.entities.order.model.*
import java.time.ZoneId

// SQL-фрагменты выбираются только из фиксированного набора. Значения фильтров передаются параметрами.
internal fun OrderFilter.queryBatch(limit: Int, offset: Int): SimpleSQLiteQuery {
    val args = mutableListOf<Any>()
    val conditions = mutableListOf<String>()
    if (history) {
        val zone = ZoneId.systemDefault()
        conditions += "closedAt >= ? AND closedAt < ?"
        args += date.atStartOfDay(zone).toInstant().toEpochMilli()
        args += date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
    } else {
        conditions += "closedAt IS NULL"
    }
    conditions += "EXISTS (SELECT 1 FROM guests g JOIN order_lines l ON l.guestNumber = g.number WHERE g.orderId = o.id)"
    fun match(column: String, value: Any?) {
        if (value != null) {
            conditions += "$column = ?"
            args += value
        }
    }
    match("status", status?.name)
    match("takeaway", type?.let { it == OrderType.Takeaway })
    match("employee", employee)
    match("payment", method?.name)
    match("paymentStatus", paymentStatus?.name)
    val number = query.trim().removePrefix("№").trim()
    if (number.isNotEmpty()) {
        conditions += "instr(CAST(o.id AS TEXT), ?) > 0"
        args += number
    }
    val time = if (history) "closedAt" else "createdAt"
    val sortKey = when (sort?.column) {
        OrderColumn.Time -> time
        OrderColumn.Type -> "takeaway"
        OrderColumn.Employee -> "employee"
        OrderColumn.Payment -> if (history) "COALESCE(payment, '')" else
            "CASE paymentStatus WHEN 'Paid' THEN 2 WHEN 'Partial' THEN 1 ELSE 0 END"
        OrderColumn.Status -> """CASE status WHEN 'Open' THEN 0 WHEN 'Placed' THEN 1
            WHEN 'Cooking' THEN 2 WHEN 'Ready' THEN 3 WHEN 'Issued' THEN 4
            WHEN 'Closed' THEN 5 WHEN 'Cancelled' THEN 6 ELSE 7 END"""
        OrderColumn.Amount -> """(CASE status WHEN 'Cancelled' THEN 0 WHEN 'Refund' THEN -1 ELSE 1 END) *
            (COALESCE((SELECT SUM(l.unitPrice * l.quantity) FROM guests g
            JOIN order_lines l ON l.guestNumber = g.number WHERE g.orderId = o.id), 0)
            - COALESCE((SELECT SUM(discount) FROM payments WHERE orderId = o.id), 0))"""
        null -> null
    }
    val direction = if (sort?.direction == Direction.Ascending) "ASC" else "DESC"
    val ordering = if (sortKey == null) "$time DESC, id DESC" else "$sortKey $direction, id DESC"
    args += limit
    args += offset
    return SimpleSQLiteQuery(
        "SELECT o.* FROM orders o WHERE ${conditions.joinToString(" AND ")} ORDER BY $ordering LIMIT ? OFFSET ?",
        args.toTypedArray(),
    )
}
