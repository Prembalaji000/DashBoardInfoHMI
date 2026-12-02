package com.example.dashboardinfo.domin

data class VehicleDashboardData(
    val speedMs: VehicleReading<Float> = VehicleReading.NotLoaded,
    val engineRpm: VehicleReading<Float> = VehicleReading.NotLoaded,
    val gear: VehicleReading<Int> = VehicleReading.NotLoaded,
    val fuelLevelMl: VehicleReading<Float> = VehicleReading.NotLoaded,
    val batteryLevelWh: VehicleReading<Float> = VehicleReading.NotLoaded,
    val batteryCapacityWh: VehicleReading<Float> = VehicleReading.NotLoaded,
    val rangeMeters: VehicleReading<Float> = VehicleReading.NotLoaded
)