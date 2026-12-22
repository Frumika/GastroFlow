package com.example.gastroflow.pos.widgets.header.ui.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType
import com.example.gastroflow.pos.widgets.header.ui.profile.menuitem.ProfileMenuItem
import com.example.gastroflow.pos.widgets.header.ui.profile.profilebutton.ProfileButton
import com.example.gastroflow.pos.widgets.header.ui.profile.profilemenu.ProfileMenu
import com.example.gastroflow.pos.widgets.header.ui.profile.profilemenu.ProfileMenuStyle


@Composable
internal fun Profile(
    modifier: Modifier = Modifier,
    employee: Employee,
    onAction: (ProfileAction) -> Unit,
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    fun handleAction(action: ProfileAction) {
        expanded = false
        onAction(action)
    }

    Box(
        modifier = modifier,
    ) {
        ProfileButton(
            employeeName = employee.fullName,
            expanded = expanded,
            onClick = { expanded = !expanded }
        )

        ProfileMenu(
            expanded = expanded,
            employee = employee,
            onDismissRequest = { expanded = false }
        ) {
            ProfileMenuItem(
                text = "Мой профиль",
                onClick = {
                    handleAction(ProfileAction.OpenProfile)
                },
            )

            ProfileMenuItem(
                text = "Личные настройки",
                onClick = {
                    handleAction(ProfileAction.OpenSettings)
                },
            )

            ProfileMenuItem(
                text = "Отчёт по смене",
                onClick = {
                    handleAction(ProfileAction.OpenShiftReport)
                },
            )

            ProfileMenuItem(
                text = "Сменить сотрудника",
                onClick = { handleAction(ProfileAction.SwitchEmployee) },
            )

            AppButton(
                text = "Завершить смену",
                type = ButtonType.Accent,
                size = ComponentSize.Small,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = ProfileMenuStyle.exitButtonSpacing
                    ),
                onClick = {
                    handleAction(ProfileAction.ExitShift)
                },
            )
        }

    }

}