package com.example.gastroflow.pos.pages.order.ui.orderpanel

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.ui.OrderDropdown
import com.example.gastroflow.pos.pages.order.ui.OrderDropdownStyle
import com.example.gastroflow.pos.pages.order.ui.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType

@Composable
internal fun OrderPanel(order: Order, onAction: (OrderAction) -> Unit, modifier: Modifier) {
    val colors = Theme.color
    val guests = order.guests.map { "Гость ${it.number} · ${it.lines.size} поз. · ${it.total.money()}" }
    Column(modifier.fillMaxHeight().background(colors.backgroundPrimary)) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            TableSelector(order.tableNumber, onAction)
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val selected = order.guests.indexOfFirst { it.number == order.selected }
                OrderDropdown(
                    label = guests.getOrNull(selected) ?: "Гость",
                    items = guests,
                    selectedIndex = selected,
                    onSelect = { onAction(OrderAction.SelectGuest(order.guests[it].number)) },
                    modifier = Modifier.weight(1f),
                    menuWidth = 320.dp,
                )
                AppButton(
                    "+ Гость", { onAction(OrderAction.AddGuest) },
                    Modifier.widthIn(min = 104.dp), size = ComponentSize.Small, type = ButtonType.Secondary,
                )
            }
            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = colors.graphicDisabled)
        }
        key(order.selected) {
            LazyColumn(Modifier.weight(1f).padding(horizontal = 24.dp)) {
                val lines = order.guest?.lines.orEmpty()
                if (lines.isEmpty()) {
                    item {
                        Text("Выберите блюда в меню", Modifier.padding(vertical = 24.dp),
                            color = colors.fontDisabled, style = Theme.typography.labelSmall)
                    }
                }
                items(lines, key = { it.id }) { line ->
                    Line(line, onAction)
                    HorizontalDivider(color = colors.graphicDisabled)
                }
            }
        }
        HorizontalDivider(color = colors.graphicDisabled)
        Footer(order)
    }
}

@Composable
private fun TableSelector(tableNumber: Int, onAction: (OrderAction) -> Unit) {
    val notifier = LocalNotifier.current
    val tables = remember { (1..20).map { "Стол $it" } }
    BoxWithConstraints(Modifier.fillMaxWidth().padding(vertical = 14.dp)) {
        val anchorWidth = 184.dp
        val rowWidth = maxWidth
        val inset = OrderDropdownStyle.menuPadding
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Заказ № 148", Modifier.weight(1f), color = Theme.color.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 24.sp))
            OrderDropdown(
                label = "В зале · Стол $tableNumber",
                items = tables,
                selectedIndex = tableNumber - 1,
                onSelect = { onAction(OrderAction.SelectTable(it + 1)) },
                modifier = Modifier.width(anchorWidth),
                menuWidth = rowWidth + inset * 2,
                menuOffset = anchorWidth - rowWidth - inset,
            ) { dismiss ->
                AppButton(
                    text = "Схема зала",
                    onClick = {
                        dismiss()
                        notifier.show("Схема зала пока в разработке")
                    },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = inset).padding(top = 16.dp),
                    size = ComponentSize.Small,
                    type = ButtonType.Primary,
                )
            }
        }
    }
}

@Composable
private fun Line(line: OrderLine, onAction: (OrderAction) -> Unit) {
    val colors = Theme.color
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        var expanded by remember { mutableStateOf(false) }
        Column(Modifier.weight(1f).heightIn(min = 48.dp)
            .clickable(onClickLabel = "Действия с позицией") { expanded = true },
            verticalArrangement = Arrangement.Center,
        ) {
            Text(line.name, color = colors.fontTertiary, style = Theme.typography.labelSmall)
            Text(line.unitPrice.money(), color = colors.fontDisabled,
                style = Theme.typography.labelSmall.copy(fontSize = 14.sp))
            DropdownMenu(expanded, { expanded = false }, containerColor = colors.backgroundPrimary) {
                DropdownMenuItem(
                    text = { Text("Удалить позицию", color = colors.fontAccent, style = Theme.typography.labelSmall) },
                    onClick = {
                        expanded = false
                        onAction(OrderAction.Remove(line.id))
                    },
                )
            }
        }
        StepButton("−", if (line.quantity == 1) "Удалить ${line.name}" else "Уменьшить ${line.name}") {
            onAction(OrderAction.Change(line.id, -1))
        }
        Text("${line.quantity}", Modifier.padding(horizontal = 11.dp),
            color = colors.fontTertiary, style = Theme.typography.labelMedium)
        StepButton("+", "Увеличить ${line.name}") { onAction(OrderAction.Change(line.id, 1)) }
        Box(Modifier.widthIn(min = 90.dp).padding(start = 8.dp), contentAlignment = Alignment.CenterEnd) {
            Text(line.total.money(), color = colors.fontTertiary, style = Theme.typography.labelMedium)
        }
    }
}

@Composable
private fun StepButton(symbol: String, description: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val colors = Theme.color
    val background = if (pressed) colors.graphicQuadrupleActive else colors.graphicQuadruple
    Box(
        Modifier.size(48.dp).background(background, RoundedCornerShape(12.dp))
            .semantics { contentDescription = description }
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, style = Theme.typography.labelLarge,
            color = if (symbol == "+") Theme.color.fontSecondary else Theme.color.fontTertiary)
    }
}

@Composable
private fun Footer(order: Order) {
    val notifier = LocalNotifier.current
    Column(
        Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Итого · ${order.count} шт.", Modifier.weight(1f), color = Theme.color.fontTertiary,
                style = Theme.typography.labelLarge)
            Text(order.total.money(), color = Theme.color.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 30.sp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("На кухню", { notifier.show("Отправка на кухню пока в разработке") },
                Modifier.weight(0.44f).heightIn(min = 64.dp),
                size = ComponentSize.Small, type = ButtonType.Secondary)
            AppButton("Оплатить", { notifier.show("Оплата пока в разработке") },
                Modifier.weight(0.56f), size = ComponentSize.Large)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("Отменить", { notifier.show("Отмена заказа пока в разработке") },
                Modifier.weight(0.42f).heightIn(min = 60.dp),
                type = ButtonType.Accent, size = ComponentSize.Small)
            AppButton("Разделить счёт", { notifier.show("Разделение счёта пока в разработке") },
                Modifier.weight(0.58f).heightIn(min = 60.dp),
                type = ButtonType.Secondary, size = ComponentSize.Small)
            AppButton("⋮", { notifier.show("Дополнительные действия пока в разработке") },
                Modifier.size(60.dp).semantics { contentDescription = "Ещё действия" },
                type = ButtonType.Secondary, size = ComponentSize.Small)
        }
    }
}
