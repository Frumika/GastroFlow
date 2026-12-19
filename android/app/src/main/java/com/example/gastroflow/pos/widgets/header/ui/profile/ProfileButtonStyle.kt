package com.example.gastroflow.pos.widgets.header.ui.profile

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.theme.color.Blue400


object ProfileButtonStyle {
    val minHeight = 48.dp
    val shape = RoundedCornerShape(14.dp)
    val contentPadding = PaddingValues(
        horizontal = 20.dp,
        vertical = 0.dp,
    )
    val iconSize = 24.dp
    val iconNameSpacing = 12.dp
    val borderWidth = 1.dp
    val textStyle = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
    )


    @Composable
    fun containerColor(
        expanded: Boolean,
        pressed: Boolean,
    ): Color {
        val colors = Theme.color

        return when {
            !pressed && !expanded -> colors.backgroundSecondary
            pressed && !expanded -> colors.graphicSecondary
            !pressed && expanded -> colors.graphicSecondary
            else -> colors.graphicSecondary
        }
    }

    @Composable
    fun borderColor(expanded: Boolean): Color {
        return if (expanded) {
            Theme.color.graphicPrimary
        } else {
            Color.Transparent
        }
    }

    val fontColor
        @Composable
        get() = Theme.color.fontTertiary

    val iconColor
        @Composable
        get() = Theme.color.iconPrimary


}