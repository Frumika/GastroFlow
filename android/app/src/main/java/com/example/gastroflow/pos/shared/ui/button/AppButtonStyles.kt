package com.example.gastroflow.pos.shared.ui.button

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.ui.ComponentSize


internal data class ButtonProps(
    val minHeight: Dp,
    val contentPadding: PaddingValues,
    val cornerRadius: Dp,
    val iconSize: Dp,
    val iconSpacing: Dp,
    val textStyle: TextStyle,
)


internal object AppButtonStyles {
    private const val PRESSED_OVERLAY_ALPHA = 0.1f

    @Composable
    fun size(size: ComponentSize): ButtonProps {
        return when (size) {
            ComponentSize.Small -> ButtonProps(
                minHeight = 48.dp,
                contentPadding = PaddingValues(
                    12.dp, 8.dp
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = MaterialTheme.typography.labelSmall,
            )

            ComponentSize.Medium -> ButtonProps(
                minHeight = 56.dp,
                contentPadding = PaddingValues(
                    30.dp,
                    16.dp,
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = MaterialTheme.typography.labelMedium
            )

            ComponentSize.Large -> ButtonProps(
                minHeight = 64.dp,
                contentPadding = PaddingValues(
                    32.dp,
                    16.dp,
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = MaterialTheme.typography.labelLarge
            )
        }
    }

    @Composable
    fun colors(type: ButtonType, isPressed: Boolean): ButtonColors {
        val scheme = MaterialTheme.colorScheme

        val (containerColor, contentColor) = when (type) {
            ButtonType.Primary -> scheme.primary to scheme.onPrimary
            ButtonType.Secondary -> scheme.secondary to scheme.onSecondary
            ButtonType.Tertiary -> scheme.primary to scheme.onPrimary
        }

        val backgroundColor = if (isPressed) {
            containerColor.darken(PRESSED_OVERLAY_ALPHA)
        } else {
            containerColor
        }

        return ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = contentColor,
        )
    }
}

private fun Color.darken(amount: Float): Color {
    return Color.Black
        .copy(alpha = amount)
        .compositeOver(this)
}