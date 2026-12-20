package com.example.gastroflow.pos.widgets.header.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    employeeName: String,
    roleName: String,
    shiftStartTime: String,
    onProfileAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(32.dp),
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
            employeeName = employeeName,
            roleName = roleName,
            shiftStartTime = shiftStartTime,
            onAction = onProfileAction,
        )
    }
}
