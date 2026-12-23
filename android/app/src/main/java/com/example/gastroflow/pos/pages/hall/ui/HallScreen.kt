package com.example.gastroflow.pos.pages.hall.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.ComponentSize
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.shared.ui.button.ButtonType

@Composable
internal fun HallScreen(
    tables: List<Int>,
    selectedTable: Int?,
    loading: Boolean,
    error: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val colors = Theme.color
    Column(Modifier.fillMaxSize().background(colors.backgroundSecondary).padding(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(end = 12.dp)) {
                Text("Схема зала", style = Theme.typography.labelLarge, color = colors.fontTertiary)
                Text(
                    if (selectedTable == null) "Выберите стол для нового заказа"
                    else "Сейчас стол № $selectedTable. Выберите другой стол",
                    style = Theme.typography.labelSmall, color = colors.fontDisabled,
                )
            }
            AppButton(
                text = if (selectedTable == null) "К заказам" else "К заказу",
                onClick = onBack, type = ButtonType.Secondary, size = ComponentSize.Small,
            )
        }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                error != null -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error, style = Theme.typography.labelMedium, color = colors.fontAccent)
                    AppButton("Загрузить заново", onRetry)
                }
                loading -> CircularProgressIndicator(color = colors.graphicPrimary)
                tables.isEmpty() -> Text("Нет доступных столов", color = colors.fontDisabled)
                else -> FloorPlan(tables, selectedTable, onSelect)
            }
        }
    }
}

@Composable
private fun FloorPlan(tables: List<Int>, selectedTable: Int?, onSelect: (Int) -> Unit) {
    val colors = Theme.color
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val columns = if (maxWidth >= 560.dp) 5 else 2
        val rows = tables.chunked(columns)
        val cell = minOf((maxWidth - 24.dp) / columns, (maxHeight - 60.dp) / rows.size)
            .coerceIn(100.dp, 210.dp)
        val planHeight = maxOf(maxHeight, cell * rows.size + 60.dp)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(
                Modifier.fillMaxWidth().height(planHeight)
                    .background(colors.backgroundPrimary, RoundedCornerShape(20.dp))
                    .border(3.dp, colors.graphicDisabled, RoundedCornerShape(20.dp)),
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 26.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    repeat(columns) {
                        Spacer(Modifier.width(cell * .52f).height(5.dp).background(colors.graphicSecondaryActive, CircleShape))
                    }
                }
                Column(
                    Modifier.fillMaxSize().padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.SpaceEvenly,
                ) {
                    rows.forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            row.forEach { number ->
                                TableSeat(number, number == selectedTable, Modifier.size(cell)) { onSelect(number) }
                            }
                        }
                    }
                }
                Text("Вход", Modifier.align(Alignment.BottomCenter).background(colors.backgroundPrimary)
                    .padding(horizontal = 28.dp, vertical = 4.dp),
                    style = Theme.typography.labelSmall, color = colors.fontDisabled)
            }
        }
    }
}

@Composable
private fun TableSeat(number: Int, current: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val colors = Theme.color
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val round = number % 2 == 1
    val large = number == 3 || number == 6 || number == 10
    val seats = if (large && round) 6 else 4
    val shape = if (round) CircleShape else RoundedCornerShape(14.dp)
    val fill = when {
        current -> colors.selectionBackground
        pressed -> colors.graphicSecondaryActive
        else -> colors.graphicSecondary
    }
    Box(
        modifier.semantics {
            contentDescription = "Стол $number"
            selected = current
        }.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.fillMaxSize(if (large) .66f else .51f)
                .drawBehind {
                    val side = size.width
                    val seat = Size(side * .32f, side * .11f)
                    val chairColor = if (current) colors.graphicPrimary else colors.graphicSecondaryActive
                    repeat(seats) { i ->
                        rotate(i * 360f / seats) {
                            drawRoundRect(chairColor, Offset((side - seat.width) / 2, -side * .16f),
                                seat, CornerRadius(seat.height / 2))
                        }
                    }
                }
                .background(fill, shape)
                .border(1.dp, colors.graphicPrimary.copy(alpha = .35f), shape),
            contentAlignment = Alignment.Center,
        ) {
            Text(number.toString(), style = Theme.typography.labelLarge.copy(fontSize = 23.sp, fontWeight = FontWeight.Bold),
                color = if (current) colors.fontPrimary else colors.fontTertiary)
        }
    }
}
