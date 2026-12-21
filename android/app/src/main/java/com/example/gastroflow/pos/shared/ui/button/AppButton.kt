package com.example.gastroflow.pos.shared.ui.button


import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.text.style.TextOverflow
import com.example.gastroflow.pos.shared.ui.ComponentSize


@Composable
fun AppButton(
    text: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: Painter? = null,
    enabled: Boolean = true,
    size: ComponentSize = ComponentSize.Medium,
    type: ButtonType = ButtonType.Primary,
    iconDescription: String? = null,
    singleLine: Boolean = false,
) {

    require(text != null || (icon != null && !iconDescription.isNullOrBlank()))
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val pressed by interactionSource.collectIsPressedAsState()

    val sizes = AppButtonStyle.size(size)
    val colors = AppButtonStyle.colors(type, pressed, enabled)


    CompositionLocalProvider(
        LocalRippleConfiguration provides null
    ) {
        Button(
            onClick = onClick,
            modifier = if (text == null) modifier.size(sizes.minHeight) else modifier.heightIn(min = sizes.minHeight),
            interactionSource = interactionSource,
            enabled = enabled,
            elevation = null,
            shape = RoundedCornerShape(sizes.cornerRadius),
            contentPadding = if (text == null) PaddingValues() else sizes.contentPadding,
            colors = colors
        ) {
            if (icon != null) {
                Icon(
                    painter = icon,
                    contentDescription = iconDescription,
                    modifier = Modifier.size(sizes.iconSize)
                )

                if (text != null) Spacer(
                    modifier = Modifier.width(sizes.iconSpacing)
                )
            }

            if (text != null) Text(
                text = text,
                style = sizes.textStyle,
                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                overflow = if (singleLine) TextOverflow.Ellipsis else TextOverflow.Clip,
            )
        }
    }
}