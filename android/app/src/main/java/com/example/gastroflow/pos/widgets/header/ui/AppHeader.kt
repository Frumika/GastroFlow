package com.example.gastroflow.pos.widgets.header.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.widgets.header.ui.logo.Logo
import com.example.gastroflow.pos.widgets.header.ui.profile.Profile
import com.example.gastroflow.pos.widgets.header.ui.profile.ProfileAction
import com.example.gastroflow.pos.widgets.header.ui.tabgroup.TabGroup
import com.example.gastroflow.pos.widgets.header.ui.tabitem.TabItem

enum class AppSection(val title: String) {
    Orders("Заказы"), History("История"), Hall("Зал"), Shift("Смена")
}

@Composable
fun AppHeader(
    section: AppSection,
    onSelect: (AppSection) -> Unit,
    employee: Employee,
    onProfileAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .background(AppHeaderStyle.backgroundColor)
            .padding(AppHeaderStyle.contentPadding),
        horizontalArrangement = Arrangement.spacedBy(AppHeaderStyle.profileSpacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(AppHeaderStyle.logoTabSpacing),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Logo(onClick = { onSelect(AppSection.Orders) })
            TabGroup {
                AppSection.entries.forEach { tab ->
                    TabItem(
                        text = tab.title,
                        selected = section == tab,
                        onClick = { onSelect(tab) },
                    )
                }
            }
        }
        Profile(
            employee = employee,
            onAction = onProfileAction,
        )
    }
}
