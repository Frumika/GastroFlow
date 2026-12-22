package com.example.gastroflow.pos.pages.history.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.pages.history.model.HistoryViewModel
import com.example.gastroflow.pos.pages.history.ui.details.HistoryOrderDetailsScreen
import com.example.gastroflow.pos.pages.history.ui.list.HistoryScreen
import com.example.gastroflow.pos.shared.theme.Theme
import com.example.gastroflow.pos.shared.ui.button.AppButton
import com.example.gastroflow.pos.widgets.orderlist.ui.rememberOrderListState

@Composable
internal fun HistoryRoute(viewModel: HistoryViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    if (state.failed) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically)) {
            Text("Не удалось загрузить историю", color = Theme.color.fontAccent, style = Theme.typography.labelMedium)
            AppButton("Загрузить заново", viewModel::reset)
        }
        return
    }

    val list = rememberOrderListState(history = true, load = viewModel::list)
    val employees by viewModel.employees.collectAsStateWithLifecycle(emptyList())
    val savedList = rememberSaveableStateHolder()
    val detail = state.details?.let { number ->
        key(number) {
            val source = remember { viewModel.observeDetails(number) }
            source.collectAsStateWithLifecycle(list.window?.rows?.find { it.number == number }).value
        }
    }
    BackHandler(enabled = state.details != null, onBack = viewModel::reset)
    if (detail != null && detail.status.historical) {
        HistoryOrderDetailsScreen(detail, viewModel::reset)
    } else {
        savedList.SaveableStateProvider("history") {
            HistoryScreen(list, employees, viewModel::showDetails)
        }
    }
}
