package com.example.dashboardinfo.presentation.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.dashboardinfo.presentation.DashboardViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardScreenRouter(
    viewModel: DashboardViewModel = koinViewModel()
){
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DashboardScreen(
        state = uiState,
        onReconnect = { viewModel.reconnect() },
        onRefresh = { viewModel.refresh() }
    )
}