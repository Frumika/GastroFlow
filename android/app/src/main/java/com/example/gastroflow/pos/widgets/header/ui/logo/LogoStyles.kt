package com.example.gastroflow.pos.widgets.header.ui.logo

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.darken


object LogoStyles {
    private const val PRESSED_LOGO_ALPHA = 0.1f

    val textStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
    )

    @Composable
    fun colors(enabled: Boolean, isPressed: Boolean): ButtonColors {
        val scheme = MaterialTheme.colorScheme

        val (containerColor, contentColor) = Color.Transparent to scheme.primary

        val fontColor = if (enabled && isPressed) {
            contentColor.darken(PRESSED_LOGO_ALPHA)
        } else {
            contentColor
        }

        return ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = fontColor,
        )
    }
}