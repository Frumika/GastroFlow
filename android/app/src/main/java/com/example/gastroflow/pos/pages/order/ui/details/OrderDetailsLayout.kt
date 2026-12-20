package com.example.gastroflow.pos.pages.order.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.pages.order.ui.list.amount
import com.example.gastroflow.pos.pages.order.ui.list.location
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.widgets.ordercontent.ui.OrderContent
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun OrderDetailsLayout(
    order: Order,
    backLabel: String,
    onBack: () -> Unit,
    onEdit: (() -> Unit)? = null,
    sidePanel: @Composable ColumnScope.() -> Unit,
) {
    val colors = Theme.color
    Column(Modifier.fillMaxSize().background(colors.backgroundSecondary)
        .padding(horizontal = 28.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(22.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            AppButton(backLabel, onBack, icon = painterResource(R.drawable.ic_chevron_left),
                type = ButtonType.Surface, size = ComponentSize.Small)
            Text("Заказ № ${order.number}", style = Theme.typography.labelLarge.copy(
                fontWeight = FontWeight.Bold, fontSize = 30.sp), color = colors.fontTertiary)
            Text("${order.location}  ·  ${guestCount(order.guests.size)}", Modifier.weight(1f),
                style = Theme.typography.labelSmall, color = colors.fontDisabled)
            if (onEdit != null) {
                AppButton("Редактировать заказ", onEdit, Modifier.widthIn(min = 224.dp),
                    type = ButtonType.Primary, size = ComponentSize.Small)
            }
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val sideWidth = (maxWidth * .365f).coerceIn(370.dp, 520.dp)
            if (maxWidth >= 900.dp) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    OrderContent(order, order.amount, Modifier.weight(1f).fillMaxHeight())
                    Column(Modifier.width(sideWidth).fillMaxHeight().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(18.dp), content = sidePanel)
                }
            } else {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    OrderContent(order, order.amount, Modifier.fillMaxWidth().height(440.dp))
                    sidePanel()
                }
            }
        }
    }
}

@Composable
internal fun DetailsCard(content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().background(Theme.color.backgroundPrimary, RoundedCornerShape(18.dp))
        .padding(20.dp), content = content)
}

@Composable
internal fun OrderInfo(order: Order, fields: @Composable ColumnScope.() -> Unit) {
    DetailsCard {
        Text("Сведения о заказе", Modifier.padding(bottom = 10.dp), color = Theme.color.fontTertiary,
            style = Theme.typography.labelLarge.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold))
        fields()
        InfoRow("Сотрудник", order.employee.ifBlank { "—" })
        InfoRow("Касса", "№ 1", last = true)
    }
}

@Composable
internal fun InfoRow(
    title: String, value: String, color: Color = Theme.color.fontTertiary,
    dot: Boolean = false, last: Boolean = false,
) {
    Row(Modifier.fillMaxWidth().heightIn(min = 46.dp).padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = Theme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
            color = Theme.color.fontDisabled)
        if (dot) Box(Modifier.padding(end = 8.dp).size(11.dp).background(color, CircleShape))
        Text(value, Modifier.widthIn(max = 218.dp), textAlign = TextAlign.End, color = color, style = Theme.typography.labelSmall)
    }
    if (!last) HorizontalDivider(color = Theme.color.graphicDisabled)
}

internal fun guestCount(count: Int): String {
    val noun = when {
        count % 100 in 11..14 -> "гостей"
        count % 10 == 1 -> "гость"
        count % 10 in 2..4 -> "гостя"
        else -> "гостей"
    }
    return "$count $noun"
}

private val time = DateTimeFormatter.ofPattern("HH:mm")
private val date = DateTimeFormatter.ofPattern("dd.MM.yyyy")

internal fun orderTime(timestamp: Long): String {
    val local = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault())
    val day = if (local.toLocalDate() == LocalDate.now()) "Сегодня" else local.format(date)
    return "$day в ${local.format(time)}"
}
