package com.example.gastroflow.pos.widgets.header.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme

object AppHeaderStyle {

    val contentPadding = PaddingValues(
        horizontal = 24.dp,
        vertical = 14.dp
    )

    val logoTabSpacing = 32.dp
    val profileSpacing = 16.dp
    val themeButtonSize = 48.dp
    val backgroundColor: Color
        @Composable
        get() = Theme.color.backgroundPrimary
}