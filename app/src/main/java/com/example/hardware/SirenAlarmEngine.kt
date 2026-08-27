package com.example.hardware

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.data.model.SirenConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

class SirenAlarmEngine(private val context: Context) {

    private val tag = "SirenAlarmEngine"
    private var musicAudioTrack: AudioTrack? = null
    private var alarmAudioTrack: AudioTrack? = null
    private var systemRingtone: Ringtone? = null
    private var toneGeneratorMusic: ToneGenerator? = null
    private var toneGeneratorAlarm: ToneGenerator? = null

    private var isPlaying = false
    private var alarmJob: Job? = null
    private var toneGenJob: Job? = null
    private var flashJob: Job? = null
    private var vibrationJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    private val audioManager by lazy {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    private val vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    private val cameraManager by lazy {
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
    }

    fun isSirenActive(): Boolean = isPlaying

    /**
     * Maximizes volume across all system streams so the siren is immediately audible
     * in browser emulators (STREAM_MUSIC) and physical devices (STREAM_ALARM, STREAM_RING).
     */
    private fun maximizeSystemVolume() {
        try {
            audioManager?.let { am ->
                val streams = listOf(
                    AudioManager.STREAM_MUSIC,
                    AudioManager.STREAM_ALARM,
                    AudioManager.STREAM_RING,
                    AudioManager.STREAM_NOTIFICATION,
                    AudioManager.STREAM_SYSTEM
                )
                for (stream in streams) {
                    try {
                        val maxVol = am.getStreamMaxVolume(stream)
                        am.setStreamVolume(stream, maxVol, 0)
                    } catch (e: Exception) {
                        Log.w(tag, "Failed to maximize stream $stream: ${e.message}")
                    }
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Could not maximize system volume: ${e.message}")
        }
    }

    /**
     * Generates a 1-second pre-rendered, high-decibel two-tone siren waveform (square + sine + odd harmonics).
     * Two-tone European / Police Hi-Lo Siren (880 Hz to 1320 Hz) + harmonic boost for maximum penetration.
     */
    private fun generateSirenBuffer(sampleRate: Int, durationSec: Double = 1.2): ShortArray {
        val totalSamples = (sampleRate * durationSec).toInt()
        val buffer = ShortArray(totalSamples)

        val halfPeriodSamples = totalSamples / 2
        val freqLow = 880.0   // A5
        val freqHigh = 1320.0 // E6 (High piercing tone)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val isHighTone = (i < halfPeriodSamples)
            val baseFreq = if (isHighTone) freqHigh else freqLow

            // Fundamental Sine
            val s1 = sin(2.0 * PI * baseFreq * t)
            // 3rd Harmonic for edge & loudness
            val s3 = 0.5 * sin(2.0 * PI * (baseFreq * 3.0) * t)
            // Square wave component for aggressive acoustic bite
            val sq = if (sin(2.0 * PI * baseFreq * t) >= 0) 0.6 else -0.6

            val combined = (s1 + s3 + sq) / 1.8
            val sampleVal = (combined * 32700.0).toInt().coerceIn(-32767, 32767).toShort()
            buffer[i] = sampleVal
        }
        return buffer
    }

    /**
     * Starts multi-layered, ultra-loud siren immediately across all audio paths.
     */
    fun startSiren(config: SirenConfig = SirenConfig(), onDurationEnd: () -> Unit = {}) {
        if (isPlaying) return
        isPlaying = true

        // 1. Force maximum volume across all streams
        maximizeSystemVolume()

        // 2. Play System Ringtone / Alarm in background if available
        try {
            val ringtoneUri: Uri? = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            if (ringtoneUri != null) {
                systemRingtone = RingtoneManager.getRingtone(context, ringtoneUri)
                systemRingtone?.let { r ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        r.isLooping = true
                    }
                    r.play()
                }
            }
        } catch (e: Exception) {
            Log.w(tag, "Ringtone start fallback: ${e.message}")
        }

        // 3. Synthesized AudioTracks on STREAM_MUSIC (browser emulator compatible) and STREAM_ALARM
        alarmJob = scope.launch {
            try {
                val sampleRate = 44100
                val sirenPcm = generateSirenBuffer(sampleRate, 1.2)

                // Track 1: USAGE_MEDIA / STREAM_MUSIC (Essential for Web Emulator Audio output)
                try {
                    musicAudioTrack = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(sirenPcm.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()

                    musicAudioTrack?.write(sirenPcm, 0, sirenPcm.size)
                    musicAudioTrack?.setLoopPoints(0, sirenPcm.size, -1)
                    musicAudioTrack?.setVolume(1.0f)
                    musicAudioTrack?.play()
                } catch (e: Exception) {
                    Log.w(tag, "Music AudioTrack creation failed: ${e.message}")
                }

                // Track 2: USAGE_ALARM (For physical device alarm channel)
                try {
                    alarmAudioTrack = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ALARM)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .setFlags(AudioAttributes.FLAG_AUDIBILITY_ENFORCED)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sampleRate)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(sirenPcm.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()

                    alarmAudioTrack?.write(sirenPcm, 0, sirenPcm.size)
                    alarmAudioTrack?.setLoopPoints(0, sirenPcm.size, -1)
                    alarmAudioTrack?.setVolume(1.0f)
                    alarmAudioTrack?.play()
                } catch (e: Exception) {
                    Log.w(tag, "Alarm AudioTrack creation failed: ${e.message}")
                }

                // Wait for configured duration or until stopped
                val maxDurationMs = (config.durationSeconds * 1000L).coerceAtLeast(5000L)
                val startTime = System.currentTimeMillis()
                while (isActive && isPlaying && (System.currentTimeMillis() - startTime < maxDurationMs)) {
                    delay(200)
                }
            } catch (e: Exception) {
                Log.e(tag, "Siren playback job error: ${e.message}")
            } finally {
                stopSiren()
                onDurationEnd()
            }
        }

        // 4. ToneGenerator Pulsing Warble Sound Layer (Hardware Tone Synth)
        toneGenJob = scope.launch {
            try {
                toneGeneratorMusic = ToneGenerator(AudioManager.STREAM_MUSIC, 100)
                toneGeneratorAlarm = ToneGenerator(AudioManager.STREAM_ALARM, 100)

                val tones = intArrayOf(
                    ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK,
                    ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD,
                    ToneGenerator.TONE_SUP_RINGTONE,
                    ToneGenerator.TONE_CDMA_HIGH_L
                )
                var toneIdx = 0

                while (isActive && isPlaying) {
                    val currentTone = tones[toneIdx % tones.size]
                    try {
                        toneGeneratorMusic?.startTone(currentTone, 400)
                        toneGeneratorAlarm?.startTone(currentTone, 400)
                    } catch (e: Exception) {
                        // Ignore
                    }
                    toneIdx++
                    delay(450)
                }
            } catch (e: Exception) {
                Log.w(tag, "ToneGenerator error: ${e.message}")
            }
        }

        // 5. Ultra-Fast Camera Strobe (75ms blink frequency)
        if (config.isFlashlightStrobeEnabled) {
            flashJob = scope.launch {
                try {
                    val cameraId = cameraManager?.cameraIdList?.firstOrNull { id ->
                        val chars = cameraManager?.getCameraCharacteristics(id)
                        chars?.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                    }
                    if (cameraId != null) {
                        var flashOn = false
                        while (isActive && isPlaying) {
                            flashOn = !flashOn
                            try {
                                cameraManager?.setTorchMode(cameraId, flashOn)
                            } catch (e: Exception) {
                                // Camera busy or permission issue
                            }
                            delay(75)
                        }
                        try {
                            cameraManager?.setTorchMode(cameraId, false)
                        } catch (e: Exception) {
                            // Ignore
                        }
                    }
                } catch (e: Exception) {
                    Log.w(tag, "Flashlight strobe exception: ${e.message}")
                }
            }
        }

        // 6. Intense SOS & Alarm Vibration Pattern
        if (config.isVibrationEnabled) {
            vibrationJob = scope.launch {
                try {
                    while (isActive && isPlaying) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            val timings = longArrayOf(0, 250, 100, 250, 100, 500, 150)
                            val amplitudes = intArrayOf(0, 255, 0, 255, 0, 255, 0)
                            vibrator?.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                        } else {
                            @Suppress("DEPRECATION")
                            vibrator?.vibrate(800)
                        }
                        delay(1350)
                    }
                } catch (e: Exception) {
                    Log.w(tag, "Vibration pattern error: ${e.message}")
                }
            }
        }
    }

    /**
     * Immediately silences the alarm sound, stops strobe, and resets state in under 10ms.
     */
    fun stopSiren() {
        isPlaying = false
        alarmJob?.cancel()
        toneGenJob?.cancel()
        flashJob?.cancel()
        vibrationJob?.cancel()

        try {
            systemRingtone?.stop()
        } catch (e: Exception) {
            // Ignore
        }
        systemRingtone = null

        try {
            toneGeneratorMusic?.stopTone()
            toneGeneratorMusic?.release()
        } catch (e: Exception) {
            // Ignore
        }
        toneGeneratorMusic = null

        try {
            toneGeneratorAlarm?.stopTone()
            toneGeneratorAlarm?.release()
        } catch (e: Exception) {
            // Ignore
        }
        toneGeneratorAlarm = null

        try {
            musicAudioTrack?.pause()
            musicAudioTrack?.flush()
            musicAudioTrack?.stop()
            musicAudioTrack?.release()
        } catch (e: Exception) {
            // Ignore
        }
        musicAudioTrack = null

        try {
            alarmAudioTrack?.pause()
            alarmAudioTrack?.flush()
            alarmAudioTrack?.stop()
            alarmAudioTrack?.release()
        } catch (e: Exception) {
            // Ignore
        }
        alarmAudioTrack = null

        try {
            val cameraId = cameraManager?.cameraIdList?.firstOrNull()
            if (cameraId != null) {
                cameraManager?.setTorchMode(cameraId, false)
            }
        } catch (e: Exception) {
            // Ignore
        }

        try {
            vibrator?.cancel()
        } catch (e: Exception) {
            // Ignore
        }
    }
}
