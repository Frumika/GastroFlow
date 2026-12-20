package com.example.gastroflow.pos.shared.ui.button

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize


internal object AppButtonStyle {
    @Composable
    fun size(size: ComponentSize): ButtonSizes {
        return when (size) {
            ComponentSize.Small -> ButtonSizes(
                minHeight = 48.dp,
                contentPadding = PaddingValues(
                    horizontal = 12.dp,
                    vertical = 8.dp
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = Theme.typography.labelSmall,
            )

            ComponentSize.Medium -> ButtonSizes(
                minHeight = 56.dp,
                contentPadding = PaddingValues(
                    horizontal = 30.dp,
                    vertical = 16.dp,
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = Theme.typography.labelMedium
            )

            ComponentSize.Large -> ButtonSizes(
                minHeight = 64.dp,
                contentPadding = PaddingValues(
                    horizontal = 32.dp,
                    vertical = 16.dp,
                ),
                cornerRadius = 12.dp,
                iconSize = 16.dp,
                iconSpacing = 4.dp,
                textStyle = Theme.typography.labelLarge
            )
        }
    }

    @Composable
    fun colors(
        type: ButtonType,
        pressed: Boolean,
        enabled: Boolean,
    ): ButtonColors {
        val scheme = Theme.color

        val (containerColor, contentColor) = if (!enabled) {
            scheme.graphicDisabled to scheme.fontDisabled
        } else {
            when (type) {
                ButtonType.Primary -> when (pressed) {
                    true -> scheme.graphicPrimaryActive
                    false -> scheme.graphicPrimary
                } to scheme.fontPrimary

                ButtonType.Secondary -> when (pressed) {
                    true -> scheme.graphicSecondaryActive
                    false -> scheme.graphicSecondary
                } to scheme.fontSecondary

                ButtonType.Warning -> (if (pressed) scheme.graphicWarningActive
                    else scheme.graphicWarning) to scheme.fontWarning
                ButtonType.Positive -> (if (pressed) scheme.graphicPositiveActive
                    else scheme.graphicPositive) to scheme.fontPositive
                ButtonType.Neutral -> (if (pressed) scheme.graphicQuadrupleActive
                    else scheme.graphicQuadruple) to scheme.fontDisabled
                ButtonType.Surface -> (if (pressed) scheme.graphicQuadrupleActive
                    else scheme.backgroundPrimary) to scheme.fontSecondary

                ButtonType.Accent -> when (pressed) {
                    true -> scheme.graphicAccentActive
                    false -> scheme.graphicAccent
                } to scheme.fontAccent
            }
        }

        return ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = scheme.graphicDisabled,
            disabledContentColor = scheme.fontDisabled,
        )
    }
}