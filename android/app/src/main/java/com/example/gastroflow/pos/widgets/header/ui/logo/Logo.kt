package com.example.gastroflow.pos.widgets.header.ui.logo

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
internal fun Logo(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isPressed by interactionSource.collectIsPressedAsState()
    val colors = LogoStyle.colors(enabled, isPressed)


    CompositionLocalProvider(
        LocalRippleConfiguration provides null
    ) {
        Button(
            modifier = modifier,
            onClick = onClick,
            interactionSource = interactionSource,
            enabled = enabled,
            elevation = null,
            colors = colors,
            contentPadding = PaddingValues(0.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = "GastroFlow",
                style = LogoStyle.textStyle,
            )
        }
    }
}