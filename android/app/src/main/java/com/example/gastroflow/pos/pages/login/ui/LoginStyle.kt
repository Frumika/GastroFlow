package com.example.gastroflow.pos.pages.login.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme

internal object LoginStyle {
    val cardWidth = 528.dp
    val cardShape = RoundedCornerShape(24.dp)
    val keyShape = RoundedCornerShape(16.dp)
    val keySpacing = 12.dp
    val dotSize = 18.dp

    val title
        @Composable get() = Theme.typography.labelLarge.copy(
            fontSize = 30.sp, fontWeight = FontWeight.Bold,
        )

    val hint
        @Composable get() = Theme.typography.labelMedium.copy(fontWeight = FontWeight.Normal)

    val footer
        @Composable get() = Theme.typography.labelSmall.copy(fontWeight = FontWeight.Normal)

    val number
        @Composable get() = Theme.typography.labelLarge.copy(fontSize = 30.sp)

    @Composable
    fun keyBackground(isDigit: Boolean, pressed: Boolean) = with(Theme.color) {
        when {
            isDigit && pressed -> graphicQuadrupleActive
            isDigit -> graphicQuadruple
            pressed -> graphicTertiaryActive
            else -> graphicTertiary
        }
    }
}
