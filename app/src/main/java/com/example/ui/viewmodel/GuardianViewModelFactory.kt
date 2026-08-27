package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.GuardianApplication

class GuardianViewModelFactory(private val application: GuardianApplication) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(GuardianViewModel::class.java)) {
            return GuardianViewModel(
                repository = application.securityRepository,
                sirenAlarmEngine = application.sirenAlarmEngine,
                intruderCameraManager = application.intruderCameraManager,
                locationTrackerManager = application.locationTrackerManager
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
