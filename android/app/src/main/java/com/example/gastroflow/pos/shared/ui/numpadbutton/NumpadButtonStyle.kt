package com.example.gastroflow.pos.shared.ui.numpadbutton


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme


object NumpadButtonStyle {

    val keyShape
        @Composable
        get() = RoundedCornerShape(16.dp)

    @Composable
    fun colors(
        type: NumpadButtonType,
        pressed: Boolean,
    ): NumpadButtonColors {
        val scheme = Theme.color

        val (containerColor, contentColor) = when (type) {
            NumpadButtonType.Digit -> if (pressed) {
                scheme.graphicQuadrupleActive
            } else {
                scheme.graphicQuadruple
            } to scheme.fontTertiary

            NumpadButtonType.Primary -> if (pressed) {
                scheme.graphicTertiaryActive
            } else {
                scheme.graphicTertiary
            } to scheme.fontSecondary

            NumpadButtonType.Secondary -> if (pressed) {
                scheme.graphicTertiaryActive
            } else {
                scheme.graphicTertiary
            } to scheme.fontQuadruple
        }

        return NumpadButtonColors(
            containerColor = containerColor,
            contentColor = contentColor,
        )
    }

    @Composable
    fun fontStyle(type: NumpadButtonType): TextStyle {
        val typography = Theme.typography

        return if (type == NumpadButtonType.Digit) {
            TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 29.sp,
                fontWeight = FontWeight.SemiBold,
            )
        } else {
            TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 17.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}