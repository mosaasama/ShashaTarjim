package com.shashatarjim.app.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.view.MotionEvent
import android.view.View
import com.shashatarjim.app.model.TranslatedOverlayBox

/**
 * High-precision canvas overlay that draws highlighted translation pills directly
 * over each detected word/phrase on screen.
 * - Normal translations: deep slate-teal pill with bright emerald border
 * - Colloquial / Iraqi Jilfi / Slang hits: warm amber-gold highlighted border & badge dot
 * - Tap any box to inspect formal vs colloquial meaning, dialect tag, and speak/copy actions!
 */
@SuppressLint("ViewConstructor")
class WordOverlayView(
    context: Context,
    private val onBoxTapped: (TranslatedOverlayBox) -> Unit,
    private val onEmptyTapped: () -> Unit
) : View(context) {

    var boxes: List<TranslatedOverlayBox> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var selectedBox: TranslatedOverlayBox? = null
        set(value) {
            field = value
            invalidate()
        }

    var overlayOpacity: Float = 0.92f
        set(value) {
            field = value.coerceIn(0.4f, 1.0f)
            invalidate()
        }

    var fontScale: Float = 1.0f
        set(value) {
            field = value.coerceIn(0.75f, 1.45f)
            invalidate()
        }

    var highlightSlang: Boolean = true
        set(value) {
            field = value
            invalidate()
        }

    var normalBgColorHex: String = "#082F2D"
        set(value) {
            field = value
            invalidate()
        }

    var normalBorderColorHex: String = "#2DD4BF"
        set(value) {
            field = value
            invalidate()
        }

    var normalTextColorHex: String = "#FFFFFF"
        set(value) {
            field = value
            invalidate()
        }

    var slangBgColorHex: String = "#45270A"
        set(value) {
            field = value
            invalidate()
        }

    var slangBorderColorHex: String = "#F59E0B"
        set(value) {
            field = value
            invalidate()
        }

    var slangTextColorHex: String = "#FDE68A"
        set(value) {
            field = value
            invalidate()
        }

    private fun parseColorSafe(hex: String, fallback: Int): Int {
        return runCatching { Color.parseColor(hex) }.getOrDefault(fallback)
    }

    private val density = context.resources.displayMetrics.density

    private val backdropPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(36, 2, 12, 18)
        style = Paint.Style.FILL
    }

    private val fillNormalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val fillSlangPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val borderNormalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f * density
        color = Color.parseColor("#2DD4BF")
    }

    private val borderSlangPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f * density
        color = Color.parseColor("#F59E0B")
    }

    private val borderSelectedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f * density
        color = Color.WHITE
    }

    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FBBF24")
        style = Paint.Style.FILL
    }

    private val tempRect = RectF()
    private val locationOnScreen = IntArray(2)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        getLocationOnScreen(locationOnScreen)
        val offsetX = locationOnScreen[0].toFloat()
        val offsetY = locationOnScreen[1].toFloat()

        // Light scrim so highlighted translated pills stand out clearly
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), backdropPaint)

        val alphaInt = (overlayOpacity * 255).toInt().coerceIn(90, 255)
        val normalBg = parseColorSafe(normalBgColorHex, Color.rgb(8, 47, 45))
        val slangBg = parseColorSafe(slangBgColorHex, Color.rgb(69, 39, 10))
        val normalBorder = parseColorSafe(normalBorderColorHex, Color.parseColor("#2DD4BF"))
        val slangBorder = parseColorSafe(slangBorderColorHex, Color.parseColor("#F59E0B"))
        val normalText = parseColorSafe(normalTextColorHex, Color.WHITE)
        val slangText = parseColorSafe(slangTextColorHex, Color.parseColor("#FDE68A"))

        fillNormalPaint.color = Color.argb(alphaInt, Color.red(normalBg), Color.green(normalBg), Color.blue(normalBg))
        fillSlangPaint.color = Color.argb(alphaInt, Color.red(slangBg), Color.green(slangBg), Color.blue(slangBg))
        borderNormalPaint.color = normalBorder
        borderSlangPaint.color = slangBorder
        dotPaint.color = slangBorder

        val padH = 5f * density
        val padV = 3f * density
        val radius = 10f * density

        for (box in boxes) {
            val left = (box.bounds.left - offsetX - padH).coerceAtLeast(2f)
            val top = (box.bounds.top - offsetY - padV).coerceAtLeast(2f)
            val right = (box.bounds.right - offsetX + padH).coerceAtMost(width - 2f)
            val bottom = (box.bounds.bottom - offsetY + padV).coerceAtMost(height - 2f)
            if (right - left < 12f || bottom - top < 12f) continue

            tempRect.set(left, top, right, bottom)
            val isSlang = highlightSlang && box.isColloquialMatch
            val isSelected = selectedBox === box

            canvas.drawRoundRect(
                tempRect,
                radius,
                radius,
                if (isSlang) fillSlangPaint else fillNormalPaint
            )

            canvas.drawRoundRect(
                tempRect,
                radius,
                radius,
                when {
                    isSelected -> borderSelectedPaint
                    isSlang -> borderSlangPaint
                    else -> borderNormalPaint
                }
            )

            // Fit translation text cleanly inside the detected word box
            val label = box.translation.primaryTranslation.ifBlank { box.originalText }
            val boxHeight = bottom - top
            val boxWidth = (right - left) - (8f * density)
            val targetSize = (boxHeight * 0.56f * fontScale)
                .coerceIn(10f * density, 20f * density)
            textPaint.textSize = targetSize
            textPaint.color = if (isSlang) slangText else normalText

            val fitted = TextUtils.ellipsize(
                label,
                textPaint,
                boxWidth.coerceAtLeast(16f),
                TextUtils.TruncateAt.END
            ).toString()

            val textWidth = textPaint.measureText(fitted)
            val drawX = tempRect.centerX() - (textWidth / 2f)
            val fm = textPaint.fontMetrics
            val drawY = tempRect.centerY() - ((fm.descent + fm.ascent) / 2f)
            canvas.drawText(fitted, drawX, drawY, textPaint)

            // Small corner dot indicating a detected colloquial/slang/Iraqi Jilfi expression
            if (isSlang) {
                canvas.drawCircle(right - 4f * density, top + 4f * density, 3.5f * density, dotPaint)
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            getLocationOnScreen(locationOnScreen)
            val rawX = event.x + locationOnScreen[0]
            val rawY = event.y + locationOnScreen[1]
            val hitPad = 8f * density
            val hit = boxes.firstOrNull { b ->
                rawX >= (b.bounds.left - hitPad) &&
                    rawX <= (b.bounds.right + hitPad) &&
                    rawY >= (b.bounds.top - hitPad) &&
                    rawY <= (b.bounds.bottom + hitPad)
            }
            if (hit != null) {
                selectedBox = hit
                onBoxTapped(hit)
            } else {
                selectedBox = null
                onEmptyTapped()
            }
            return true
        }
        return true
    }
}
