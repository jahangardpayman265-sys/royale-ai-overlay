package com.example.royaleoverlay.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.royaleoverlay.engine.LaneMode
import com.example.royaleoverlay.engine.RoyaleAssistantEngine
import com.example.royaleoverlay.overlay.RoyaleOverlayView
import kotlin.math.abs

class RoyaleOverlayService : Service() {

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_DECK_IDS = "EXTRA_DECK_IDS"
        const val EXTRA_EVO_IDS = "EXTRA_EVO_IDS"
        const val EXTRA_START_OPP_ELIXIR = "EXTRA_START_OPP_ELIXIR"
        const val EXTRA_MULTIPLIER = "EXTRA_MULTIPLIER"

        private const val CHANNEL_ID = "royale_ai_overlay_channel"
        private const val NOTIF_ID = 202
    }

    private lateinit var windowManager: WindowManager
    private var overlayView: RoyaleOverlayView? = null
    private var overlayParams: WindowManager.LayoutParams? = null
    private var panelContainer: LinearLayout? = null
    private var panelParams: WindowManager.LayoutParams? = null

    private val handler = Handler(Looper.getMainLooper())
    private val engine = RoyaleAssistantEngine()

    private var autoAiEnabled = false
    private var defendMode = false
    private var laneMode = LaneMode.AUTO
    private var yourElixir = 7
    private var isMinimized = false
    private var lastAutoDispatchMs = 0L

    private val tickRunnable = object : Runnable {
        override fun run() {
            refreshOverlayState()
            if (autoAiEnabled) {
                val now = System.currentTimeMillis()
                if (now - lastAutoDispatchMs >= 900L) {
                    triggerDecisionAndMaybeAct(dispatchGestureIfActive = true)
                }
            }
            handler.postDelayed(this, 200L)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START -> {
                startForeground(NOTIF_ID, buildNotification())
                val deckIds = intent.getStringArrayListExtra(EXTRA_DECK_IDS) ?: arrayListOf()
                val evoIds = intent.getStringArrayListExtra(EXTRA_EVO_IDS)?.toSet() ?: emptySet()
                val startOppElix = intent.getDoubleExtra(EXTRA_START_OPP_ELIXIR, 5.0)
                val mult = intent.getDoubleExtra(EXTRA_MULTIPLIER, 1.0)

                engine.setDeck(deckIds, evoIds)
                engine.resetMatch(startOppElix, mult)
                yourElixir = 7
                autoAiEnabled = false
                defendMode = false
                laneMode = LaneMode.AUTO
                isMinimized = false

                attachWindows()
                triggerDecisionAndMaybeAct(dispatchGestureIfActive = false)
                handler.removeCallbacks(tickRunnable)
                handler.post(tickRunnable)
            }
        }
        return START_STICKY
    }

    private fun attachWindows() {
        removeWindows()
        val overlayType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val metrics = resources.displayMetrics
        overlayView = RoyaleOverlayView(this)
        overlayParams = WindowManager.LayoutParams(
            metrics.widthPixels,
            metrics.heightPixels,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 0
        }
        windowManager.addView(overlayView, overlayParams)

        panelContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#E6141821"))
            setPadding(16, 12, 16, 12)
        }
        panelParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            overlayType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = 16
            y = 220
        }
        renderControlPanel()
        windowManager.addView(panelContainer, panelParams)
    }

    private fun renderControlPanel() {
        val container = panelContainer ?: return
        container.removeAllViews()

        if (isMinimized) {
            val bubble = Button(this).apply {
                text = "⚡${engine.getEstimatedOpponentElixirInt()}"
                textSize = 14f
                setTextColor(Color.WHITE)
                setBackgroundColor(Color.parseColor("#6A1B9A"))
                setPadding(20, 12, 20, 12)
                setOnClickListener {
                    isMinimized = false
                    renderControlPanel()
                }
            }
            attachDrag(bubble)
            container.addView(bubble)
            return
        }

        val topRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val dragHandle = TextView(this).apply {
            text = " ⠿ "
            textSize = 16f
            setTextColor(Color.LTGRAY)
        }
        attachDrag(dragHandle)

        val aiBtn = Button(this).apply {
            text = if (autoAiEnabled) "AI: ON" else "AI: OFF"
            textSize = 11f
            setPadding(12, 4, 12, 4)
            setOnClickListener {
                autoAiEnabled = !autoAiEnabled
                if (autoAiEnabled) {
                    triggerDecisionAndMaybeAct(dispatchGestureIfActive = true)
                }
                renderControlPanel()
                refreshOverlayState()
            }
        }

        val minBtn = Button(this).apply {
            text = "—"
            textSize = 11f
            setPadding(12, 4, 12, 4)
            setOnClickListener {
                isMinimized = true
                renderControlPanel()
            }
        }

        val closeBtn = Button(this).apply {
            text = "✕"
            textSize = 11f
            setPadding(12, 4, 12, 4)
            setOnClickListener { stopSelf() }
        }

        topRow.addView(dragHandle)
        topRow.addView(aiBtn)
        topRow.addView(minBtn)
        topRow.addView(closeBtn)

        val oppInfo = TextView(this).apply {
            text = "Opp Elixir: ${engine.getEstimatedOpponentElixirInt()}/10 (${engine.getMultiplierLabel()}) | You: $yourElixir"
            textSize = 11f
            setTextColor(Color.parseColor("#E1BEE7"))
            setPadding(4, 6, 4, 4)
        }

        val costRow1 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (cost in 1..5) {
            costRow1.addView(Button(this).apply {
                text = "-$cost"
                textSize = 10f
                setPadding(8, 2, 8, 2)
                setOnClickListener {
                    engine.recordOpponentCardCost(cost)
                    refreshOverlayState()
                    renderControlPanel()
                }
            })
        }

        val costRow2 = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        for (cost in listOf(6, 7, 8, 9)) {
            costRow2.addView(Button(this).apply {
                text = "-$cost"
                textSize = 10f
                setPadding(8, 2, 8, 2)
                setOnClickListener {
                    engine.recordOpponentCardCost(cost)
                    refreshOverlayState()
                    renderControlPanel()
                }
            })
        }
        costRow2.addView(Button(this).apply {
            text = "+1⚡"
            textSize = 10f
            setPadding(8, 2, 8, 2)
            setOnClickListener {
                engine.adjustOpponentElixir(1.0)
                refreshOverlayState()
                renderControlPanel()
            }
        })

        val modeRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        modeRow.addView(Button(this).apply {
            text = engine.getMultiplierLabel()
            textSize = 10f
            setPadding(10, 2, 10, 2)
            setOnClickListener {
                val nextMult = when {
                    engine.getMultiplierLabel() == "1x" -> 2.0
                    engine.getMultiplierLabel() == "2x" -> 3.0
                    else -> 1.0
                }
                engine.setElixirMultiplier(nextMult)
                refreshOverlayState()
                renderControlPanel()
            }
        })

        modeRow.addView(Button(this).apply {
            text = laneMode.name
            textSize = 10f
            setPadding(10, 2, 10, 2)
            setOnClickListener {
                laneMode = when (laneMode) {
                    LaneMode.AUTO -> LaneMode.LEFT
                    LaneMode.LEFT -> LaneMode.RIGHT
                    LaneMode.RIGHT -> LaneMode.AUTO
                }
                triggerDecisionAndMaybeAct(dispatchGestureIfActive = false)
                renderControlPanel()
            }
        })

        modeRow.addView(Button(this).apply {
            text = if (defendMode) "DEF" else "ATK"
            textSize = 10f
            setPadding(10, 2, 10, 2)
            setOnClickListener {
                defendMode = !defendMode
                triggerDecisionAndMaybeAct(dispatchGestureIfActive = false)
                renderControlPanel()
            }
        })

        modeRow.addView(Button(this).apply {
            text = "Suggest"
            textSize = 10f
            setPadding(10, 2, 10, 2)
            setOnClickListener {
                triggerDecisionAndMaybeAct(dispatchGestureIfActive = autoAiEnabled)
            }
        })

        container.addView(topRow)
        container.addView(oppInfo)
        container.addView(costRow1)
        container.addView(costRow2)
        container.addView(modeRow)
    }

    private fun attachDrag(view: View) {
        var startX = 0
        var startY = 0
        var rawX = 0f
        var rawY = 0f
        var moved = false

        view.setOnTouchListener { v, event ->
            val p = panelParams ?: return@setOnTouchListener false
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = p.x
                    startY = p.y
                    rawX = event.rawX
                    rawY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - rawX).toInt()
                    val dy = (event.rawY - rawY).toInt()
                    if (abs(dx) > 6 || abs(dy) > 6) moved = true
                    p.x = (startX - dx).coerceAtLeast(0)
                    p.y = (startY + dy).coerceAtLeast(0)
                    windowManager.updateViewLayout(panelContainer, p)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) v.performClick()
                    true
                }
                else -> false
            }
        }
    }

    private fun triggerDecisionAndMaybeAct(dispatchGestureIfActive: Boolean) {
        val decision = engine.decideMove(
            availableElixir = yourElixir,
            laneMode = laneMode,
            defendMode = defendMode
        )

        overlayView?.apply {
            if (decision != null) {
                badgeTitle = decision.badgeTitle
                telemetryLine = decision.telemetryLine
                targetNormX = decision.targetNormX
                targetNormY = decision.targetNormY
                cardSlotNormX = decision.cardNormX
                cardSlotNormY = decision.cardNormY
            } else {
                badgeTitle = ""
                telemetryLine = ""
                targetNormX = null
                targetNormY = null
            }
            invalidate()
        }

        if (dispatchGestureIfActive && decision != null) {
            val acc = RoyaleAutoAccessibilityService.instance
            if (acc != null) {
                lastAutoDispatchMs = System.currentTimeMillis()
                acc.executePlacement(
                    cardNormX = decision.cardNormX,
                    cardNormY = decision.cardNormY,
                    targetNormX = decision.targetNormX,
                    targetNormY = decision.targetNormY
                )
            }
        }
    }

    private fun refreshOverlayState() {
        if (autoAiEnabled && yourElixir < 10) {
            yourElixir = (yourElixir + 1).coerceAtMost(10)
        }
        overlayView?.apply {
            autoAiEnabled = this@RoyaleOverlayService.autoAiEnabled
            opponentElixir = engine.getEstimatedOpponentElixirInt()
            multiplierText = engine.getMultiplierLabel()
            subStatusText = engine.getRecentOpponentSummary()
            invalidate()
        }
    }

    private fun removeWindows() {
        overlayView?.let { runCatching { windowManager.removeView(it) } }
        panelContainer?.let { runCatching { windowManager.removeView(it) } }
        overlayView = null
        panelContainer = null
    }

    override fun onDestroy() {
        handler.removeCallbacks(tickRunnable)
        removeWindows()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(
                CHANNEL_ID,
                "Royale AI Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Royale AI Overlay Active")
            .setContentText("Tracking opponent elixir & lane targets")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .build()
    }
}
