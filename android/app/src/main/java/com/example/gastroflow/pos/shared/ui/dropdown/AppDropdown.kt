package com.example.gastroflow.pos.shared.ui.dropdown

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.shared.theme.Theme

@Composable
internal fun AppDropdown(
    label: String,
    items: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    type: DropdownType = DropdownType.Primary,
    minMenuWidth: Dp = 0.dp,
    suffix: ((Int) -> String)? = null,
    footer: (@Composable (dismiss: () -> Unit) -> Unit)? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val colors = Theme.color
    val style = AppDropdownStyle
    val windowHeight = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() }
    val maxListHeight = (windowHeight - 250.dp).coerceIn(style.itemHeight, style.listHeight)
    BoxWithConstraints(modifier, propagateMinConstraints = true) {
        val menuWidth = maxWidth.coerceAtLeast(minMenuWidth)
        Row(
            Modifier.heightIn(min = style.itemHeight)
                .background(style.background(false, pressed, type), style.anchorShape)
                .clickable(interactionSource = interaction, indication = null, role = Role.DropdownList) {
                    focus.clearFocus()
                    expanded = true
                }
                .padding(start = 12.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            DropdownLabel(label, suffix?.takeIf { selectedIndex in items.indices }?.invoke(selectedIndex),
                selected = false, modifier = Modifier.weight(1f))
            Icon(
                painterResource(R.drawable.ic_down_small_fill), contentDescription = null,
                modifier = Modifier.size(24.dp).rotate(if (expanded) 180f else 0f),
                tint = colors.iconPrimary,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(menuWidth),
            offset = DpOffset(0.dp, 6.dp),
            shape = style.menuShape,
            containerColor = colors.backgroundPrimary,
            shadowElevation = 6.dp,
            tonalElevation = 0.dp,
        ) {
            // Прокручивается только список. Нижнее действие остаётся на месте.
            Column(
                Modifier.fillMaxWidth().heightIn(max = maxListHeight)
                    .verticalScroll(rememberScrollState()).padding(horizontal = style.menuPadding),
                verticalArrangement = Arrangement.spacedBy(style.itemSpacing),
            ) {
                items.forEachIndexed { index, title ->
                    val selected = index == selectedIndex
                    val source = remember { MutableInteractionSource() }
                    val down by source.collectIsPressedAsState()
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = style.itemHeight)
                            .background(style.background(selected, down, DropdownType.Primary), style.anchorShape)
                            .selectable(selected, interactionSource = source, indication = null) {
                                expanded = false
                                onSelect(index)
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        DropdownLabel(title, suffix?.invoke(index), selected, Modifier.weight(1f))
                        if (selected) {
                            Icon(painterResource(R.drawable.ic_check), contentDescription = null,
                                tint = colors.iconPrimary)
                        }
                    }
                }
            }
            footer?.invoke { expanded = false }
        }
    }
}

@Composable
private fun DropdownLabel(title: String, suffix: String?, selected: Boolean, modifier: Modifier) {
    val color = if (selected) Theme.color.fontSecondary else Theme.color.fontTertiary
    val style = Theme.typography.labelSmall
    if (suffix == null) {
        Text(title, modifier, style = style, color = color)
    } else {
        Row(modifier, verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f, fill = false), style = style, color = color,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(suffix, style = style, color = color, maxLines = 1)
        }
    }
}
