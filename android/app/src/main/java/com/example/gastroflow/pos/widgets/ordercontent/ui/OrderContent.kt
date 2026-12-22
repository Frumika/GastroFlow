package com.example.gastroflow.pos.widgets.ordercontent.ui

import com.example.gastroflow.pos.entities.order.ui.summary
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme

@Composable
fun OrderContent(order: Order, totalLabel: String, modifier: Modifier = Modifier) {
    val colors = Theme.color
    val title = Theme.typography.labelLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold)
    Column(modifier.background(colors.backgroundPrimary, RoundedCornerShape(18.dp))
        .padding(horizontal = 16.dp, vertical = 12.dp)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Состав заказа", Modifier.weight(1f), color = colors.fontTertiary, style = title)
            Text("${order.count} шт.", style = Theme.typography.labelSmall, color = colors.fontDisabled)
        }
        PositionRow("Позиция", "Цена", "Кол-во", "Сумма", heading = true)
        LazyColumn(Modifier.weight(1f)) {
            order.guests.forEach { guest ->
                item(key = "guest-${guest.number}") {
                    Row(Modifier.fillMaxWidth().background(colors.graphicQuadruple, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Text(guest.displayName, Modifier.weight(1f).padding(end = 8.dp),
                            maxLines = 1, overflow = TextOverflow.Ellipsis, style = Theme.typography.labelMedium,
                            color = colors.fontTertiary)
                        Text(guest.total.money(), style = Theme.typography.labelMedium, color = colors.fontTertiary)
                    }
                }
                items(guest.lines, key = { "${guest.number}-${it.id}" }) { line ->
                    PositionRow(line.name, line.unitPrice.money(), line.quantity.toString(), line.total.money(), summary = line.summary)
                    HorizontalDivider(Modifier.padding(horizontal = 8.dp), color = colors.graphicDisabled)
                }
            }
        }
        if (order.discount > 0) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text("Скидка", Modifier.weight(1f), color = colors.fontDisabled, style = Theme.typography.labelSmall)
                Text("−${order.discount.money()}", color = colors.fontPositive, style = Theme.typography.labelSmall)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Text("Итого", Modifier.weight(1f), style = title, color = colors.fontTertiary)
            Text(totalLabel, style = title.copy(fontSize = 28.sp), color = colors.fontTertiary)
        }
    }
}

@Composable
private fun PositionRow(name: String, price: String, count: String, amount: String, heading: Boolean = false, summary: String = "") {
    val colors = Theme.color
    val style = Theme.typography.labelSmall
    val color = if (heading) colors.fontDisabled else colors.fontTertiary
    Row(Modifier.fillMaxWidth().heightIn(min = if (heading) 46.dp else 62.dp)
        .padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(2.4f).padding(end = 8.dp)) {
            Text(name, style = style, color = color)
            if (summary.isNotEmpty()) Text(summary, style = style, color = colors.fontDisabled)
        }
        Text(price, Modifier.weight(1f), style = style, textAlign = TextAlign.End,
            color = if (heading) color else colors.fontDisabled)
        Text(count, Modifier.weight(.82f), style = style, textAlign = TextAlign.End, color = color)
        Text(amount, Modifier.weight(1.25f), style = style, textAlign = TextAlign.End, color = color,
            fontWeight = if (heading) FontWeight.SemiBold else FontWeight.Bold)
    }
}
