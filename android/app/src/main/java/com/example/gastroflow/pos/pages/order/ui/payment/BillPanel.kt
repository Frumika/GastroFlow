package com.example.gastroflow.pos.pages.order.ui.payment

import com.example.gastroflow.pos.entities.order.ui.summary
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.ui.Segments
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.graphics.Color

@Composable
internal fun AmountRow(label: String, value: String, large: Boolean = false,
    color: Color = Theme.color.fontTertiary) {
    val style = Theme.typography.labelSmall
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = if (large) Theme.color.fontTertiary else Theme.color.fontDisabled,
            style = if (large) Theme.typography.labelLarge else style)
        Text(value, color = color, style = if (large) Theme.typography.labelLarge.copy(fontSize = 26.sp) else style)
    }
}

@Composable
internal fun Rule() {
    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Theme.color.graphicDisabled))
}

@Composable
internal fun BillPanel(
    order: Order, bills: List<GuestBill>, byGuest: Boolean, guest: Guest?, base: Long, discount: Long,
    modifier: Modifier, onMode: (Boolean) -> Unit, onGuest: (Long) -> Unit, onDiscount: () -> Unit,
) {
    val c = Theme.color
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (order.guests.size > 1) Segments(listOf("Весь счёт", "По гостям"), if (byGuest) 1 else 0) { onMode(it == 1) }
        if (byGuest) Text("Выберите гостя для оплаты", style = Theme.typography.labelMedium, color = c.fontTertiary)
        val scroll = rememberLazyListState()
        LaunchedEffect(byGuest, order.receipts.size) {
            val index = bills.indexOfFirst { it.guest.number == guest?.number }
            scroll.scrollToItem(index.coerceAtLeast(0))
        }
        key(byGuest) {
            LazyColumn(Modifier.weight(1f), state = scroll, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(bills, key = { it.guest.number }) { bill ->
                    val person = bill.guest
                    if (byGuest) GuestCard(bill, guest?.number == person.number) { onGuest(person.number) }
                    else Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row {
                            Text(person.displayName, Modifier.weight(1f).padding(end = 8.dp), color = c.fontSecondary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                                style = Theme.typography.labelSmall)
                            Text(person.total.money(), color = c.fontSecondary, style = Theme.typography.labelSmall)
                        }
                        person.lines.forEach { line ->
                            AmountRow(line.title, line.total.money())
                            if (line.summary.isNotEmpty()) Text(line.summary, color = c.fontDisabled,
                                style = Theme.typography.labelSmall.copy(fontSize = 14.sp))
                        }
                        Rule()
                    }
                }
            }
        }
        val discountLabel = guest?.discountTitle ?: if (discount > 0) "Изменить скидку" else "Применить скидку"
        AppButton(discountLabel, onDiscount,
            Modifier.fillMaxWidth(), enabled = base > 0, size = ComponentSize.Small, singleLine = true,
            type = if (byGuest) ButtonType.Neutral else ButtonType.Secondary)
        Rule()
        AmountRow("Сумма заказа", order.total.money())
        val saved = order.discount + discount
        if (!byGuest || saved > 0) AmountRow("Скидка", if (saved > 0) "−" + saved.money() else saved.money(),
            color = if (saved > 0) c.fontPositive else c.fontTertiary)
        if (byGuest || order.partialPaid != null)
            AmountRow("Уже оплачено", (order.partialPaid ?: 0L).money(), color = c.fontPositive)
        AmountRow(if (byGuest) "Осталось оплатить" else "К оплате",
            ((order.balance ?: 0L) - discount).money(), large = true)
    }
}

private val OrderLine.title get() = if (quantity > 1) "$name × $quantity" else name

@Composable
private fun GuestCard(bill: GuestBill, selected: Boolean, choose: () -> Unit) {
    val c = Theme.color
    val shape = RoundedCornerShape(12.dp)
    val paid = bill.due == 0L
    val color = if (selected) c.fontSecondary else c.fontTertiary
    val bg = if (selected) Modifier.background(c.graphicSecondary, shape).border(2.dp, c.graphicPrimary, shape)
        else Modifier.background(c.graphicQuadruple, shape)
    Column(bg.fillMaxWidth().selectable(selected, enabled = !paid, interactionSource = null,
        indication = null, onClick = choose).padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row {
            Text(bill.guest.displayName, Modifier.weight(1f).padding(end = 8.dp), color = color,
                maxLines = 1, overflow = TextOverflow.Ellipsis, style = Theme.typography.labelMedium)
            Text((if (paid) bill.guest.total else bill.due).money(), color = color, style = Theme.typography.labelMedium)
        }
        Text(bill.guest.lines.joinToString { it.title }, color = c.fontDisabled, style = Theme.typography.labelSmall)
        if (paid || selected) {
            val label = if (!paid) "Выбран для оплаты" else when (bill.method) {
                Payment.Card -> "Оплачено картой"
                Payment.Cash -> "Оплачено наличными"
                Payment.Mixed -> "Смешанная оплата"
                null -> "Оплачено"
            }
            Text("✓  $label", color = if (paid) c.fontPositive else c.fontSecondary, style = Theme.typography.labelSmall)
        }
    }
}
