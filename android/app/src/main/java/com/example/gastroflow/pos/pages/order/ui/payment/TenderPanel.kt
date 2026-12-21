package com.example.gastroflow.pos.pages.order.ui.payment

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.*
import com.example.gastroflow.pos.pages.order.model.*
import com.example.gastroflow.pos.pages.order.ui.Segments
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog

@Composable
internal fun TenderPanel(due: Long, busy: Boolean, modifier: Modifier, onSubmit: (Payment, Long) -> Unit) {
    val c = Theme.color
    val methods = listOf(Payment.Cash, Payment.Card, Payment.Mixed)
    var method by rememberSaveable { mutableStateOf(Payment.Cash) }
    var input by rememberSaveable(method, due) { mutableStateOf("") }
    var confirm by remember(method, due) { mutableStateOf(false) }
    val received = input.asMinorUnits() ?: 0L
    val mixed = method == Payment.Mixed
    val valid = when (method) {
        Payment.Cash -> received >= due
        Payment.Card -> true
        Payment.Mixed -> received in 1 until due
    }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Segments(listOf("Наличные", "Карта", "Смешанная"), methods.indexOf(method), methods = true) {
            method = methods[it]
        }
        if (method == Payment.Card) {
            Column(Modifier.weight(1f).fillMaxWidth().background(c.graphicQuadruple, RoundedCornerShape(16.dp))
                .padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(22.dp, Alignment.CenterVertically)) {
                Text("К оплате картой", color = c.fontDisabled, style = Theme.typography.labelLarge)
                Text(due.money(), color = c.fontTertiary, style = Theme.typography.labelLarge.copy(fontSize = 46.sp))
                Rule()
                Text("После отправки суммы на терминал\nпопросите гостя приложить карту.",
                    textAlign = TextAlign.Center, color = c.fontTertiary, style = Theme.typography.labelMedium)
            }
        } else {
            Box(Modifier.border(2.dp, c.graphicPrimary, RoundedCornerShape(12.dp)).padding(16.dp)) {
                val shown = if (',' in input) "$input ₽" else received.money()
                AmountRow(if (mixed) "Наличными из ${due.money()}" else "Получено от гостя", shown, large = true)
            }
            Keypad(due, mixed, input, Modifier.weight(1f)) { input = it }
            val excess = received > due && mixed
            AmountRow(when {
                excess -> "Сверх суммы заказа"
                mixed -> "На карту"
                received < due && received > 0 -> "Не хватает"
                else -> "Сдача"
            }, (if (mixed || received > 0) kotlin.math.abs(due - received) else 0L).money(), true,
                when {
                    excess -> c.fontAccent
                    mixed -> c.fontSecondary
                    received in 1 until due -> c.fontWarning
                    else -> c.fontPositive
                })
        }
        val action = when (method) {
            Payment.Cash -> "Принять наличные"
            Payment.Card -> "Отправить на терминал"
            Payment.Mixed -> "Принять оплату"
        }
        AppButton("$action · ${due.money()}", {
            if (method == Payment.Cash) onSubmit(method, received) else confirm = true
        }, Modifier.fillMaxWidth(), enabled = !busy && due > 0 && valid)
    }
    if (confirm) Dialog(onDismissRequest = { confirm = false }) {
        Column(Modifier.background(c.backgroundPrimary, RoundedCornerShape(18.dp)).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text("Демо-оплата", style = Theme.typography.labelLarge, color = c.fontTertiary)
            if (mixed) AmountRow("Наличные", received.money())
            AmountRow("Карта", (due - received).money())
            Text("Терминал не подключён. Платёж сохранится только на этой кассе без списания с карты.",
                style = Theme.typography.labelSmall, color = c.fontDisabled)
            AppButton("Подтвердить оплату", {
                confirm = false
                onSubmit(method, received)
            }, Modifier.fillMaxWidth(), enabled = !busy, size = ComponentSize.Small)
            AppButton("Отмена", { confirm = false }, Modifier.fillMaxWidth(),
                type = ButtonType.Neutral, size = ComponentSize.Small)
        }
    }
}

@Composable
private fun Keypad(due: Long, mixed: Boolean, input: String, modifier: Modifier, update: (String) -> Unit) {
    val presets = remember(due, mixed) {
        if (mixed) listOf(25, 50, 75, 90).map { "$it %" to (due * it / 100) }
        else listOf("Без сдачи" to due) + quickAmounts(due).map { it.money() to it }
    }
    val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"),
        listOf("Сбросить", "0", ",", "Стереть"))
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEachIndexed { index, keys ->
            Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.weight(3f), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    keys.forEach { key ->
                        val weight = when (key) {
                            "," -> .46f
                            "0" -> .54f
                            else -> 1f
                        }
                        AppButton(key, {
                            val next = when (key) {
                                "Сбросить" -> ""
                                "Стереть" -> input.dropLast(1)
                                "," -> input.ifEmpty { "0" } + ","
                                else -> (if (input == "0") "" else input) + key
                            }
                            if (next.isEmpty() || next.asMinorUnits() != null) update(next)
                        }, Modifier.weight(weight).fillMaxHeight(), type = ButtonType.Neutral, size = ComponentSize.Small)
                    }
                }
                val (label, value) = presets[index]
                AppButton(label, { update(value.asInput()) }, Modifier.weight(1.38f).fillMaxHeight(),
                    type = ButtonType.Secondary, size = ComponentSize.Small,
                    enabled = !mixed || value in 1 until due)
            }
        }
    }
}
