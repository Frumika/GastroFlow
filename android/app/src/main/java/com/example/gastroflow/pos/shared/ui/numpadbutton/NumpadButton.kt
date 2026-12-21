package com.example.gastroflow.pos.shared.ui.numpadbutton

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role


@Composable
fun NumButton(
    modifier: Modifier = Modifier,
    text: String,
    type: NumpadButtonType,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val colors = NumpadButtonStyle.colors(type, pressed)
    val fontStyle = NumpadButtonStyle.fontStyle(type)

    Box(
        modifier = modifier
            .background(
                color = colors.containerColor,
                shape = NumpadButtonStyle.keyShape
            )
            .clip(NumpadButtonStyle.keyShape)
            .clickable(
                interactionSource = interactionSource,
                role = Role.Button,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = colors.contentColor,
            style = fontStyle,
        )
    }
}