package com.example.gastroflow.pos.widgets.header.ui.profile.menuitem

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.R


@Composable
internal fun ProfileMenuItem(
    modifier: Modifier = Modifier,
    text: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val pressed by interactionSource.collectIsPressedAsState()


    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = MenuItemStyle.minHeight)
            .clip(MenuItemStyle.shape)
            .background(MenuItemStyle.containerColor(pressed))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(MenuItemStyle.contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            color = MenuItemStyle.fontColor,
            style = Theme.typography.labelSmall,
        )

        Icon(
            modifier = Modifier
                .size(MenuItemStyle.iconSize)
                .rotate(-90f),
            painter = painterResource(R.drawable.ic_down_small_fill),
            contentDescription = null,
            tint = MenuItemStyle.iconColor,
        )
    }
}