package com.example.gastroflow.pos.app

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.OrderRoute
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import com.example.gastroflow.pos.shared.ui.notifier.LocalNotifier
import com.example.gastroflow.pos.widgets.header.ui.AppHeader
import com.example.gastroflow.pos.widgets.header.ui.AppSection

private val testEmployee = Employee(
    name = "Анна",
    surname = "Котова",
    role = "Кассир",
    shiftStartTime = "09:00",
)

@Composable
fun GastroFlowApp(orderViewModel: OrderViewModel) {
    AppTheme {
        AppNotifierHost { AppContent(orderViewModel) }
    }
}

@Composable
private fun AppContent(orderViewModel: OrderViewModel) {
    val notifier = LocalNotifier.current
    var section by rememberSaveable { mutableStateOf(AppSection.Orders) }
    Scaffold(
        containerColor = Theme.color.backgroundPrimary,
        topBar = {
            AppHeader(
                section = section,
                onSelect = { section = it },
                employee = testEmployee,
                onProfileAction = { notifier.show("Действия профиля пока недоступны") },
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                ),
            )
        },
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding),
            contentAlignment = Alignment.Center,
        ) {
            if (section == AppSection.Orders) {
                OrderRoute(orderViewModel)
            } else {
                Text(
                    "Раздел «${section.title}» в разработке",
                    style = Theme.typography.labelLarge,
                    color = Theme.color.fontTertiary,
                )
            }
        }
    }
}
