package com.example.hardware

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.example.data.local.entity.EvidenceEntity
import com.example.security.CryptoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class IntruderCameraManager(private val context: Context) {

    private val cameraExecutor: ExecutorService = Executors.newSingleThreadExecutor()
    private var imageCapture: ImageCapture? = null

    private val evidenceDir: File by lazy {
        val dir = File(context.filesDir, "intruder_evidence")
        if (!dir.exists()) dir.mkdirs()
        dir
    }

    private val thumbnailDir: File by lazy {
        val dir = File(context.filesDir, "evidence_thumbs")
        if (!dir.exists()) dir.mkdirs()
        dir
    }

    fun bindCamera(lifecycleOwner: LifecycleOwner, onBound: (Boolean) -> Unit = {}) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()
                val cameraSelector = if (cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }

                imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    cameraSelector,
                    imageCapture
                )
                onBound(true)
            } catch (e: Exception) {
                e.printStackTrace()
                onBound(false)
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun captureIntruderEvidence(
        triggerCause: String,
        failedAttemptCount: Int,
        latitude: Double? = null,
        longitude: Double? = null,
        onCaptured: (EvidenceEntity) -> Unit,
        onError: (String) -> Unit
    ) {
        val capture = imageCapture
        if (capture == null) {
            // Camera not bound or in background restriction, generate a fallback snapshot record
            generateFallbackEvidenceRecord(triggerCause, failedAttemptCount, latitude, longitude, onCaptured)
            return
        }

        capture.takePicture(
            cameraExecutor,
            object : ImageCapture.OnImageCapturedCallback() {
                override fun onCaptureSuccess(image: ImageProxy) {
                    try {
                        val bitmap = imageProxyToBitmap(image)
                        image.close()

                        val timestamp = System.currentTimeMillis()
                        val fileName = "ev_${timestamp}.enc"
                        val thumbName = "thumb_${timestamp}.jpg"

                        val rawStream = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, rawStream)
                        val rawBytes = rawStream.toByteArray()

                        // Encrypt bytes with Keystore AES-GCM
                        val encryptedBytes = CryptoManager.encryptBytes(rawBytes)
                        val encFile = File(evidenceDir, fileName)
                        FileOutputStream(encFile).use { it.write(encryptedBytes) }

                        // Generate small low-res thumbnail for gallery preview
                        val thumbBitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true)
                        val thumbFile = File(thumbnailDir, thumbName)
                        FileOutputStream(thumbFile).use {
                            thumbBitmap.compress(Bitmap.CompressFormat.JPEG, 70, it)
                        }

                        val entity = EvidenceEntity(
                            filePath = encFile.absolutePath,
                            thumbnailPath = thumbFile.absolutePath,
                            timestamp = timestamp,
                            triggerCause = triggerCause,
                            failedAttemptCount = failedAttemptCount,
                            isEncrypted = true,
                            fileSize = encFile.length(),
                            latitude = latitude,
                            longitude = longitude,
                            isSyncedToCloud = false,
                            notes = "Intruder front capture at ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date(timestamp))}"
                        )
                        onCaptured(entity)
                    } catch (e: Exception) {
                        e.printStackTrace()
                        onError(e.message ?: "Failed to process photo capture")
                    }
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception.message ?: "Camera capture error")
                }
            }
        )
    }

    private fun generateFallbackEvidenceRecord(
        triggerCause: String,
        failedAttemptCount: Int,
        latitude: Double? = null,
        longitude: Double? = null,
        onCaptured: (EvidenceEntity) -> Unit
    ) {
        val timestamp = System.currentTimeMillis()
        val entity = EvidenceEntity(
            filePath = "RECORD_ONLY",
            thumbnailPath = null,
            timestamp = timestamp,
            triggerCause = triggerCause,
            failedAttemptCount = failedAttemptCount,
            isEncrypted = true,
            fileSize = 0L,
            latitude = latitude,
            longitude = longitude,
            isSyncedToCloud = false,
            notes = "Intruder alert triggered (Hardware camera was unavailable or background restricted)"
        )
        onCaptured(entity)
    }

    suspend fun decryptEvidencePhoto(filePath: String): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (!file.exists()) return@withContext null
            val encryptedBytes = file.readBytes()
            val decryptedBytes = CryptoManager.decryptBytes(encryptedBytes)
            BitmapFactory.decodeByteArray(decryptedBytes, 0, decryptedBytes.size)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun imageProxyToBitmap(image: ImageProxy): Bitmap {
        val planeProxy = image.planes[0]
        val buffer: ByteBuffer = planeProxy.buffer
        val bytes = ByteArray(buffer.remaining())
        buffer.get(bytes)
        val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)

        // Rotate if needed according to rotation degrees
        val matrix = Matrix().apply {
            postRotate(image.imageInfo.rotationDegrees.toFloat())
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    fun shutdown() {
        cameraExecutor.shutdown()
    }
}
