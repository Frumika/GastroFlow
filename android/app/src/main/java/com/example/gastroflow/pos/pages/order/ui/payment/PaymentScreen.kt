package com.example.gastroflow.pos.pages.order.ui.payment

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.entities.order.ui.guestCount
import com.example.gastroflow.pos.entities.order.ui.location
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.*

@Composable
internal fun PaymentScreen(
    order: Order, startByGuest: Boolean, busy: Boolean, onAction: (OrderAction) -> Unit,
) {
    val balance = order.balance ?: return
    val colors = Theme.color
    val back = { if (!busy) onAction(OrderAction.ClosePayment) }
    BackHandler(onBack = back)
    val bills = remember(order) { order.guestBills() }
    var guestMode by rememberSaveable(order.number) { mutableStateOf(startByGuest) }
    val byGuest = order.guests.size > 1 && guestMode
    var selected by rememberSaveable(order.number) { mutableStateOf<Long?>(null) }
    val bill = if (byGuest) bills.find { it.guest.number == selected && it.due > 0 }
        ?: bills.firstOrNull { it.due > 0 } else null
    val guest = bill?.guest?.number
    val base = bill?.due ?: balance
    // Черновики не переносятся между гостями. После платежа меняется остаток заказа.
    var drafts by rememberSaveable(order.number) {
        mutableStateOf(emptyMap<String, Long>())
    }
    val scope = "$guest:$base"
    val discount = drafts[scope] ?: 0L
    var editDiscount by rememberSaveable { mutableStateOf(false) }
    if (editDiscount) {
        DiscountDialog(order, bill?.guest, base, discount, onDismiss = { editDiscount = false }) {
            drafts = drafts + (scope to it)
            editDiscount = false
        }
    }
    Column(Modifier.fillMaxSize().background(colors.backgroundSecondary).padding(horizontal = 28.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp)) {
            AppButton("К заказу", back, icon = painterResource(R.drawable.ic_chevron_left),
                type = ButtonType.Surface, size = ComponentSize.Small, enabled = !busy)
            Text("Оплата заказа № ${order.number}", Modifier.weight(1f), color = colors.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold))
            Text("${order.location} · ${guestCount(order.guests.size)}", color = colors.fontDisabled,
                style = Theme.typography.labelSmall)
        }
        BoxWithConstraints(Modifier.fillMaxWidth().weight(1f)) {
            val width = maxWidth.coerceAtLeast(942.dp)
            val height = maxHeight.coerceAtLeast(528.dp)
            Row(Modifier.fillMaxSize().horizontalScroll(rememberScrollState()).verticalScroll(rememberScrollState())
                .size(width, height), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                val panel = Modifier.fillMaxHeight().background(colors.backgroundPrimary, RoundedCornerShape(18.dp))
                    .padding(20.dp)
                BillPanel(order, bills, byGuest, bill?.guest, base, discount, panel.weight(.42f),
                    onMode = { guestMode = it }, onGuest = { selected = it }, onDiscount = { editDiscount = true })
                key(order.number, guest, base, discount) {
                    TenderPanel(base - discount, busy, panel.weight(.58f)) { method, received ->
                        onAction(OrderAction.AcceptPayment(order, PaymentRequest(guest, discount, method, received)))
                    }
                }
            }
        }
    }
}
