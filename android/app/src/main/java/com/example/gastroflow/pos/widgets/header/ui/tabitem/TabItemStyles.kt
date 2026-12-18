package com.example.gastroflow.pos.widgets.header.ui.tabitem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.darken


object TabItemStyles {
    private const val PRESSED_OVERLAY_ALPHA = 0.025f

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
        val scheme = MaterialTheme.colorScheme

        val color = if (selected) {
            scheme.secondary
        } else {
            Color.Transparent
        }

        return if (selected && pressed) {
            color.darken(PRESSED_OVERLAY_ALPHA)
        } else if (pressed) {
            scheme.secondary
        } else {
            color
        }
    }

    @Composable
    fun contentColor(
        selected: Boolean
    ): Color {
        val scheme = MaterialTheme.colorScheme

        return if (selected) {
            scheme.primary
        } else {
            scheme.tertiary
        }
    }
}