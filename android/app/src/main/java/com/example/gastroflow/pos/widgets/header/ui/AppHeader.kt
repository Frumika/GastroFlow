package com.example.gastroflow.pos.widgets.header.ui

import android.util.Log
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

    val tabs = listOf(
        "Заказы",
        "История",
        "Зал",
        "Смена",
    )


    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color.Red,
            )
            .padding(
                horizontal = 24.dp,
                vertical = 15.dp
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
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
            employeeName = "Анна Котова",
            roleName = "Кассир",
            shiftStartTime = "09:00",
            onAction = { action -> Log.d("AppHeader", action.name) })
    }
}