package com.shashatarjim.app.overlay

import android.accessibilityservice.AccessibilityService
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.Build
import android.view.Display
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.shashatarjim.app.data.ScreenNodeStore
import com.shashatarjim.app.model.ScreenTextBlock
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import kotlin.coroutines.resume

/**
 * AccessibilityService providing ultra-fast, zero-prompt reading of visible screen text
 * and exact bounding boxes across apps (WhatsApp, Instagram, Browser, PDF, etc.).
 * Also supports Android 11+ takeScreenshot() for OCR inside images and games.
 */
class ScreenReaderAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        instanceRef = WeakReference(this)
        ScreenNodeStore.setAccessibilityConnected(true)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // On-demand scanning triggered by the floating bubble keeps CPU & battery usage minimal.
    }

    override fun onInterrupt() {
        // Required override
    }

    override fun onDestroy() {
        super.onDestroy()
        instanceRef = null
        ScreenNodeStore.setAccessibilityConnected(false)
    }

    /**
     * Collects visible text nodes with exact screen coordinates from the active app window.
     */
    fun captureVisibleTextBlocks(ignorePackageName: String): List<ScreenTextBlock> {
        val collected = mutableListOf<ScreenTextBlock>()
        val seenKeys = HashSet<String>()

        val roots = mutableListOf<AccessibilityNodeInfo>()
        try {
            windows?.forEach { win ->
                win.root?.let { root ->
                    val pkg = root.packageName?.toString().orEmpty()
                    if (pkg != ignorePackageName && pkg != "com.android.systemui") {
                        roots.add(root)
                    }
                }
            }
            if (roots.isEmpty()) {
                rootInActiveWindow?.let { root ->
                    if (root.packageName?.toString() != ignorePackageName) {
                        roots.add(root)
                    }
                }
            }
        } catch (_: Exception) {
            // Fallback silently
        }

        val maxNodes = 250
        for (root in roots) {
            traverseNode(root, collected, seenKeys, maxNodes)
        }

        ScreenNodeStore.updateCapturedBlocks(collected)
        return collected
    }

    private fun traverseNode(
        node: AccessibilityNodeInfo?,
        out: MutableList<ScreenTextBlock>,
        seenKeys: MutableSet<String>,
        maxNodes: Int
    ) {
        if (node == null || out.size >= maxNodes) return
        if (!node.isVisibleToUser) return

        val rawText = node.text?.toString()?.trim()
        if (!rawText.isNullOrEmpty() && rawText.length in 2..280) {
            val rect = Rect()
            node.getBoundsInScreen(rect)
            if (rect.width() >= 24 && rect.height() >= 18 && rect.top >= 0 && rect.left >= 0) {
                val key = "${rect.left / 12}_${rect.top / 12}_${rawText.take(24)}"
                if (seenKeys.add(key)) {
                    out.add(ScreenTextBlock(text = rawText, bounds = rect, source = "accessibility"))
                }
            }
        }

        val childCount = node.childCount
        for (i in 0 until childCount) {
            if (out.size >= maxNodes) break
            val child = runCatching { node.getChild(i) }.getOrNull()
            traverseNode(child, out, seenKeys, maxNodes)
        }
    }

    /**
     * Takes a hardware-accelerated screenshot via AccessibilityService on Android 11+ (API 30+)
     * without prompting the user for MediaProjection permission every session!
     */
    suspend fun captureScreenshotBitmap(): Bitmap? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return suspendCancellableCoroutine { cont ->
            try {
                takeScreenshot(
                    Display.DEFAULT_DISPLAY,
                    mainExecutor,
                    object : TakeScreenshotCallback {
                        override fun onSuccess(screenshot: ScreenshotResult) {
                            val bmp = runCatching {
                                val hwBmp = Bitmap.wrapHardwareBuffer(
                                    screenshot.hardwareBuffer,
                                    screenshot.colorSpace
                                )
                                val swBmp = hwBmp?.copy(Bitmap.Config.ARGB_8888, false)
                                screenshot.hardwareBuffer.close()
                                hwBmp?.recycle()
                                swBmp
                            }.getOrNull()
                            if (cont.isActive) cont.resume(bmp)
                        }

                        override fun onFailure(errorCode: Int) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                )
            } catch (_: Exception) {
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    companion object {
        private var instanceRef: WeakReference<ScreenReaderAccessibilityService>? = null
        val current: ScreenReaderAccessibilityService?
            get() = instanceRef?.get()
    }
}
