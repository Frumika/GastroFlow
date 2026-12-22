package com.example.gastroflow.pos.pages.order.ui.editor.modifierpanel

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.menu.model.*
import com.example.gastroflow.pos.pages.order.model.ModifierDraft
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.*
import com.example.gastroflow.pos.shared.ui.dropdown.AppDropdown
import com.example.gastroflow.pos.shared.ui.dropdown.DropdownType

@Composable
internal fun ModifierPanel(draft: ModifierDraft, onAction: (OrderAction) -> Unit, modifier: Modifier) {
    val c = Theme.color
    val line = draft.toLine()
    val cancel = { onAction(OrderAction.CancelModifiers) }
    BackHandler(onBack = cancel)
    Column(modifier.fillMaxHeight().imePadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            val title = if (line.quantity > 1) "${line.name} × ${line.quantity}" else line.name
            Text(title, Modifier.weight(1f), color = c.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 26.sp))
            Text(line.total.money(), color = c.fontSecondary, style = Theme.typography.labelLarge)
        }
        Column(Modifier.weight(1f).fillMaxWidth().background(c.backgroundPrimary, RoundedCornerShape(18.dp))
            .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            for (group in draft.dish.groups) {
                Text(group.title, color = c.fontTertiary, style = Theme.typography.labelMedium)
                if (group.kind == ModifierKind.Extras) Extras(group, draft, onAction)
                else Choices(group, draft, onAction)
                HorizontalDivider(color = c.graphicDisabled)
            }
            Text("Комментарий для кухни", color = c.fontTertiary, style = Theme.typography.labelMedium)
            BasicTextField(
                value = draft.comment,
                onValueChange = { onAction(OrderAction.Comment(it)) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 70.dp)
                    .semantics { contentDescription = "Комментарий для кухни" }
                    .background(c.graphicQuadruple, RoundedCornerShape(12.dp)).padding(14.dp),
                textStyle = Theme.typography.labelSmall.copy(color = c.fontTertiary),
                cursorBrush = SolidColor(c.graphicPrimary), maxLines = 4,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AppButton("Отмена", cancel, Modifier.weight(1f), type = ButtonType.Surface)
            val action = if (draft.original == null) "Добавить в заказ" else "Сохранить"
            AppButton("$action · ${line.total.money()}", { onAction(OrderAction.SaveModifiers) },
                Modifier.weight(2f))
        }
    }
}

private val ModifierOption.label get() = if (priceDelta == 0L) title else "$title +${priceDelta.money()}"

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Choices(group: ModifierGroup, draft: ModifierDraft, onAction: (OrderAction) -> Unit) {
    val c = Theme.color
    val single = group.kind == ModifierKind.Size || group.kind == ModifierKind.Single
    val shape = RoundedCornerShape(12.dp)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        for (option in group.options) {
            val active = draft.count(option) > 0
            val style = if (active) Modifier.background(c.graphicSecondary, shape).border(2.dp, c.graphicPrimary, shape)
                else Modifier.background(c.graphicQuadruple, shape)
            Box(style.heightIn(min = 48.dp)
                .toggleable(active, interactionSource = remember { MutableInteractionSource() }, indication = null,
                    role = if (single) Role.RadioButton else Role.Checkbox) {
                    onAction(OrderAction.SelectOption(option.id))
                }.padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) {
                Text(option.label, color = if (active) c.fontSecondary else c.fontDisabled,
                    style = Theme.typography.labelSmall)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Extras(group: ModifierGroup, draft: ModifierDraft, onAction: (OrderAction) -> Unit) {
    val available = group.options.filter { draft.count(it) == 0 }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        group.options.filter { draft.count(it) > 0 }.forEach { option ->
            val count = draft.count(option)
            Row(Modifier.background(Theme.color.graphicSecondary, RoundedCornerShape(12.dp)),
                verticalAlignment = Alignment.CenterVertically) {
                AppButton("−", { onAction(OrderAction.SelectOption(option.id, -1)) },
                    Modifier.width(48.dp).semantics { contentDescription = "Уменьшить: ${option.title}" },
                    type = ButtonType.Secondary, size = ComponentSize.Small)
                Box(Modifier.heightIn(min = 48.dp).clickable(interactionSource = null, indication = null,
                    onClickLabel = "Убрать добавку") { onAction(OrderAction.SelectOption(option.id, -count)) }
                    .padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${option.title}  ✕", color = Theme.color.fontSecondary, style = Theme.typography.labelSmall)
                        Text("$count × ${option.priceDelta.money()}", color = Theme.color.fontDisabled,
                            style = Theme.typography.labelSmall.copy(fontSize = 14.sp))
                    }
                }
                AppButton("+", { onAction(OrderAction.SelectOption(option.id)) },
                    Modifier.width(48.dp).semantics { contentDescription = "Увеличить: ${option.title}" },
                    enabled = count < ModifierDraft.MAX_EXTRA, type = ButtonType.Secondary, size = ComponentSize.Small)
            }
        }
        if (available.isNotEmpty()) AppDropdown("+ Добавить", available.map { it.label }, -1,
            { onAction(OrderAction.SelectOption(available[it].id)) }, Modifier.width(176.dp),
            type = DropdownType.Secondary, minMenuWidth = 290.dp)
    }
}
