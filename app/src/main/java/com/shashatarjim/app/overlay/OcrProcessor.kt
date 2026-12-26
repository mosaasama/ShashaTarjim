package com.shashatarjim.app.overlay

import android.graphics.Bitmap
import android.graphics.Rect
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.shashatarjim.app.model.ScreenTextBlock
import kotlinx.coroutines.tasks.await

/**
 * On-device ML Kit OCR processor that extracts line-level bounding boxes
 * for accurate in-place word/phrase overlay inside images, videos, and games.
 */
class OcrProcessor {

    private val latinRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

    suspend fun recognizeBlocks(bitmap: Bitmap): List<ScreenTextBlock> {
        val image = InputImage.fromBitmap(bitmap, 0)
        return try {
            val result = latinRecognizer.process(image).await()
            val blocks = mutableListOf<ScreenTextBlock>()
            for (block in result.textBlocks) {
                for (line in block.lines) {
                    val text = line.text.trim()
                    val box = line.boundingBox ?: continue
                    if (text.length >= 2 && box.width() > 16 && box.height() > 12) {
                        blocks.add(
                            ScreenTextBlock(
                                text = text,
                                bounds = Rect(box),
                                source = "ocr"
                            )
                        )
                    }
                }
            }
            blocks
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun close() {
        runCatching { latinRecognizer.close() }
    }
}
