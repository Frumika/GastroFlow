package com.example.gastroflow.pos.shared.ui.button


import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import com.example.gastroflow.pos.shared.ui.ComponentSize


enum class ButtonType {
    Primary,
    Secondary,
    Tertiary,
}

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    enabled: Boolean = true,
    size: ComponentSize = ComponentSize.Medium,
    type: ButtonType = ButtonType.Primary
) {

    val interactionSource = remember {
        MutableInteractionSource()
    }

    val isPressed by interactionSource.collectIsPressedAsState()

    val sizes = AppButtonStyles.size(size)
    val colors = AppButtonStyles.colors(type, isPressed)


    CompositionLocalProvider(
        LocalRippleConfiguration provides null
    ) {
        Button(
            onClick = onClick,
            modifier = modifier.heightIn(min = sizes.minHeight),
            interactionSource = interactionSource,
            enabled = enabled,
            elevation = null,
            shape = RoundedCornerShape(sizes.cornerRadius),
            contentPadding = sizes.contentPadding,
            colors = colors
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = null,
                    modifier = Modifier.size(sizes.iconSize)
                )

                Spacer(
                    modifier = Modifier.width(sizes.iconSpacing)
                )
            }

            Text(
                text = text,
                style = sizes.textStyle,
            )
        }
    }
}