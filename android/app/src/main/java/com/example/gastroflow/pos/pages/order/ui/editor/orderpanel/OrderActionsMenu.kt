package com.example.gastroflow.pos.pages.order.ui.editor.orderpanel

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.entities.order.model.Guest
import com.example.gastroflow.pos.shared.ui.dropdown.AppDropdownStyle
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType

@Composable
internal fun OrderActionsMenu(guestNumber: Long, onRemoveGuest: () -> Unit) {
    var expanded by remember(guestNumber) { mutableStateOf(false) }
    Box {
        AppButton(
            text = "⋮",
            onClick = { expanded = true },
            modifier = Modifier.size(60.dp).semantics { contentDescription = "Ещё действия" },
            type = ButtonType.Secondary,
            size = ComponentSize.Small,
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = AppDropdownStyle.menuShape,
            containerColor = Theme.color.backgroundPrimary,
            tonalElevation = 0.dp,
        ) {
            DropdownMenuItem(
                text = {
                    Text("Убрать гостя", color = Theme.color.fontAccent, style = Theme.typography.labelSmall)
                },
                onClick = {
                    expanded = false
                    onRemoveGuest()
                },
            )
        }
    }
}

@Composable
internal fun RemoveGuestDialog(guest: Guest, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Theme.color.backgroundPrimary,
        titleContentColor = Theme.color.fontTertiary,
        textContentColor = Theme.color.fontDisabled,
        title = { Text(guest.profileName?.let { "Убрать гостя «$it»?" } ?: "Убрать гостя № ${guest.number}?", style = Theme.typography.labelLarge) },
        text = {
            Text(
                "Все позиции этого гостя на сумму ${guest.total.money()} будут удалены из заказа.",
                style = Theme.typography.labelSmall,
            )
        },
        dismissButton = {
            AppButton("Отмена", onDismiss, size = ComponentSize.Small, type = ButtonType.Secondary)
        },
        confirmButton = {
            AppButton("Убрать гостя", onConfirm, size = ComponentSize.Small, type = ButtonType.Accent)
        },
    )
}
