package com.example.royaleoverlay.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent

class RoyaleAutoAccessibilityService : AccessibilityService() {

    companion object {
        @Volatile
        var instance: RoyaleAutoAccessibilityService? = null

        fun isServiceEnabled(): Boolean = instance != null
    }

    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
    }

    override fun onDestroy() {
        if (instance === this) {
            instance = null
        }
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    fun executePlacement(
        cardNormX: Float,
        cardNormY: Float,
        targetNormX: Float,
        targetNormY: Float
    ) {
        val metrics = resources.displayMetrics
        val w = metrics.widthPixels.toFloat()
        val h = metrics.heightPixels.toFloat()

        val cardX = (cardNormX.coerceIn(0.05f, 0.95f)) * w
        val cardY = (cardNormY.coerceIn(0.05f, 0.95f)) * h
        val dropX = (targetNormX.coerceIn(0.05f, 0.95f)) * w
        val dropY = (targetNormY.coerceIn(0.05f, 0.95f)) * h

        tapAt(cardX, cardY)
        handler.postDelayed({
            tapAt(dropX, dropY)
        }, 55L)
    }

    private fun tapAt(x: Float, y: Float) {
        val path = Path().apply {
            moveTo(x, y)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0L, 35L)
        val gesture = GestureDescription.Builder().addStroke(stroke).build()
        dispatchGesture(gesture, null, null)
    }
}
