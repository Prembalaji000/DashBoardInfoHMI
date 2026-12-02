package com.example.dashboardinfo.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dashboardinfo.data.CarServiceConnection
import com.example.dashboardinfo.data.VehicleDashboardRepository
import com.example.dashboardinfo.domin.CarConnectionState
import com.example.dashboardinfo.domin.VehicleDashboardData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class DashboardViewModel(
    application: Application,
    private val connection: CarServiceConnection,
    private val repository: VehicleDashboardRepository
): AndroidViewModel(application){

    private val viewModelState = MutableStateFlow(
        MyViewModelState(
            isLoading = false
        )
    )

    val uiState = viewModelState
        .map { it.uiState() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, viewModelState.value.uiState())


    private val refreshTrigger = MutableStateFlow(0L)

    init {
        observeConnection()
        observeDashboard()
        connection.connect()
    }

    private fun observeConnection() {
        println("testing 2")
        viewModelScope.launch {
            connection.connectionState.collect { state ->
                viewModelState.update {
                    it.copy(
                        connectionState = state
                    )
                }
            }
        }
    }

    private fun observeDashboard() {
        println("testing 1")
        viewModelScope.launch {
            combine(
                connection.propertyManager,
                refreshTrigger
            ) { manager, _ ->
                manager to refreshTrigger.value
            }.collectLatest { (manager, _) ->
                if (manager == null) {
                    viewModelState.update {
                        it.copy(
                            data = VehicleDashboardData(),
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                    return@collectLatest
                }
                viewModelState.update {
                    it.copy(
                        data = VehicleDashboardData(),
                        isLoading = true,
                        errorMessage = null
                    )
                }
                try {
                    val data = repository.readDashboard(manager)
                    println("testing : $data")
                    viewModelState.update {
                        it.copy(
                            data = data,
                            isLoading = false
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    viewModelState.update {
                        it.copy(
                            isLoading = false,
                            data = VehicleDashboardData(),
                            errorMessage = e.message ?: "Dashboard read failed"
                        )
                    }
                }
            }
        }
    }

    fun refresh() {
        refreshTrigger.update { it + 1 }
    }

    fun reconnect() {
        connection.disconnect()
        connection.connect()
    }

    override fun onCleared() {
        connection.disconnect()
        super.onCleared()
    }
}

data class MyViewModelState(
    val isLoading: Boolean? = false,
    val connectionState: CarConnectionState = CarConnectionState.Disconnected,
    val data: VehicleDashboardData = VehicleDashboardData(),
    val errorMessage: String? = null
){
    fun uiState() = MyUiState(
        isLoading = isLoading,
        connectionState = connectionState,
        data = data,
        errorMessage = errorMessage
    )
}

data class MyUiState(
    val isLoading: Boolean?,
    val connectionState: CarConnectionState,
    val data: VehicleDashboardData,
    val errorMessage: String?
)