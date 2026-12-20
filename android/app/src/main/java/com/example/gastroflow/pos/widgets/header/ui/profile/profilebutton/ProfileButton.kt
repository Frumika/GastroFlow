package com.example.gastroflow.pos.widgets.header.ui.profile.profilebutton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.R


@Composable
internal fun ProfileButton(
    modifier: Modifier = Modifier,
    employeeName: String,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val interactionSource = remember {
        MutableInteractionSource()
    }

    val pressed by interactionSource.collectIsPressedAsState()

    val containerColor = ProfileButtonStyle.containerColor(
        expanded = expanded,
        pressed = pressed,
    )

    val borderColor = ProfileButtonStyle.borderColor(
        expanded = expanded,
    )

    Row(
        modifier
            .heightIn(min = ProfileButtonStyle.minHeight)
            .clip(ProfileButtonStyle.shape)
            .background(containerColor)
            .border(
                width = ProfileButtonStyle.borderWidth,
                color = borderColor,
                shape = ProfileButtonStyle.shape,
            )
            .clickable(
                interactionSource = interactionSource,
                role = Role.Button,
                indication = null,
                onClick = onClick,
            )
            .padding(ProfileButtonStyle.contentPadding),

        horizontalArrangement = Arrangement.spacedBy(ProfileButtonStyle.chevronGap),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(ProfileButtonStyle.iconNameSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier.size(ProfileButtonStyle.iconSize),
                painter = painterResource(R.drawable.ic_user),
                contentDescription = null,
                tint = ProfileButtonStyle.iconColor
            )

            Text(
                text = employeeName,
                style = ProfileButtonStyle.textStyle,
                color = ProfileButtonStyle.fontColor,
                maxLines = 1
            )
        }


        Icon(
            modifier = Modifier
                .size(ProfileButtonStyle.iconSize)
                .rotate(if (expanded) 180f else 0f),
            painter = painterResource(R.drawable.ic_down_small_fill),
            contentDescription = null,
            tint = ProfileButtonStyle.iconColor
        )
    }
}