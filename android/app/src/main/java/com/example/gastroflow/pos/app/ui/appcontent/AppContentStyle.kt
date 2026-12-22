package com.example.gastroflow.pos.app.ui.appcontent

import androidx.compose.runtime.Composable
import com.example.gastroflow.pos.shared.theme.Theme


internal object AppContentStyle {
    val backgroundColor
        @Composable
        get() = Theme.color.backgroundPrimary

    val textStyle
        @Composable
        get() = Theme.typography.labelLarge

    val textColor
        @Composable
        get() = Theme.color.fontTertiary
}