package com.example.gastroflow.pos.pages.order.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.Theme

@Composable
internal fun Segments(labels: List<String>, index: Int, methods: Boolean = false, select: (Int) -> Unit) {
    val c = Theme.color
    val shape = RoundedCornerShape(12.dp)
    val background = if (methods) Modifier else Modifier.background(c.graphicQuadruple, shape).padding(4.dp)
    Row(background.fillMaxWidth().height(if (methods) 54.dp else 44.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        labels.forEachIndexed { i, label ->
            val active = i == index
            val bg = if (!active) c.graphicQuadruple else if (methods) c.graphicSecondary else c.selectionBackground
            val fg = if (!active) c.fontDisabled else if (methods) c.fontSecondary else c.fontPrimary
            Box(Modifier.weight(1f).fillMaxHeight().background(bg, shape)
                .selectable(active, interactionSource = null, indication = null, role = Role.Tab) { select(i) },
                contentAlignment = Alignment.Center) {
                Text(if (methods && active) "✓  $label" else label, color = fg, style = Theme.typography.labelSmall)
            }
        }
    }
}
