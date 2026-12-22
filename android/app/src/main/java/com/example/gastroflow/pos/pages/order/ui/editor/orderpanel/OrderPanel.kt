package com.example.gastroflow.pos.pages.order.ui.editor.orderpanel

import com.example.gastroflow.pos.entities.order.ui.summary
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.entities.order.model.OrderLine
import com.example.gastroflow.pos.entities.order.model.OrderType
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.shared.ui.dropdown.AppDropdown
import com.example.gastroflow.pos.shared.ui.dropdown.AppDropdownStyle
import com.example.gastroflow.pos.shared.ui.dropdown.DropdownType
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier

@Composable
internal fun OrderPanel(order: Order, numbers: List<Int>, onAction: (OrderAction) -> Unit, modifier: Modifier) {
    val colors = Theme.color
    val guests = order.guests.map { it.displayName }
    Column(modifier.fillMaxHeight().background(colors.backgroundPrimary)) {
        Column(Modifier.padding(horizontal = 24.dp)) {
            Text(
                "Заказ № ${order.number}", Modifier.padding(top = 16.dp, bottom = 12.dp),
                color = colors.fontTertiary, style = Theme.typography.labelLarge.copy(fontSize = 26.sp),
            )
            OrderSelectors(order, numbers, onAction)
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val selected = order.guests.indexOfFirst { it.number == order.selected }
                AppDropdown(
                    type = DropdownType.Secondary,
                    label = guests.getOrNull(selected) ?: "Гость",
                    items = guests,
                    suffix = { index ->
                        val guest = order.guests[index]
                        " · ${guest.lines.size} поз. · ${guest.total.money()}"
                    },
                    selectedIndex = selected,
                    onSelect = { onAction(OrderAction.SelectGuest(order.guests[it].number)) },
                    modifier = Modifier.weight(1f),
                )
                AppButton(
                    "+ Гость", { onAction(OrderAction.AddGuest) },
                    Modifier.widthIn(min = 104.dp), size = ComponentSize.Small, type = ButtonType.Secondary,
                )
            }
            Spacer(Modifier.height(8.dp))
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
                items(order.guests, key = { it.number }) { guest ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                        Text(
                            "${guest.displayName} · ${guest.count} шт.", Modifier.weight(1f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = colors.fontDisabled, style = Theme.typography.labelSmall,
                        )
                        Text(guest.total.money(), color = colors.fontDisabled, style = Theme.typography.labelSmall)
                    }
                }
            }
        }
        HorizontalDivider(color = colors.graphicDisabled)
        Footer(order, onAction)
    }
}

@Composable
private fun OrderSelectors(order: Order, numbers: List<Int>, onAction: (OrderAction) -> Unit) {
    val notifier = LocalNotifier.current
    val tables = numbers.map { "Стол $it" }
    val types = OrderType.entries
    val labels = types.map {
        when (it) {
            OrderType.DineIn -> "В зале"
            OrderType.Takeaway -> "С собой"
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        AppDropdown(
            type = DropdownType.Secondary,
            label = labels[order.type.ordinal],
            items = labels,
            selectedIndex = order.type.ordinal,
            onSelect = { onAction(OrderAction.SelectType(types[it])) },
            modifier = Modifier.weight(1f),
        )
        if (order.type == OrderType.DineIn) {
            AppDropdown(
                type = DropdownType.Secondary,
                label = "Стол ${order.tableNumber}",
                items = tables,
                selectedIndex = numbers.indexOf(order.tableNumber),
                onSelect = { onAction(OrderAction.SelectTable(numbers[it])) },
                modifier = Modifier.weight(1f),
            ) { dismiss ->
                AppButton(
                    text = "Схема зала",
                    onClick = {
                        dismiss()
                        notifier.show("Схема зала пока в разработке")
                    },
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = AppDropdownStyle.menuPadding)
                        .padding(top = 8.dp),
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
            val summary = line.summary
            if (summary.isNotEmpty()) Text(summary, color = colors.fontDisabled,
                style = Theme.typography.labelSmall.copy(fontSize = 14.sp))
            DropdownMenu(expanded, { expanded = false }, containerColor = colors.backgroundPrimary) {
                DropdownMenuItem(
                    text = { Text("Изменить состав", color = colors.fontTertiary, style = Theme.typography.labelSmall) },
                    onClick = {
                        expanded = false
                        onAction(OrderAction.Configure(line.dishId, line.id))
                    },
                )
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
private fun Footer(order: Order, onAction: (OrderAction) -> Unit) {
    Column(
        Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Итого · ${order.count} шт.", Modifier.weight(1f), color = Theme.color.fontTertiary,
                style = Theme.typography.labelLarge)
            Text(order.netTotal.money(), color = Theme.color.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 30.sp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("Оформить без оплаты", { onAction(OrderAction.PlaceWithoutPayment) },
                Modifier.weight(0.52f).heightIn(min = 64.dp), enabled = order.canPlaceWithoutPayment,
                size = ComponentSize.Small, type = ButtonType.Secondary)
            AppButton("Оплатить", { onAction(OrderAction.OpenPayment(order.number)) },
                Modifier.weight(0.48f).heightIn(min = 64.dp), enabled = order.count > 0, size = ComponentSize.Medium)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppButton("Отменить", { onAction(OrderAction.CancelOrder) },
                Modifier.weight(0.42f).heightIn(min = 60.dp),
                type = ButtonType.Accent, enabled = order.canCancel, size = ComponentSize.Small)
            AppButton("Профиль гостя", { onAction(OrderAction.OpenGuestProfile) },
                Modifier.weight(0.58f).heightIn(min = 60.dp), enabled = order.guest != null,
                type = ButtonType.Secondary, size = ComponentSize.Small)
            OrderActionsMenu(order.selected) { onAction(OrderAction.RemoveGuest(order.selected)) }
        }
    }
}
