package com.shashatarjim.app.data

import com.shashatarjim.app.model.ScreenTextBlock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * In-memory shared state bridging the AccessibilityService, MediaProjection permission result,
 * and FloatingTranslatorService overlay without passing large data through intents.
 */
object ScreenNodeStore {
    private val _isAccessibilityConnected = MutableStateFlow(false)
    val isAccessibilityConnected: StateFlow<Boolean> = _isAccessibilityConnected.asStateFlow()

    private val _isOverlayRunning = MutableStateFlow(false)
    val isOverlayRunning: StateFlow<Boolean> = _isOverlayRunning.asStateFlow()

    private val _lastCapturedBlocks = MutableStateFlow<List<ScreenTextBlock>>(emptyList())
    val lastCapturedBlocks: StateFlow<List<ScreenTextBlock>> = _lastCapturedBlocks.asStateFlow()

    var pendingProjectionResultCode: Int? = null
    var pendingProjectionData: android.content.Intent? = null

    fun setAccessibilityConnected(connected: Boolean) {
        _isAccessibilityConnected.value = connected
    }

    fun setOverlayRunning(running: Boolean) {
        _isOverlayRunning.value = running
    }

    fun updateCapturedBlocks(blocks: List<ScreenTextBlock>) {
        _lastCapturedBlocks.value = blocks
    }
}
