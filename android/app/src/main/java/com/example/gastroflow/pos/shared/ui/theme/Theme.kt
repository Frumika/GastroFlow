package com.example.gastroflow.pos.shared.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Green400,
    onPrimary = Color.White,

    secondary = Blue400,
    onSecondary = Color.White,
)

private val LightColorScheme = lightColorScheme(
    primary = Green400,
    onPrimary = Color.White,

    secondary = Blue400,
    onSecondary = Color.White,
)

private val LightExtendedColorScheme = ExtendedColorScheme(
    positiveAction = Green400,
    onPositiveAction = Color.White,

    )

private val DarkExtendedColorScheme = ExtendedColorScheme(
    positiveAction = Green400,
    onPositiveAction = Color.White,
)

@Composable
fun GastroFlowPOSTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    val extendedScheme = if (darkTheme) {
        DarkExtendedColorScheme
    } else {
        LightExtendedColorScheme
    }

    CompositionLocalProvider(
        LocalExtendedScheme provides extendedScheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}

object GastroFlowTheme {
    val scheme: ExtendedColorScheme
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedScheme.current
}