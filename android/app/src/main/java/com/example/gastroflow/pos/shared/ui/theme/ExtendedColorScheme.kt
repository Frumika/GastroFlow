package com.example.gastroflow.pos.shared.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtendedColorScheme(
    val positiveAction: Color,
    val onPositiveAction: Color,
)

internal val LocalExtendedScheme = staticCompositionLocalOf<ExtendedColorScheme> {
    error("ExtendedColorScheme is not provided")
}
