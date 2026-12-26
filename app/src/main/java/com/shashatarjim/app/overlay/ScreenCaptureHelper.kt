package com.shashatarjim.app.overlay

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.Looper
import android.util.DisplayMetrics
import android.view.WindowManager
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Captures a single screen frame via MediaProjection for ML Kit OCR and cleans up immediately.
 */
class ScreenCaptureHelper(private val context: Context) {

    suspend fun captureSingleFrame(resultCode: Int, data: Intent): Bitmap? {
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        @Suppress("DEPRECATION")
        wm.defaultDisplay.getRealMetrics(metrics)
        val width = metrics.widthPixels.coerceAtLeast(1)
        val height = metrics.heightPixels.coerceAtLeast(1)
        val density = metrics.densityDpi

        val projectionManager =
            context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val projection: MediaProjection = runCatching {
            projectionManager.getMediaProjection(resultCode, data)
        }.getOrNull() ?: return null

        val imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        val handler = Handler(Looper.getMainLooper())
        var virtualDisplay: VirtualDisplay? = null

        return suspendCancellableCoroutine { cont ->
            var done = false

            fun cleanup() {
                runCatching { virtualDisplay?.release() }
                runCatching { imageReader.close() }
                runCatching { projection.stop() }
            }

            cont.invokeOnCancellation { cleanup() }

            imageReader.setOnImageAvailableListener({ reader ->
                if (done) return@setOnImageAvailableListener
                val image = runCatching { reader.acquireLatestImage() }.getOrNull()
                    ?: return@setOnImageAvailableListener
                done = true
                val bitmap = runCatching {
                    val plane = image.planes[0]
                    val buffer = plane.buffer
                    val pixelStride = plane.pixelStride
                    val rowStride = plane.rowStride
                    val rowPadding = rowStride - pixelStride * width
                    val fullBmp = Bitmap.createBitmap(
                        width + rowPadding / pixelStride,
                        height,
                        Bitmap.Config.ARGB_8888
                    )
                    fullBmp.copyPixelsFromBuffer(buffer)
                    val cropped = Bitmap.createBitmap(fullBmp, 0, 0, width, height)
                    if (cropped != fullBmp) fullBmp.recycle()
                    cropped
                }.getOrNull()
                image.close()
                cleanup()
                if (cont.isActive) cont.resume(bitmap)
            }, handler)

            virtualDisplay = projection.createVirtualDisplay(
                "ShashaTarjimCapture",
                width,
                height,
                density,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                imageReader.surface,
                null,
                handler
            )

            handler.postDelayed({
                if (!done) {
                    done = true
                    cleanup()
                    if (cont.isActive) cont.resume(null)
                }
            }, 2500L)
        }
    }
}
