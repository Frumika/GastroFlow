package com.example.gastroflow.pos.shared.ui.numpadbutton

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.Button
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.shared.ui.ComponentSize


@Composable
fun NumpadButton(
    modifier: Modifier = Modifier,
    text: String,
    type: NumpadButtonType,
    size: ComponentSize = ComponentSize.Medium,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = NumpadButtonStyle.colors(type, pressed)
    val fontStyle = NumpadButtonStyle.fontStyle(type, size)

    CompositionLocalProvider(
        LocalRippleConfiguration provides null
    ) {
        Button(
            modifier = modifier,
            onClick = onClick,
            interactionSource = interactionSource,
            enabled = enabled,
            elevation = null,
            shape = NumpadButtonStyle.buttonShape,
            colors = colors,
        ) {
            Text(
                text = text,
                style = fontStyle,
            )
        }
    }
}