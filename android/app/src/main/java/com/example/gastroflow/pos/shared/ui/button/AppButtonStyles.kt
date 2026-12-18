package com.example.gastroflow.pos.shared.ui.button

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.darken
import com.example.gastroflow.pos.shared.ui.ComponentSize


internal object AppButtonStyles {
    private const val PRESSED_OVERLAY_ALPHA = 0.025f

    @Composable
    fun size(size: ComponentSize): ButtonSizes {
        return when (size) {
            ComponentSize.Small -> ButtonSizes(
                minHeight = 48.dp,
                contentPadding = PaddingValues(
                    12.dp, 8.dp
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = MaterialTheme.typography.labelSmall,
            )

            ComponentSize.Medium -> ButtonSizes(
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

            ComponentSize.Large -> ButtonSizes(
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
    fun colors(type: ButtonType, pressed: Boolean): ButtonColors {
        val scheme = MaterialTheme.colorScheme

        val (containerColor, contentColor) = when (type) {
            ButtonType.Primary -> scheme.primary to scheme.onPrimary
            ButtonType.Secondary -> scheme.secondary to scheme.onSecondary
        }

        val backgroundColor = if (pressed) {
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