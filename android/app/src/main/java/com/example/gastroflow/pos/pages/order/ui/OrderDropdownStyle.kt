package com.example.gastroflow.pos.pages.order.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme

internal object OrderDropdownStyle {
    val anchorShape = RoundedCornerShape(12.dp)
    val menuShape = RoundedCornerShape(16.dp)
    val itemHeight = 48.dp
    val itemSpacing = 6.dp
    val listHeight = itemHeight * 6 + itemSpacing * 5
    val menuPadding = 12.dp

    @Composable
    fun background(expanded: Boolean, pressed: Boolean, onWhite: Boolean) = when {
        expanded -> Theme.color.graphicSecondary
        pressed -> Theme.color.graphicQuadrupleActive
        onWhite -> Theme.color.graphicQuadruple
        else -> Theme.color.backgroundPrimary
    }
}
