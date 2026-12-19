package com.example.gastroflow.pos.widgets.header.ui.logo

import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme


object LogoStyle {
    val textStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontSize = 25.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
    )

    @Composable
    fun colors(enabled: Boolean, pressed: Boolean): ButtonColors {
        val scheme = Theme.color

        val (containerColor, contentColor) = when (enabled && pressed) {
            true -> scheme.graphicTertiary to scheme.graphicPrimaryActive
            false -> scheme.graphicTertiary to scheme.graphicPrimary
        }

        return ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )
    }
}