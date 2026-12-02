package com.example.dashboardinfo

import com.example.dashboardinfo.data.CarServiceConnection
import com.example.dashboardinfo.data.VehicleDashboardRepository
import com.example.dashboardinfo.presentation.DashboardViewModel
import org.koin.android.ext.koin.androidApplication
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single {
        VehicleDashboardRepository()
    }

    factory {
        CarServiceConnection(
            context = androidContext()
        )
    }

    viewModel {
        DashboardViewModel(
            application = androidApplication(),
            connection = get(),
            repository = get()
        )
    }
}