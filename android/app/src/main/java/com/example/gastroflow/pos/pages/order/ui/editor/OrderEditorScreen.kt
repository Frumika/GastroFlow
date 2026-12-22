package com.example.gastroflow.pos.pages.order.ui.editor

import androidx.compose.foundation.*
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import com.example.gastroflow.pos.pages.order.ui.editor.modifierpanel.ModifierPanel
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderUiState
import com.example.gastroflow.pos.pages.order.ui.editor.menupanel.MenuPanel
import com.example.gastroflow.pos.pages.order.ui.editor.orderpanel.GuestProfileDialog
import com.example.gastroflow.pos.pages.order.ui.editor.orderpanel.OrderPanel
import com.example.gastroflow.pos.pages.order.ui.editor.orderpanel.RemoveGuestDialog
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.button.AppButton

@Composable
fun OrderEditorScreen(state: OrderUiState, onAction: (OrderAction) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            state.error != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(state.error, color = Theme.color.fontAccent, style = Theme.typography.labelMedium)
                AppButton("Загрузить заново", { onAction(OrderAction.Retry) })
            }
            state.loading -> CircularProgressIndicator(color = Theme.color.graphicPrimary)
            else -> {
                state.guestProfiles?.let { profiles ->
                    state.order.guest?.let { guest ->
                        key(guest.number) { GuestProfileDialog(guest, profiles, onAction) }
                    }
                }
                state.pendingGuestRemoval?.let { guest ->
                    RemoveGuestDialog(
                        guest = guest,
                        onConfirm = { onAction(OrderAction.ConfirmGuestRemoval) },
                        onDismiss = { onAction(OrderAction.CancelGuestRemoval) },
                    )
                }
                val panelWidth = (maxWidth * 0.3625f).coerceIn(380.dp, 560.dp)
                val grid = rememberLazyGridState()
                LaunchedEffect(state.category, state.search) { grid.scrollToItem(0) }
                val notifier = LocalNotifier.current
                Row(Modifier.fillMaxSize().background(Theme.color.backgroundSecondary)) {
                    OrderPanel(
                        state.order, state.tables, { action ->
                            if (state.draft == null) onAction(action)
                            else notifier.show("Сохраните или отмените изменения блюда")
                        },
                        Modifier.width(panelWidth).padding(top = 8.dp)
                            .clip(RoundedCornerShape(topEnd = 18.dp)),
                    )
                    if (state.draft == null) MenuPanel(state, onAction, grid, Modifier.weight(1f))
                    else ModifierPanel(state.draft, onAction, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
internal fun Choice(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = Theme.color
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val background = when {
        selected -> colors.selectionBackground
        pressed -> colors.graphicQuadrupleActive
        else -> colors.backgroundPrimary
    }
    Box(
        modifier.heightIn(min = 48.dp)
            .background(background, RoundedCornerShape(12.dp))
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            title,
            color = if (selected) colors.fontPrimary else colors.fontTertiary,
            style = Theme.typography.labelSmall,
        )
    }
}
