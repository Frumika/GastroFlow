package com.example.gastroflow.pos.app.ui.appcontent

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.app.ui.AppSection
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.pages.history.ui.HistoryRoute
import com.example.gastroflow.pos.pages.order.model.OrderViewModel
import com.example.gastroflow.pos.pages.order.ui.OrderRoute
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifier
import com.example.gastroflow.pos.shared.ui.notifier.AppNotifierHost
import com.example.gastroflow.pos.widgets.header.ui.AppHeader
import com.example.gastroflow.pos.widgets.header.ui.profile.ProfileAction


@Composable
fun AppContent(
    employee: Employee,
    orderViewModel: OrderViewModel,
    historyViewModel: HistoryViewModel,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onExitShift: (Boolean) -> Unit,
) {
    val notifier = remember { AppNotifier() }
    var section by rememberSaveable { mutableStateOf(AppSection.Orders) }
    Scaffold(
        containerColor = AppContentStyle.backgroundColor,
        topBar = {
            AppHeader(
                section = section,
                onSelect = {
                    orderViewModel.resetSessionUi()
                    historyViewModel.reset()
                    section = it
                },
                employee = employee,
                darkTheme = darkTheme,
                onToggleTheme = onToggleTheme,
                onProfileAction = { action ->
                    if (action == ProfileAction.ExitShift) onExitShift(true)
                    else if (action == ProfileAction.SwitchEmployee) onExitShift(false)
                    else notifier.show("Действия профиля пока недоступны")
                },
                modifier = Modifier.windowInsetsPadding(
                    WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                ),
            )
        },
    ) { padding ->
        AppNotifierHost(
            modifier = Modifier
                .padding(padding)
                .consumeWindowInsets(padding),
            notifier = notifier,
        ) {
            when (section) {
                AppSection.Orders -> OrderRoute(orderViewModel, employee.fullName)
                AppSection.History -> HistoryRoute(historyViewModel)
                AppSection.Hall -> Text(
                    "Раздел «${section.title}» в разработке",
                    style = AppContentStyle.textStyle,
                    color = AppContentStyle.textColor,
                )
            }
        }
    }
}