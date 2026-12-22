package com.example.gastroflow.pos.shared.ui.numpadbutton


import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize


object NumpadButtonStyle {

    val buttonShape
        @Composable
        get() = RoundedCornerShape(16.dp)

    @Composable
    fun colors(
        type: NumpadButtonType,
        pressed: Boolean,
    ): ButtonColors {
        val scheme = Theme.color

        val (containerColor, contentColor) = when (type) {

            NumpadButtonType.Digit -> if (pressed) {
                scheme.graphicQuadrupleActive
            } else {
                scheme.graphicQuadruple
            } to scheme.fontQuadruple


            NumpadButtonType.TextPrimary -> if (pressed) {
                scheme.graphicQuadrupleActive
            } else {
                scheme.graphicQuadruple
            } to scheme.fontQuadruple


            NumpadButtonType.TextSecondary -> if (pressed) {
                scheme.graphicQuadrupleActive
            } else {
                scheme.graphicQuadruple
            } to scheme.fontSecondary


            NumpadButtonType.TextTertiary -> if (pressed) {
                scheme.graphicSecondaryActive
            } else {
                scheme.graphicSecondary
            } to scheme.fontSecondary
        }

        return ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = scheme.graphicDisabled,
            disabledContentColor = scheme.fontDisabled,
        )
    }

    @Composable
    fun fontStyle(type: NumpadButtonType, size: ComponentSize): TextStyle {

        return if (type == NumpadButtonType.Digit) {

            if (size == ComponentSize.Large) {
                TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 29.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

        } else {

            if (size == ComponentSize.Large) {
                TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            } else {
                TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }

        }
    }
}