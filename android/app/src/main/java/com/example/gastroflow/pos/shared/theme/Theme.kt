package com.example.gastroflow.pos.shared.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import com.example.gastroflow.pos.shared.theme.color.AppColor
import com.example.gastroflow.pos.shared.theme.color.DarkTheme
import com.example.gastroflow.pos.shared.theme.color.LightTheme
import com.example.gastroflow.pos.shared.theme.type.AppTypography
import com.example.gastroflow.pos.shared.theme.type.DefaultTypography


private val LocalAppColor =
    staticCompositionLocalOf<AppColor> {
        error("AppColor are not provided")
    }

private val LocalAppTypography =
    staticCompositionLocalOf<AppTypography> {
        error("AppTypography is not provided")
    }


@Composable
fun AppTheme(
    mode: ThemeMode = ThemeMode.System,
    content: @Composable () -> Unit
) {

    val isDark = when (mode) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }

    val colors = if (isDark) {
        DarkTheme
    } else {
        LightTheme
    }

    CompositionLocalProvider(
        LocalAppColor provides colors,
        LocalAppTypography provides DefaultTypography,
        content = content,
    )
}


object Theme {
    val color: AppColor
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColor.current

    val typography: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current
}