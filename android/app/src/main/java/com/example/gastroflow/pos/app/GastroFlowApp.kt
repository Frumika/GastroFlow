package com.example.gastroflow.pos.app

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
import com.example.gastroflow.pos.widgets.header.ui.AppHeader
import com.example.gastroflow.pos.widgets.header.ui.logo.Logo
import com.example.gastroflow.pos.widgets.header.ui.profile.profilebutton.ProfileButton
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
    AppHeader(modifier = modifier)
}