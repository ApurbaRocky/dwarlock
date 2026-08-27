package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GuardianDatabase
import com.example.data.model.MotionSensitivity
import com.example.data.model.SirenConfig
import com.example.data.model.ThreatLevel
import com.example.data.repository.SecurityRepository
import com.example.security.CryptoManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: GuardianDatabase
    private lateinit var repository: SecurityRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, GuardianDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = SecurityRepository(
            context = context,
            securityEventDao = database.securityEventDao(),
            evidenceDao = database.evidenceDao()
        )
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `verify app name resource matches GuardianLock`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("GuardianLock", appName)
    }

    @Test
    fun `verify PBKDF2 PIN hashing and verification`() {
        val pin = "9876"
        val salt = CryptoManager.generateSalt()
        val hash = CryptoManager.hashPin(pin, salt)

        // Correct PIN
        assertTrue(CryptoManager.verifyPin(pin, hash, salt))

        // Incorrect PIN
        assertFalse(CryptoManager.verifyPin("1234", hash, salt))
    }

    @Test
    fun `verify AES-GCM data encryption and decryption`() {
        val plainText = "Confidential Forensic Telemetry: GPS 37.7749, -122.4194"
        val encryptedBytes = CryptoManager.encryptData(plainText.toByteArray(Charsets.UTF_8))
        val decryptedBytes = CryptoManager.decryptData(encryptedBytes)
        val decryptedText = String(decryptedBytes, Charsets.UTF_8)

        assertEquals(plainText, decryptedText)
    }

    @Test
    fun `verify SecurityRepository logging and threat count`() = runBlocking {
        repository.logEvent(
            eventType = "THEFT_MOTION",
            threatLevel = ThreatLevel.CRITICAL,
            title = "Unauthorized Motion Detected",
            details = "Accelerometer spike detected.",
            actionTaken = "Sounded Siren"
        )

        val events = repository.allEvents.first()
        assertEquals(1, events.size)
        assertEquals("THEFT_MOTION", events[0].eventType)
        assertEquals(ThreatLevel.CRITICAL.name, events[0].threatLevel)

        val activeThreats = repository.activeThreatCount.first()
        assertEquals(1, activeThreats)

        // Resolve threats
        repository.resolveAllEvents()
        val resolvedThreats = repository.activeThreatCount.first()
        assertEquals(0, resolvedThreats)
    }

    @Test
    fun `verify MotionSensitivity and SirenConfig updates`() {
        repository.updateMotionSensitivity(MotionSensitivity.HIGH)
        assertEquals(MotionSensitivity.HIGH, repository.securityProfile.value.motionSensitivity)

        val newConfig = SirenConfig(durationSeconds = 60, isFlashlightStrobeEnabled = true, isVibrationEnabled = true)
        repository.updateSirenConfig(newConfig)
        assertEquals(60, repository.securityProfile.value.sirenConfig.durationSeconds)
        assertTrue(repository.securityProfile.value.sirenConfig.isFlashlightStrobeEnabled)
    }
}
