package com.example.gastroflow.pos.widgets.header.ui.profile.profilemenu

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme

internal object ProfileMenuStyle {

    val width = 308.dp

    val shape = RoundedCornerShape(16.dp)

    val offset = DpOffset(
        x = 0.dp,
        y = 8.dp,
    )

    val shadowElevation = 6.dp

    val contentPadding = PaddingValues(
        horizontal = 12.dp,
        vertical = 4.dp,
    )

    val employeeInfoPadding = PaddingValues(
        horizontal = 8.dp,
        vertical = 8.dp,
    )

    val itemSpacing = 8.dp
    val employeeInfoSpacing = 4.dp
    val exitButtonSpacing = 8.dp

    val containerColor: Color
        @Composable
        get() = Theme.color.backgroundPrimary

    val employeeNameColor: Color
        @Composable
        get() = Theme.color.fontTertiary

    val shiftInfoColor: Color
        @Composable
        get() = Theme.color.fontPositive
}