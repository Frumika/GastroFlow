package com.example.gastroflow.pos.widgets.header.ui

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.gastroflow.pos.entities.employee.model.Employee
import com.example.gastroflow.pos.widgets.header.ui.logo.Logo
import com.example.gastroflow.pos.widgets.header.ui.profile.Profile
import com.example.gastroflow.pos.widgets.header.ui.tabgroup.TabGroup
import com.example.gastroflow.pos.widgets.header.ui.tabitem.TabItem


@Composable
fun AppHeader(
    modifier: Modifier = Modifier
) {

    var selectedIndex by remember {
        mutableIntStateOf(0)
    }

    val tabs = listOf("Заказы", "История", "Зал", "Смена")

    val employee = Employee(
        name = "Анна",
        surname = "Котова",
        role = "Кассир",
        shiftStartTime = "09:00"
    )


    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AppHeaderStyle.backgroundColor)
            .padding(AppHeaderStyle.contentPadding),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {

            Row(
                horizontalArrangement = Arrangement.spacedBy(AppHeaderStyle.logoTabSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Logo()

                TabGroup {
                    tabs.forEachIndexed { index, title ->
                        TabItem(
                            text = title,
                            selected = selectedIndex == index,
                            onClick = { selectedIndex = index })
                    }
                }
            }

            Profile(
                employee = employee,
                onAction = { action -> Log.d("AppHeader", action.name) })
        }

}