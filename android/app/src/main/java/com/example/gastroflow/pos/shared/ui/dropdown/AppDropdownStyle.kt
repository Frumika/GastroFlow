package com.example.gastroflow.pos.shared.ui.dropdown

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme

enum class DropdownType { Primary, Secondary }

internal object AppDropdownStyle {
    val anchorShape = RoundedCornerShape(12.dp)
    val menuShape = RoundedCornerShape(16.dp)
    val itemHeight = 48.dp
    val itemSpacing = 6.dp
    val listHeight = itemHeight * 6 + itemSpacing * 5
    val menuPadding = 6.dp

    @Composable
    fun background(selected: Boolean, pressed: Boolean, type: DropdownType) = when {
        selected -> Theme.color.graphicSecondary
        pressed -> Theme.color.graphicQuadrupleActive
        type == DropdownType.Secondary -> Theme.color.graphicQuadruple
        else -> Theme.color.backgroundPrimary
    }
}
