package com.example.gastroflow.pos.pages.order.ui.payment

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.*
import com.example.gastroflow.pos.pages.order.ui.Segments
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.gastroflow.pos.pages.order.ui.details.guestCount

internal val Guest.discountTitle: String
    get() = profileName?.let { "Скидка · $it" } ?: "Скидка для гостя $number"

@Composable
internal fun DiscountDialog(order: Order, guest: Guest?, base: Long, discount: Long,
    onDismiss: () -> Unit, onApply: (Long) -> Unit) {
    var percent by rememberSaveable { mutableStateOf(discount == 0L) }
    var input by rememberSaveable(percent) { mutableStateOf(if (percent || discount == 0L) "" else discount.asInput()) }
    val amount = discountAmount(base, input, percent)
    val c = Theme.color
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(Modifier.imePadding().padding(16.dp).width(520.dp).background(c.backgroundPrimary, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState()).padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text(guest?.discountTitle ?: "Скидка на весь заказ", maxLines = 2, overflow = TextOverflow.Ellipsis,
                color = c.fontTertiary, style = Theme.typography.labelLarge.copy(fontSize = 23.sp))
            Text("Заказ № ${order.number} · ${guestCount(order.guests.size)}",
                color = c.fontDisabled, style = Theme.typography.labelSmall)
            Segments(listOf("Процент", "Сумма в рублях"), if (percent) 0 else 1) { percent = it == 0 }
            BasicTextField(input, {
                if (it.isEmpty() || it.asMinorUnits() != null) input = it.replace('.', ',')
            }, Modifier.fillMaxWidth(), singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                cursorBrush = SolidColor(c.graphicPrimary),
                textStyle = Theme.typography.labelLarge.copy(color = c.fontTertiary, textAlign = TextAlign.End),
                decorationBox = { field ->
                    Row(Modifier.border(2.dp, if (amount == null) c.fontAccent else c.graphicPrimary,
                        RoundedCornerShape(12.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Размер скидки", color = c.fontDisabled, style = Theme.typography.labelSmall)
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                            if (input.isEmpty()) Text("0", color = c.fontDisabled, style = Theme.typography.labelLarge)
                            field()
                        }
                        Text(if (percent) " %" else " ₽", color = c.fontTertiary, style = Theme.typography.labelLarge)
                    }
                })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val options = if (percent) listOf(5, 10, 15, 20) else listOf(50, 100, 200, 500)
                options.forEach { value ->
                    AppButton(if (percent) "$value %" else "$value ₽", { input = value.toString() },
                        Modifier.weight(1f), size = ComponentSize.Small,
                        type = if (input == value.toString()) ButtonType.Secondary else ButtonType.Neutral)
                }
            }
            Rule()
            AmountRow(if (guest != null) "Сумма гостя" else if (order.partialPaid != null) "Остаток" else "Сумма заказа",
                base.money())
            if (amount == null) Text("Скидка должна быть меньше суммы к оплате",
                color = c.fontAccent, style = Theme.typography.labelSmall)
            else {
                AmountRow(if (percent) "Скидка ${input.ifEmpty { "0" }} %" else "Скидка",
                    "−" + amount.money(), color = c.fontPositive)
                AmountRow("К оплате", (base - amount).money(), true)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AppButton("Отмена", onDismiss, Modifier.weight(1f), type = ButtonType.Neutral, size = ComponentSize.Small)
                AppButton(if (amount == 0L && discount > 0) "Убрать скидку" else "Применить скидку",
                    { amount?.let(onApply) }, Modifier.weight(2f), enabled = amount != null, size = ComponentSize.Small)
            }
        }
    }
}
