package com.example.dashboardinfo.data

import android.car.VehiclePropertyIds
import android.car.hardware.CarPropertyValue
import android.car.hardware.property.CarPropertyManager
import android.car.hardware.property.PropertyNotAvailableException
import android.car.hardware.property.PropertyNotAvailableAndRetryException
import com.example.dashboardinfo.domin.VehicleDashboardData
import com.example.dashboardinfo.domin.VehicleReading
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

class VehicleDashboardRepository {

    suspend fun readDashboard(
        manager: CarPropertyManager
    ): VehicleDashboardData = withContext(Dispatchers.IO) {
        VehicleDashboardData(
            speedMs = readFloat(
                manager,
                VehiclePropertyIds.PERF_VEHICLE_SPEED
            ),
            engineRpm = readFloat(
                manager,
                VehiclePropertyIds.ENGINE_RPM
            ),
            gear = readProperty(
                manager,
                Int::class.javaObjectType,
                VehiclePropertyIds.GEAR_SELECTION
            ),
            fuelLevelMl = readFloat(
                manager,
                VehiclePropertyIds.FUEL_LEVEL
            ),
            batteryLevelWh = readFloat(
                manager,
                VehiclePropertyIds.EV_BATTERY_LEVEL
            ),
            batteryCapacityWh = readFloat(
                manager,
                VehiclePropertyIds.INFO_EV_BATTERY_CAPACITY
            ),
            rangeMeters = readFloat(
                manager,
                VehiclePropertyIds.RANGE_REMAINING
            )
        )
    }

    private suspend fun readFloat(
        manager: CarPropertyManager,
        propertyId: Int
    ): VehicleReading<Float> {
        return readProperty(
            manager,
            Float::class.javaObjectType,
            propertyId
        )
    }

    private suspend fun <T> readProperty(
        manager: CarPropertyManager,
        type: Class<T>,
        propertyId: Int,
        areaId: Int = 0
    ): VehicleReading<T> {
        coroutineContext.ensureActive()
        return try {
            val config = manager.getCarPropertyConfig(
                propertyId
            )
            if (config == null) {
                return VehicleReading.UnsupportedOrInaccessible
            }

            if (areaId !in config.areaIds) {
                return VehicleReading.UnsupportedOrInaccessible
            }

            val property = manager.getProperty(
                type,
                propertyId,
                areaId
            )
            when (property?.status) {
                CarPropertyValue.STATUS_AVAILABLE -> {
                    val value = property.value
                    if (value != null) {
                        VehicleReading.Available(
                            value = value,
                            timestampNanos = property.timestamp
                        )
                    } else {
                        VehicleReading.Unavailable
                    }
                }

                CarPropertyValue.STATUS_ERROR -> {
                    VehicleReading.Error(
                        "Vehicle property error"
                    )
                }

                else -> {
                    VehicleReading.Unavailable
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: SecurityException) {
            VehicleReading.PermissionDenied
        } catch (e: PropertyNotAvailableAndRetryException) {
            VehicleReading.Unavailable
        } catch (e: PropertyNotAvailableException) {
            VehicleReading.Unavailable
        } catch (e: IllegalArgumentException) {
            VehicleReading.Error(
                e.message ?: "Invalid property request"
            )
        } catch (e: Exception) {
            VehicleReading.Error(
                e.message ?: "Property read failed"
            )
        }
    }
}