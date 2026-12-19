package com.example.gastroflow.pos.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gastroflow.pos.shared.theme.AppTheme
import com.example.gastroflow.pos.shared.theme.color.White100
import com.example.gastroflow.pos.widgets.header.ui.logo.Logo
import com.example.gastroflow.pos.widgets.header.ui.profile.ProfileButton
import com.example.gastroflow.pos.widgets.header.ui.tabgroup.TabGroup
import com.example.gastroflow.pos.widgets.header.ui.tabitem.TabItem


@Composable
fun GastroFlowApp() {
    AppTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = White100,
        ) { innerPadding ->
            Demo(Modifier.padding(innerPadding))
        }
    }
}


@Composable
fun Demo(modifier: Modifier = Modifier) {
    var selectedIndex by remember {
        mutableIntStateOf(0)
    }

    var expanded by remember {
        mutableIntStateOf(0)
    }

    val tabs = listOf(
        "Заказы",
        "История",
        "Смена",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(0.dp, 24.dp),
        horizontalArrangement = Arrangement.spacedBy(32.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Logo()

        TabGroup {
            tabs.forEachIndexed { index, title ->
                TabItem(
                    text = title,
                    selected = selectedIndex == index,
                    onClick = {
                        selectedIndex = index
                    },
                )
            }
        }

        ProfileButton(
            employeeName = "Анна Котова",
            expanded = (expanded == 1),
            onClick = { expanded = (expanded * -1) + 1 }
        )
    }
}