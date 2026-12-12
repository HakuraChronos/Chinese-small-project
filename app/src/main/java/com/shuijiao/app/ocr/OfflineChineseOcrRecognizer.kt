package com.shuijiao.app.ocr

import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
import com.shuijiao.app.phonetics.SimplifiedToTraditionalConverter
import kotlinx.coroutines.tasks.await

/**
 * 100% offline Chinese OCR powered by ML Kit Text Recognition (Chinese script).
 * Extracts text from camera captures or gallery images and normalizes to Traditional Chinese.
 */
class OfflineChineseOcrRecognizer {

    private val recognizer = TextRecognition.getClient(
        ChineseTextRecognizerOptions.Builder().build()
    )

    suspend fun recognizeFromBitmap(bitmap: Bitmap): Result<String> {
        return try {
            val image = InputImage.fromBitmap(bitmap, 0)
            val visionText = recognizer.process(image).await()
            val raw = visionText.text
                .lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .joinToString(" ")
                .trim()

            if (raw.isEmpty()) {
                Result.failure(IllegalStateException("No text detected in image"))
            } else {
                Result.success(SimplifiedToTraditionalConverter.toTraditional(raw))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun close() {
        recognizer.close()
    }
}
