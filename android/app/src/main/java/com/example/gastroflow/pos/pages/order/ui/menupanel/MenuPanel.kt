package com.example.gastroflow.pos.pages.order.ui.menupanel

import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.gastroflow.pos.R
import com.example.gastroflow.pos.entities.menu.model.Dish
import com.example.gastroflow.pos.pages.order.model.OrderAction
import com.example.gastroflow.pos.pages.order.model.OrderUiState
import com.example.gastroflow.pos.pages.order.ui.Choice
import com.example.gastroflow.pos.pages.order.ui.OrderDropdown
import com.example.gastroflow.pos.pages.order.ui.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier

@Composable
internal fun MenuPanel(state: OrderUiState, onAction: (OrderAction) -> Unit, modifier: Modifier) {
    val colors = Theme.color
    val notifier = LocalNotifier.current
    val grid = rememberLazyGridState()
    LaunchedEffect(state.category, state.search) { grid.scrollToItem(0) }
    Column(
        modifier.fillMaxHeight().background(colors.backgroundSecondary)
            .padding(horizontal = 24.dp).padding(top = 12.dp).imePadding(),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Меню", Modifier.weight(1f), color = colors.fontTertiary,
                style = Theme.typography.labelLarge.copy(fontSize = 26.sp))
            Search(state.search, { onAction(OrderAction.Search(it)) },
                Modifier.fillMaxWidth(0.68f).wrapContentWidth(Alignment.End).width(400.dp))
        }
        Spacer(Modifier.height(14.dp))
        Categories(state, onAction)
        Spacer(Modifier.height(18.dp))
        if (state.visibleDishes.isEmpty()) {
            Text("Ничего не найдено", style = Theme.typography.labelMedium, color = colors.fontDisabled)
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(210.dp),
            state = grid,
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(state.visibleDishes, key = { it.id }) { dish ->
                DishCard(dish, { onAction(OrderAction.Add(dish)) }, {
                    notifier.show("Редактирование блюда пока недоступно")
                })
            }
        }
    }
}

@Composable
private fun Search(value: String, onChange: (String) -> Unit, modifier: Modifier) {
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
        modifier = modifier.semantics { contentDescription = "Поиск по названию" }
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
                    Text("Например, капучино", color = colors.fontDisabled, style = textStyle)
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

@Composable
private fun Categories(state: OrderUiState, onAction: (OrderAction) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val categories = state.categories
        val slots = ((maxWidth + 10.dp) / 118.dp).toInt().coerceIn(2, 6) - 1
        val shown = categories.take(slots)
        val extra = categories.drop(slots)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            shown.forEach { title ->
                Choice(title, title == state.category,
                    { onAction(OrderAction.Category(title)) }, Modifier.weight(1f))
            }
            OrderDropdown(
                label = "Ещё",
                items = extra,
                selectedIndex = extra.indexOf(state.category),
                onSelect = { onAction(OrderAction.Category(extra[it], fromOverflow = true)) },
                modifier = Modifier.weight(1f),
                onWhite = false,
                minMenuWidth = 220.dp,
            )
        }
    }
}

@Composable
private fun DishCard(dish: Dish, onAdd: () -> Unit, onEdit: () -> Unit) {
    val colors = Theme.color
    Column(
        Modifier.clip(RoundedCornerShape(14.dp)).background(colors.backgroundPrimary)
            .clickable(onClickLabel = "Добавить в заказ", onClick = onAdd),
    ) {
        val photo = when (dish.id) {
            "burger" -> R.drawable.burger
            "fries" -> R.drawable.fries
            "cappuccino" -> R.drawable.cappuccino
            "wrap_chicken" -> R.drawable.wrap_chicken
            "caesar" -> R.drawable.caesar
            "lemonade" -> R.drawable.lemonade
            "croissant" -> R.drawable.croissant
            "cheesecake" -> R.drawable.cheesecake
            "iced_latte" -> R.drawable.iced_latte
            else -> null
        }
        if (photo != null) {
            Image(painterResource(photo), null, Modifier.fillMaxWidth().aspectRatio(248f / 110f),
                contentScale = ContentScale.Crop)
        }
        Row(
            Modifier.padding(start = 14.dp, end = 10.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(dish.name, color = colors.fontTertiary, style = Theme.typography.labelSmall)
                Text(dish.price.money(), color = colors.fontSecondary, style = Theme.typography.labelSmall)
            }
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(colors.graphicSecondary)
                    .semantics { contentDescription = "Настроить состав: ${dish.name}" }
                    .clickable(onClick = onEdit),
                contentAlignment = Alignment.Center,
            ) {
                MenuIcon(android.R.drawable.ic_menu_edit)
            }
        }
    }
}

@Composable
private fun MenuIcon(resource: Int) {
    val resources = LocalResources.current
    val image = remember(resources, LocalConfiguration.current, resource) {
        resources.getDrawable(resource, null).toBitmap().asImageBitmap()
    }
    Icon(image, contentDescription = null, modifier = Modifier.size(24.dp), tint = Theme.color.iconPrimary)
}
