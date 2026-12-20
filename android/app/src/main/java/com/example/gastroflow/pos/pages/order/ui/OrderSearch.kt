package com.example.gastroflow.pos.pages.order.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.shared.theme.Theme

@Composable
internal fun OrderSearch(value: String, onChange: (String) -> Unit, modifier: Modifier,
    placeholder: String = "Например, капучино", description: String = "Поиск по названию",
) {
    val colors = Theme.color
    val requester = remember { FocusRequester() }
    val textStyle = Theme.typography.labelSmall.copy(fontWeight = FontWeight.Normal)
    var focused by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(12.dp)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        cursorBrush = SolidColor(colors.graphicPrimary),
        textStyle = textStyle.copy(color = colors.fontTertiary),
        modifier = modifier.semantics { contentDescription = description }
            .focusRequester(requester)
            .onFocusChanged { focused = it.isFocused }
            .heightIn(min = 52.dp).background(colors.backgroundPrimary, shape)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) colors.graphicPrimary else colors.fontDisabled.copy(alpha = 0.55f),
                shape = shape,
            )
            .padding(start = 14.dp),
    ) { input ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(painterResource(R.drawable.ic_search), contentDescription = null, tint = colors.iconPrimary)
            Spacer(Modifier.width(12.dp))
            Box(Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(placeholder, color = colors.fontDisabled, style = textStyle)
                }
                input()
            }
            if (value.isNotEmpty()) {
                Box(
                    Modifier.size(48.dp).clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        onChange("")
                        requester.requestFocus()
                    },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_clear), contentDescription = "Очистить поиск",
                        tint = colors.fontDisabled)
                }
            }
        }
    }
}
