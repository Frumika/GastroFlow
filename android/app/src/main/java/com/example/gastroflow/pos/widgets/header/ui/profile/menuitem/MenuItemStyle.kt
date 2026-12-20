package com.example.gastroflow.pos.widgets.header.ui.profile.menuitem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme


object MenuItemStyle {
    val minHeight = 48.dp

    val shape = RoundedCornerShape(12.dp)

    val contentPadding = PaddingValues(
        horizontal = 16.dp,
        vertical = 10.dp,
    )

    val iconSize = 24.dp


    val fontColor: Color
        @Composable
        get() = Theme.color.fontTertiary

    val iconColor: Color
        @Composable
        get() = Theme.color.iconPrimary


    @Composable
    fun containerColor(pressed: Boolean): Color {
        val colors = Theme.color

        return when (pressed) {
            true -> colors.graphicQuadrupleActive
            false -> colors.graphicQuadruple
        }
    }
}