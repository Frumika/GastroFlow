package com.example.gastroflow.pos.widgets.header.ui.tabitem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme


object TabItemStyle {
    val minHeight = 48.dp
    val shape = RoundedCornerShape(12.dp)
    val contentPadding = PaddingValues(
        horizontal = 24.dp,
        vertical = 12.dp,
    )

    @Composable
    fun containerColor(
        selected: Boolean,
        pressed: Boolean,
    ): Color {
        val scheme = Theme.color

        return if (selected && pressed) {
            scheme.graphicSecondaryActive
        } else if (!selected && pressed) {
            scheme.graphicTertiaryActive
        } else if (selected && !pressed) {
            scheme.graphicSecondary
        } else {
            scheme.graphicTertiary
        }
    }

    @Composable
    fun contentColor(
        selected: Boolean
    ): Color {
        val scheme = Theme.color

        return if (selected) {
            scheme.fontSecondary
        } else {
            scheme.fontTertiary
        }
    }
}