package com.example.gastroflow.pos.pages.order.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.gastroflow.pos.pages.order.model.OrderViewModel

@Composable
fun OrderRoute(viewModel: OrderViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    OrderScreen(state, viewModel::handle)
}
