package com.example.royaleoverlay.overlay

import android.content.Context
import android.graphics.*
import android.view.View
import kotlin.math.max

class RoyaleOverlayView(context: Context) : View(context) {

    var autoAiEnabled: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    var opponentElixir: Int = 5
        set(value) {
            field = value.coerceIn(0, 10)
            invalidate()
        }

    var multiplierText: String = "1x"
        set(value) {
            field = value
            invalidate()
        }

    var subStatusText: String = "ultimate champion • medals"
        set(value) {
            field = value
            invalidate()
        }

    var badgeTitle: String = ""
        set(value) {
            field = value
            invalidate()
        }

    var telemetryLine: String = ""
        set(value) {
            field = value
            invalidate()
        }

    var targetNormX: Float? = null
    var targetNormY: Float? = null
    var cardSlotNormX: Float? = null
    var cardSlotNormY: Float? = null

    private val topPillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#EE131720")
        style = Paint.Style.FILL
    }

    private val topPillBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#66FFFFFF")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    private val activeDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#FF3B30")
        style = Paint.Style.FILL
    }

    private val idleDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#90A4AE")
        style = Paint.Style.FILL
    }

    private val pillMainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 27f
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private val pillSubPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CFD8DC")
        textSize = 21f
    }

    private val targetRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E600E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val targetFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2200E5FF")
        style = Paint.Style.FILL
    }

    private val pointerLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#CC00E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
    }

    private val tagBoxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E610141D")
        style = Paint.Style.FILL
    }

    private val tagBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#8800E5FF")
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        val headerText = if (autoAiEnabled) {
            "AI PLAYING • no human input"
        } else {
            "AI STANDBY • Opp $opponentElixir/10 ⚡ ($multiplierText)"
        }
        val detailText = if (autoAiEnabled) {
            "Opp ~$opponentElixir/10 ⚡ ($multiplierText) • $subStatusText"
        } else {
            subStatusText
        }

        val maxTextW = max(pillMainPaint.measureText(headerText), pillSubPaint.measureText(detailText))
        val pillW = max(380f, maxTextW + 96f)
        val pillH = 92f
        val pillLeft = (w - pillW) / 2f
        val pillTop = 104f

        canvas.drawRoundRect(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH, 46f, 46f, topPillBgPaint)
        canvas.drawRoundRect(pillLeft, pillTop, pillLeft + pillW, pillTop + pillH, 46f, 46f, topPillBorderPaint)

        val dotPaint = if (autoAiEnabled) activeDotPaint else idleDotPaint
        canvas.drawCircle(pillLeft + 30f, pillTop + 34f, 9f, dotPaint)
        canvas.drawText(headerText, pillLeft + 52f, pillTop + 42f, pillMainPaint)
        canvas.drawText(detailText, pillLeft + 52f, pillTop + 74f, pillSubPaint)

        val tx = targetNormX
        val ty = targetNormY
        if (tx != null && ty != null && badgeTitle.isNotBlank()) {
            val cx = tx * w
            val cy = ty * h
            val rx = w * 0.16f
            val ry = rx * 0.62f

            canvas.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, targetFillPaint)
            canvas.drawOval(cx - rx, cy - ry, cx + rx, cy + ry, targetRingPaint)

            val sx = cardSlotNormX
            val sy = cardSlotNormY
            if (sx != null && sy != null) {
                canvas.drawLine(sx * w, sy * h, cx, cy + ry, pointerLinePaint)
            }

            val line1W = pillMainPaint.measureText(badgeTitle)
            val line2W = if (telemetryLine.isNotBlank()) pillSubPaint.measureText(telemetryLine) else 0f
            val boxW = max(line1W, line2W) + 32f
            val boxH = if (telemetryLine.isNotBlank()) 64f else 38f
            val boxLeft = (cx - boxW / 2f).coerceIn(16f, max(16f, w - boxW - 16f))
            val boxTop = (cy - ry - boxH - 14f).coerceIn(210f, max(210f, h - boxH - 16f))

            canvas.drawRoundRect(boxLeft, boxTop, boxLeft + boxW, boxTop + boxH, 14f, 14f, tagBoxPaint)
            canvas.drawRoundRect(boxLeft, boxTop, boxLeft + boxW, boxTop + boxH, 14f, 14f, tagBorderPaint)
            canvas.drawText(badgeTitle, boxLeft + 16f, boxTop + 28f, pillMainPaint)
            if (telemetryLine.isNotBlank()) {
                canvas.drawText(telemetryLine, boxLeft + 16f, boxTop + 54f, pillSubPaint)
            }
        }
    }
}
