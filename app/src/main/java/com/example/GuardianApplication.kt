package com.example

import android.app.Application
import com.example.data.local.GuardianDatabase
import com.example.data.repository.SecurityRepository
import com.example.hardware.IntruderCameraManager
import com.example.hardware.LocationTrackerManager
import com.example.hardware.SirenAlarmEngine

class GuardianApplication : Application() {

    lateinit var database: GuardianDatabase
        private set

    lateinit var securityRepository: SecurityRepository
        private set

    lateinit var sirenAlarmEngine: SirenAlarmEngine
        private set

    lateinit var intruderCameraManager: IntruderCameraManager
        private set

    lateinit var locationTrackerManager: LocationTrackerManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = GuardianDatabase.getDatabase(this)
        securityRepository = SecurityRepository(
            context = this,
            securityEventDao = database.securityEventDao(),
            evidenceDao = database.evidenceDao()
        )
        sirenAlarmEngine = SirenAlarmEngine(this)
        intruderCameraManager = IntruderCameraManager(this)
        locationTrackerManager = LocationTrackerManager(this)
    }

    override fun onTerminate() {
        intruderCameraManager.shutdown()
        sirenAlarmEngine.stopSiren()
        super.onTerminate()
    }
}
