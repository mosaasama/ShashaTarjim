package com.shashatarjim.app.overlay

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.shashatarjim.app.MainActivity
import com.shashatarjim.app.R
import com.shashatarjim.app.ShashaApp
import com.shashatarjim.app.data.ScreenNodeStore
import com.shashatarjim.app.model.CaptureEngineMode
import com.shashatarjim.app.model.HistoryItem
import com.shashatarjim.app.model.ScreenTextBlock
import com.shashatarjim.app.model.TranslatedOverlayBox
import com.shashatarjim.app.model.TranslationMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * Foreground service hosting:
 * 1. Draggable floating translation bubble visible above any app
 * 2. Instant full-screen in-place word overlay with top mode toolbar (رسمي / عامي جلفي)
 * 3. Tap-to-inspect word tooltip with dialect explanation, Copy, and TTS pronunciation
 */
class FloatingTranslatorService : Service() {

    private lateinit var windowManager: WindowManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val ocrProcessor by lazy { OcrProcessor() }
    private val screenCaptureHelper by lazy { ScreenCaptureHelper(this) }

    private var bubbleView: View? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var overlayContainer: FrameLayout? = null
    private var wordOverlayView: WordOverlayView? = null
    private var tooltipContainer: LinearLayout? = null

    private var lastBlocks: List<ScreenTextBlock> = emptyList()
    private var isScanning = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForegroundCompat()
        showFloatingBubble()
        ScreenNodeStore.setOverlayRunning(true)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> stopSelf()
            ACTION_SCAN_NOW -> triggerScreenScan()
            ACTION_PROJECTION_READY -> {
                val code = ScreenNodeStore.pendingProjectionResultCode
                val data = ScreenNodeStore.pendingProjectionData
                if (code != null && data != null) {
                    serviceScope.launch { scanViaMediaProjection(code, data) }
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        dismissOverlay()
        removeFloatingBubble()
        ocrProcessor.close()
        serviceScope.cancel()
        ScreenNodeStore.setOverlayRunning(false)
    }

    private fun startForegroundCompat() {
        val notification = buildNotification()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotificationChannel() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        )
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, FloatingTranslatorService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE
        )
        val scanIntent = PendingIntent.getService(
            this, 2,
            Intent(this, FloatingTranslatorService::class.java).apply { action = ACTION_SCAN_NOW },
            PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .addAction(0, getString(R.string.notification_scan), scanIntent)
            .addAction(0, getString(R.string.notification_stop), stopIntent)
            .build()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun showFloatingBubble() {
        if (bubbleView != null) return
        val sizePx = dp(56)
        val bubble = TextView(this).apply {
            text = "تَر"
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            elevation = dp(8).toFloat()
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#0D9488"))
                setStroke(dp(2), Color.parseColor("#5EEAD4"))
            }
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(16)
            y = dp(240)
        }

        var initialX = 0
        var initialY = 0
        var touchX = 0f
        var touchY = 0f
        var moved = false

        bubble.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialX = params.x
                    initialY = params.y
                    touchX = event.rawX
                    touchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - touchX).toInt()
                    val dy = (event.rawY - touchY).toInt()
                    if (abs(dx) > 8 || abs(dy) > 8) moved = true
                    params.x = initialX + dx
                    params.y = initialY + dy
                    runCatching { windowManager.updateViewLayout(bubble, params) }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        if (overlayContainer != null) {
                            dismissOverlay()
                        } else {
                            triggerScreenScan()
                        }
                    }
                    true
                }
                else -> false
            }
        }

        bubbleParams = params
        bubbleView = bubble
        runCatching { windowManager.addView(bubble, params) }
    }

    private fun removeFloatingBubble() {
        bubbleView?.let { runCatching { windowManager.removeView(it) } }
        bubbleView = null
    }

    private fun triggerScreenScan() {
        if (isScanning) return
        val settings = ShashaApp.instance.preferences.settings.value
        val accessibility = ScreenReaderAccessibilityService.current

        serviceScope.launch {
            isScanning = true
            setBubbleBusy(true)
            try {
                var blocks: List<ScreenTextBlock> = emptyList()

                if (settings.captureMode != CaptureEngineMode.OCR_SCREENSHOT && accessibility != null) {
                    blocks = withContext(Dispatchers.Default) {
                        accessibility.captureVisibleTextBlocks(packageName)
                    }
                }

                // Fallback to OCR screenshot if Accessibility found nothing or OCR mode is selected
                if (blocks.isEmpty() && settings.captureMode != CaptureEngineMode.ACCESSIBILITY_ONLY) {
                    val a11yBmp = accessibility?.captureScreenshotBitmap()
                    if (a11yBmp != null) {
                        blocks = withContext(Dispatchers.Default) {
                            ocrProcessor.recognizeBlocks(a11yBmp)
                        }
                        a11yBmp.recycle()
                    } else {
                        val code = ScreenNodeStore.pendingProjectionResultCode
                        val data = ScreenNodeStore.pendingProjectionData
                        if (code != null && data != null) {
                            scanViaMediaProjection(code, data)
                            return@launch
                        } else {
                            Toast.makeText(
                                this@FloatingTranslatorService,
                                "فعّل قارئ الشاشة أو اسمح بالتقاط الشاشة للترجمة الفورية",
                                Toast.LENGTH_LONG
                            ).show()
                            val permIntent = Intent(
                                this@FloatingTranslatorService,
                                ScreenCapturePermissionActivity::class.java
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            startActivity(permIntent)
                            return@launch
                        }
                    }
                }

                if (blocks.isEmpty()) {
                    Toast.makeText(
                        this@FloatingTranslatorService,
                        "لم يتم العثور على نص قابل للترجمة على الشاشة حالياً",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@launch
                }

                lastBlocks = blocks
                translateAndDisplay(blocks)
            } finally {
                isScanning = false
                setBubbleBusy(false)
            }
        }
    }

    private suspend fun scanViaMediaProjection(resultCode: Int, data: Intent) {
        isScanning = true
        setBubbleBusy(true)
        try {
            val bmp = screenCaptureHelper.captureSingleFrame(resultCode, data) ?: return
            val blocks = withContext(Dispatchers.Default) { ocrProcessor.recognizeBlocks(bmp) }
            bmp.recycle()
            if (blocks.isNotEmpty()) {
                lastBlocks = blocks
                translateAndDisplay(blocks)
            }
        } finally {
            isScanning = false
            setBubbleBusy(false)
        }
    }

    private suspend fun translateAndDisplay(blocks: List<ScreenTextBlock>) {
        val app = ShashaApp.instance
        val settings = app.preferences.settings.value
        val engine = app.translationEngine

        val effectiveSource = if (settings.sourceFilterMode == com.shashatarjim.app.model.SourceFilterMode.ONLY_SELECTED_LANGUAGE && settings.sourceLang != "auto") {
            settings.sourceLang
        } else {
            "auto"
        }

        val blocksToTranslate = if (effectiveSource != "auto") {
            withContext(Dispatchers.Default) {
                blocks.filter { block ->
                    com.shashatarjim.app.engine.TextNormalizer.detectLanguage(block.text) == effectiveSource
                }
            }
        } else {
            blocks
        }

        if (blocksToTranslate.isEmpty()) {
            val langName = com.shashatarjim.app.model.LanguageCatalog.findByCode(effectiveSource).nameAr
            Toast.makeText(
                this,
                "لم يتم العثور على نصوص باللغة المختارة ($langName) على الشاشة",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val overlayBoxes = withContext(Dispatchers.Default) {
            blocksToTranslate.map { block ->
                async {
                    val result = engine.translate(
                        rawText = block.text,
                        requestedSourceLang = effectiveSource,
                        targetLang = settings.targetLang,
                        mode = settings.translationMode,
                        preferIraqiJilfi = settings.preferIraqiJilfiOutput
                    )
                    TranslatedOverlayBox(
                        originalText = block.text,
                        bounds = block.bounds,
                        translation = result,
                        isColloquialMatch = result.matchedTerms.isNotEmpty()
                    )
                }
            }.awaitAll()
        }

        // Save top translated snippet to history for quick review
        overlayBoxes.firstOrNull { it.isColloquialMatch || it.originalText.length > 4 }?.let { top ->
            app.preferences.addHistoryItem(
                HistoryItem(
                    sourceText = top.originalText,
                    translatedText = top.translation.primaryTranslation,
                    sourceLang = top.translation.sourceLang,
                    targetLang = top.translation.targetLang,
                    dialectTag = top.translation.detectedDialectTag
                )
            )
        }

        showOverlay(overlayBoxes)
    }

    private fun showOverlay(boxes: List<TranslatedOverlayBox>) {
        dismissOverlay()
        val settings = ShashaApp.instance.preferences.settings.value

        val root = FrameLayout(this)

        val canvasOverlay = WordOverlayView(
            context = this,
            onBoxTapped = { box -> showTooltip(box) },
            onEmptyTapped = { hideTooltip() }
        ).apply {
            this.boxes = boxes
            this.overlayOpacity = settings.overlayOpacity
            this.fontScale = settings.overlayFontScale
            this.highlightSlang = settings.highlightSlangOnOverlay
            this.normalBgColorHex = settings.overlayBgColorHex
            this.normalBorderColorHex = settings.overlayBorderColorHex
            this.normalTextColorHex = settings.overlayTextColorHex
            this.slangBgColorHex = settings.overlaySlangBgColorHex
            this.slangBorderColorHex = settings.overlaySlangBorderColorHex
            this.slangTextColorHex = settings.overlaySlangTextColorHex
        }

        root.addView(
            canvasOverlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT
            )
        )

        // Compact floating control bar at top
        val bar = buildControlBar(boxes.size)
        val barParams = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.CENTER_HORIZONTAL
        ).apply { topMargin = dp(42) }
        root.addView(bar, barParams)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )

        wordOverlayView = canvasOverlay
        overlayContainer = root
        runCatching { windowManager.addView(root, params) }
    }

    private fun buildControlBar(count: Int): LinearLayout {
        val prefs = ShashaApp.instance.preferences
        val mode = prefs.settings.value.translationMode

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(12), dp(8), dp(12), dp(8))
            elevation = dp(10).toFloat()
            background = GradientDrawable().apply {
                cornerRadius = dp(28).toFloat()
                setColor(Color.parseColor("#EE0F172A"))
                setStroke(dp(1), Color.parseColor("#2DD4BF"))
            }
        }

        fun pill(label: String, bgHex: String, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                setPadding(dp(10), dp(6), dp(10), dp(6))
                background = GradientDrawable().apply {
                    cornerRadius = dp(18).toFloat()
                    setColor(Color.parseColor(bgHex))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginEnd = dp(6) }
                setOnClickListener { onClick() }
            }
        }

        val countBadge = TextView(this).apply {
            text = "$count كلمة"
            setTextColor(Color.parseColor("#5EEAD4"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(dp(4), 0, dp(8), 0)
        }

        val modeLabel = when (mode) {
            TranslationMode.COL_TO_FORMAL -> "فصحى"
            TranslationMode.FORMAL_TO_COL -> "عامي/جلفي"
            TranslationMode.AUTO_SMART -> "ذكي"
        }

        bar.addView(countBadge)
        bar.addView(pill("وضع: $modeLabel", "#B45309") {
            val next = when (prefs.settings.value.translationMode) {
                TranslationMode.AUTO_SMART -> TranslationMode.COL_TO_FORMAL
                TranslationMode.COL_TO_FORMAL -> TranslationMode.FORMAL_TO_COL
                TranslationMode.FORMAL_TO_COL -> TranslationMode.AUTO_SMART
            }
            prefs.setTranslationMode(next)
            if (lastBlocks.isNotEmpty()) {
                serviceScope.launch { translateAndDisplay(lastBlocks) }
            }
        })
        bar.addView(pill("إعادة مسح", "#0D9488") {
            dismissOverlay()
            triggerScreenScan()
        })
        bar.addView(pill("إغلاق ✕", "#334155") { dismissOverlay() })
        return bar
    }

    private fun showTooltip(box: TranslatedOverlayBox) {
        hideTooltip()
        val root = overlayContainer ?: return
        val res = box.translation

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(16), dp(14))
            elevation = dp(12).toFloat()
            layoutDirection = View.LAYOUT_DIRECTION_RTL
            background = GradientDrawable().apply {
                cornerRadius = dp(20).toFloat()
                setColor(Color.parseColor("#F50F172A"))
                setStroke(
                    dp(2),
                    Color.parseColor(if (box.isColloquialMatch) "#F59E0B" else "#2DD4BF")
                )
            }
        }

        val header = TextView(this).apply {
            text = if (res.detectedDialectTag != null) {
                "النص الأصلي  •  ${res.detectedDialectTag}"
            } else {
                "النص الأصلي"
            }
            setTextColor(Color.parseColor(if (box.isColloquialMatch) "#FBBF24" else "#5EEAD4"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        val origView = TextView(this).apply {
            text = box.originalText
            setTextColor(Color.parseColor("#CBD5E1"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(4), 0, dp(8))
        }

        val formalView = TextView(this).apply {
            text = "رسمي / فصحى: ${res.formalTranslation}"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(4))
        }

        val colView = TextView(this).apply {
            text = "عامي / جلفي: ${res.colloquialTranslation}"
            setTextColor(Color.parseColor("#FDE68A"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, 0, 0, dp(6))
        }

        card.addView(header)
        card.addView(origView)
        card.addView(formalView)
        if (res.colloquialTranslation != res.formalTranslation) {
            card.addView(colView)
        }

        val note = res.matchedTerms.firstOrNull()?.noteAr
        if (!note.isNullOrBlank()) {
            val noteView = TextView(this).apply {
                text = "💡 $note"
                setTextColor(Color.parseColor("#94A3B8"))
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                setPadding(0, dp(2), 0, dp(8))
            }
            card.addView(noteView)
        }

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        fun actionBtn(label: String, colorHex: String, onClick: () -> Unit): TextView {
            return TextView(this).apply {
                text = label
                setTextColor(Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                setPadding(dp(12), dp(6), dp(12), dp(6))
                background = GradientDrawable().apply {
                    cornerRadius = dp(14).toFloat()
                    setColor(Color.parseColor(colorHex))
                }
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { marginStart = dp(8) }
                setOnClickListener { onClick() }
            }
        }

        actions.addView(actionBtn("نسخ", "#0D9488") {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cm.setPrimaryClip(ClipData.newPlainText("translation", res.primaryTranslation))
            Toast.makeText(this, "تم نسخ الترجمة", Toast.LENGTH_SHORT).show()
        })
        actions.addView(actionBtn("نطق 🔊", "#1D4ED8") {
            ShashaApp.instance.ttsManager.speak(res.primaryTranslation, res.targetLang)
        })
        actions.addView(actionBtn("إخفاء", "#334155") { hideTooltip() })
        card.addView(actions)

        val params = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        ).apply {
            setMargins(dp(16), 0, dp(16), dp(36))
        }
        tooltipContainer = card
        root.addView(card, params)
    }

    private fun hideTooltip() {
        tooltipContainer?.let { view ->
            overlayContainer?.removeView(view)
        }
        tooltipContainer = null
    }

    private fun dismissOverlay() {
        hideTooltip()
        overlayContainer?.let { runCatching { windowManager.removeView(it) } }
        overlayContainer = null
        wordOverlayView = null
    }

    private fun setBubbleBusy(busy: Boolean) {
        (bubbleView as? TextView)?.apply {
            text = if (busy) "•••" else "تَر"
            alpha = if (busy) 0.78f else 1.0f
        }
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    companion object {
        const val CHANNEL_ID = "shasha_tarjim_overlay_channel"
        const val NOTIFICATION_ID = 7001
        const val ACTION_STOP = "com.shashatarjim.app.STOP_OVERLAY"
        const val ACTION_SCAN_NOW = "com.shashatarjim.app.SCAN_NOW"
        const val ACTION_PROJECTION_READY = "com.shashatarjim.app.PROJECTION_READY"
    }
}
