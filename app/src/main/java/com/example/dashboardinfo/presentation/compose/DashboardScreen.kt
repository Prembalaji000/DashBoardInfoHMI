package com.example.dashboardinfo.presentation.compose

import com.example.dashboardinfo.domin.CarConnectionState
import com.example.dashboardinfo.presentation.MyUiState
import android.car.VehicleGear
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dashboardinfo.domin.VehicleReading
import kotlin.math.abs

@Composable
fun DashboardScreen(
    state: MyUiState,
    onRefresh: () -> Unit,
    onReconnect: () -> Unit
) {
    val connected = state.connectionState == CarConnectionState.Connected
    val data = state.data
    val batteryLevel = data.batteryLevelWh.valueOrNull()
    val batteryCapacity = data.batteryCapacityWh.valueOrNull()
    val batteryPercent =
        if (
            connected &&
            batteryLevel != null &&
            batteryCapacity != null &&
            batteryCapacity > 0f &&
            batteryLevel in 0f..batteryCapacity
        ) {
            batteryLevel / batteryCapacity * 100f
        } else {
            null
        }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "SMART DRIVE",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = if (connected) {
                "Vehicle connected • Snapshot"
            } else {
                "Vehicle service unavailable"
            },
            color = if (connected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.error
            }
        )

        if (state.isLoading == true) {
            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val wideScreen = maxWidth >= 600.dp
            val speedContent: @Composable (Modifier) -> Unit = { modifier ->
                VehicleMetricCard(
                    title = "Vehicle speed",
                    value = data.speedMs.displayValue(
                        connected
                    ) {
                        "%.0f".format(abs(it) * 3.6f)
                    },
                    unit = "km/h",
                    modifier = modifier
                )
            }

            val rpmContent: @Composable (Modifier) -> Unit = { modifier ->
                VehicleMetricCard(
                    title = "Engine RPM",
                    value = data.engineRpm.displayValue(
                        connected
                    ) {
                        "%.0f".format(it)
                    },
                    unit = "RPM",
                    modifier = modifier
                )
            }

            if (wideScreen) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    speedContent(Modifier.weight(1f))

                    rpmContent(Modifier.weight(1f))
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    speedContent(Modifier.fillMaxWidth())

                    rpmContent(Modifier.fillMaxWidth())
                }
            }
        }

        VehicleMetricCard(
            title = "Selected gear",
            value = data.gear.displayValue(
                connected
            ) {
                gearLabel(it)
            },
            unit = ""
        )

        VehicleMetricCard(
            title = "Fuel level",
            value = data.fuelLevelMl.displayValue(
                connected
            ) {
                "%.1f".format(it / 1000f)
            },
            unit = "L"
        )

        VehicleMetricCard(
            title = "Estimated EV battery",
            value = batteryPercent?.let {
                "%.0f".format(it)
            } ?: "--",

            unit = "%"
        )

        VehicleMetricCard(
            title = "Remaining range",
            value = data.rangeMeters.displayValue(
                connected
            ) {
                "%.1f".format(it / 1000f)
            },

            unit = "km"
        )

        state.errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp),
                enabled = connected && state.isLoading == false,
                onClick = onRefresh
            ) {
                Text("Refresh")
            }
            OutlinedButton(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 64.dp),
                enabled = state.connectionState != CarConnectionState.Connecting,
                onClick = onReconnect
            ) {
                Text("Reconnect")
            }
        }
    }
}

@Composable
fun VehicleMetricCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = value,
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            if (unit.isNotEmpty()) {
                Text(
                    text = unit,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

private fun <T> VehicleReading<T>.valueOrNull(): T? {
    return when (this) {
        is VehicleReading.Available -> value
        else -> null
    }
}

private fun <T> VehicleReading<T>.displayValue(
    connected: Boolean,
    formatter: (T) -> String
): String {
    if (!connected) return "--"
    return when (this) {
        is VehicleReading.Available -> formatter(value)
        VehicleReading.PermissionDenied -> "Denied"
        VehicleReading.UnsupportedOrInaccessible -> "N/A"
        VehicleReading.Unavailable -> "--"
        VehicleReading.NotLoaded -> "--"
        is VehicleReading.Error -> "Error"
    }
}

private fun gearLabel(gear: Int): String {
    return when (gear) {
        VehicleGear.GEAR_PARK -> "P"
        VehicleGear.GEAR_REVERSE -> "R"
        VehicleGear.GEAR_NEUTRAL -> "N"
        VehicleGear.GEAR_DRIVE -> "D"
        VehicleGear.GEAR_FIRST -> "1"
        VehicleGear.GEAR_SECOND -> "2"
        VehicleGear.GEAR_THIRD -> "3"
        VehicleGear.GEAR_FOURTH -> "4"
        VehicleGear.GEAR_FIFTH -> "5"
        VehicleGear.GEAR_SIXTH -> "6"
        VehicleGear.GEAR_SEVENTH -> "7"
        VehicleGear.GEAR_EIGHTH -> "8"
        VehicleGear.GEAR_NINTH -> "9"
        else -> "--"
    }
}