package com.example.gastroflow.pos.pages.order.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gastroflow.pos.entities.order.model.Order
import com.example.gastroflow.pos.shared.format.money
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.button.AppButton

@Composable
internal fun PaymentPlaceholder(order: Order, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val colors = Theme.color
    Box(Modifier.fillMaxSize().background(colors.backgroundSecondary).padding(24.dp),
        contentAlignment = Alignment.Center) {
        Column(Modifier.width(440.dp).background(colors.backgroundPrimary, RoundedCornerShape(20.dp))
            .verticalScroll(rememberScrollState()).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Text("Оплата заказа № ${order.number}", style = Theme.typography.labelLarge,
                color = colors.fontTertiary)
            Text("К оплате · ${order.balance?.money() ?: "—"}",
                style = Theme.typography.labelLarge.copy(fontSize = 28.sp), color = colors.fontTertiary)
            Text("Приём оплаты пока недоступен", style = Theme.typography.labelSmall,
                color = colors.fontDisabled)
            AppButton("Назад", onBack, Modifier.fillMaxWidth())
        }
    }
}
