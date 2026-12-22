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
import androidx.compose.foundation.selection.selectable
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.*
import com.example.gastroflow.pos.shared.ui.numpadbutton.NumpadButton
import com.example.gastroflow.pos.shared.ui.numpadbutton.NumpadButtonType

@Composable
internal fun TenderPanel(
    due: Long,
    busy: Boolean,
    modifier: Modifier,
    onSubmit: (Payment, Long) -> Unit
) {
    val c = Theme.color
    var selected by rememberSaveable { mutableStateOf(TenderField.Cash) }
    var edited by rememberSaveable { mutableStateOf(TenderField.Cash) }
    var input by rememberSaveable { mutableStateOf("") }
    val tender = calculateTender(due, edited, input)
    val method = tender.method
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (field in TenderField.entries) {
            val cash = field == TenderField.Cash
            val amount = if (cash) tender.cash else tender.card
            val value = if (edited == field && ',' in input) "$input ₽" else amount.money()
            TenderRow(
                if (cash) "Наличка" else "Карта", value, selected == field,
                error = !cash && tender.cardExceedsDue, enabled = !busy
            ) { selected = field }
        }
        Keypad(due, selected, if (edited == selected) input else "", Modifier.weight(1f)) {
            edited = selected
            input = it
        }
        Box(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 34.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            if (tender.cardExceedsDue) {
                Text(
                    "Сумма по карте не должна превышать сумму к оплате",
                    color = c.fontAccent, style = Theme.typography.labelSmall
                )
            } else AmountRow("Сдача", tender.change.money(), large = true, color = c.fontPositive)
        }
        val action = when (method) {
            Payment.Cash -> "Принять наличные"
            Payment.Card -> "Принять оплату картой"
            Payment.Mixed, null -> "Принять оплату"
        }
        AppButton("$action · ${due.money()}", {
            if (method != null) onSubmit(method, tender.cash)
        }, Modifier.fillMaxWidth(), enabled = !busy && method != null)
    }
}

@Composable
private fun TenderRow(
    label: String,
    value: String,
    selected: Boolean,
    error: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit,
) {
    val c = Theme.color
    val shape = RoundedCornerShape(12.dp)
    val border = when {
        error -> c.fontAccent
        selected -> c.graphicPrimary
        else -> c.graphicDisabled
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp)
            .border(if (selected || error) 2.dp else 1.dp, border, shape)
            .selectable(
                selected,
                interactionSource = null,
                indication = null,
                enabled = enabled,
                onClick = onSelect
            )
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            Modifier.weight(1f),
            color = c.fontDisabled,
            style = Theme.typography.labelSmall
        )
        Text(
            value, color = if (error) c.fontAccent else c.fontTertiary,
            style = Theme.typography.labelLarge.copy(fontSize = 24.sp)
        )
    }
}

@Composable
private fun Keypad(
    due: Long,
    field: TenderField,
    input: String,
    modifier: Modifier,
    update: (String) -> Unit
) {

    val presets = remember(due, field) {
        if (field == TenderField.Card) listOf("Всё картой" to due) + listOf(
            25,
            50,
            75
        ).map { "$it %" to (due * it / 100) }
        else listOf("Без сдачи" to due) + quickAmounts(due).map { it.money() to it }
    }

    val rows = listOf(
        listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"),
        listOf("Сбросить", "0", ",", "Стереть")
    )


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
                        val type = if (key.toIntOrNull() !== null || key == ",") {
                            NumpadButtonType.Digit
                        } else {
                            NumpadButtonType.TextPrimary
                        }

                        NumpadButton(
                            text = key,
                            onClick = {
                                val next = when (key) {
                                    "Сбросить" -> ""
                                    "Стереть" -> input.dropLast(1)
                                    "," -> input.ifEmpty { "0" } + ","
                                    else -> (if (input == "0") "" else input) + key
                                }
                                if (next.isEmpty() || next.asMinorUnits() != null) update(next)
                            },
                            modifier = Modifier
                                .weight(weight)
                                .fillMaxHeight(),
                            type = type,
                            size = ComponentSize.Small
                        )
                    }
                }
                val (label, value) = presets[index]
                NumpadButton(
                    text = label,
                    onClick = { update(value.asInput()) },
                    modifier = Modifier
                        .weight(1.38f)
                        .fillMaxHeight(),
                    type = NumpadButtonType.TextTertiary,
                    size = ComponentSize.Small,
                    enabled = value > 0
                )
            }
        }
    }
}
