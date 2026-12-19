package com.example.gastroflow.pos.widgets.header.ui.profile.profilemenu

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType

import com.example.gastroflow.pos.widgets.header.ui.profile.menuitem.ProfileMenuItem


@Composable
internal fun ProfileMenu(
    modifier: Modifier = Modifier,
    expanded: Boolean,
    employeeName: String,
    roleName: String,
    shiftStartTime: String,
    onDismissRequest: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier.width(ProfileMenuStyle.width),
        offset = ProfileMenuStyle.offset,
        shape = ProfileMenuStyle.shape,
        containerColor = ProfileMenuStyle.containerColor,
        shadowElevation = ProfileMenuStyle.shadowElevation,
        tonalElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(ProfileMenuStyle.contentPadding),
            verticalArrangement = Arrangement.spacedBy(
                ProfileMenuStyle.itemSpacing
            ),

            ) {
            EmployeeInfo(
                employeeName = employeeName,
                roleName = roleName,
                shiftStartTime = shiftStartTime,
            )

            content()
        }
    }
}

@Composable
private fun EmployeeInfo(
    employeeName: String,
    roleName: String,
    shiftStartTime: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(ProfileMenuStyle.employeeInfoPadding),
        verticalArrangement = Arrangement.spacedBy(
            ProfileMenuStyle.employeeInfoSpacing
        ),
    ) {
        Text(
            text = employeeName,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
            ),
            color = ProfileMenuStyle.employeeNameColor,
        )

        Text(
            text = "$roleName · Смена с $shiftStartTime",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
            ),
            color = ProfileMenuStyle.shiftInfoColor,
        )
    }
}