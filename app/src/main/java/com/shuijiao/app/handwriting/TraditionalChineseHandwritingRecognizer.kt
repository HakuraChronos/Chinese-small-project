package com.shuijiao.app.handwriting

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.digitalink.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.DigitalInkRecognizer
import com.google.mlkit.vision.digitalink.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.Ink
import com.google.mlkit.vision.digitalink.RecognitionContext
import com.google.mlkit.vision.digitalink.WritingArea
import com.shuijiao.app.model.DrawnStroke
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout

sealed class ModelState {
    data object Checking : ModelState()
    data object Downloading : ModelState()
    data object Ready : ModelState()
    data class Error(val message: String) : ModelState()
}

/**
 * On-device Traditional Chinese (Taiwan / zh-Hant-TW) handwriting recognizer
 * powered by Google ML Kit Digital Ink Recognition.
 */
class TraditionalChineseHandwritingRecognizer {

    private val modelIdentifier: DigitalInkRecognitionModelIdentifier =
        requireNotNull(
            DigitalInkRecognitionModelIdentifier.fromLanguageTag("zh-Hant-TW")
                ?: DigitalInkRecognitionModelIdentifier.fromLanguageTag("zh-Hant-HK")
                ?: DigitalInkRecognitionModelIdentifier.fromLanguageTag("zh-Hant")
        ) { "Traditional Chinese handwriting model identifier is unavailable" }

    private val model: DigitalInkRecognitionModel =
        DigitalInkRecognitionModel.builder(modelIdentifier).build()

    private val remoteModelManager: RemoteModelManager = RemoteModelManager.getInstance()

    private var recognizer: DigitalInkRecognizer? = null

    suspend fun ensureModelDownloaded(
        onStateChanged: (ModelState) -> Unit
    ): Boolean {
        return try {
            onStateChanged(ModelState.Checking)
            val isDownloaded = withTimeout(10_000L) {
                remoteModelManager.isModelDownloaded(model).await()
            }
            if (!isDownloaded) {
                onStateChanged(ModelState.Downloading)
                val conditions = DownloadConditions.Builder().build()
                withTimeout(45_000L) {
                    remoteModelManager.download(model, conditions).await()
                }
            }
            if (recognizer == null) {
                recognizer = DigitalInkRecognition.getClient(
                    DigitalInkRecognizerOptions.builder(model).build()
                )
            }
            onStateChanged(ModelState.Ready)
            true
        } catch (e: Exception) {
            onStateChanged(
                ModelState.Error(
                    e.localizedMessage ?: "Offline handwriting model unavailable (check internet)"
                )
            )
            false
        }
    }

    suspend fun recognize(
        strokes: List<DrawnStroke>,
        canvasWidth: Float,
        canvasHeight: Float,
        preContext: String = "",
        maxCandidates: Int = 10
    ): List<String> {
        if (strokes.isEmpty()) return emptyList()
        val client = recognizer ?: return emptyList()

        val inkBuilder = Ink.builder()
        for (stroke in strokes) {
            if (stroke.points.isEmpty()) continue
            val strokeBuilder = Ink.Stroke.builder()
            for (pt in stroke.points) {
                strokeBuilder.addPoint(Ink.Point.create(pt.x, pt.y, pt.timestamp))
            }
            inkBuilder.addStroke(strokeBuilder.build())
        }

        val ink = inkBuilder.build()
        val contextBuilder = RecognitionContext.builder()
            .setPreContext(preContext.takeLast(10))

        if (canvasWidth > 0f && canvasHeight > 0f) {
            contextBuilder.setWritingArea(WritingArea(canvasWidth, canvasHeight))
        }

        val result = client.recognize(ink, contextBuilder.build()).await()
        return result.candidates
            .map { it.text.trim() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(maxCandidates)
    }

    fun close() {
        recognizer?.close()
        recognizer = null
    }
}
