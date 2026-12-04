package com.example.royaleoverlay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.royaleoverlay.data.RoyaleCatalog
import com.example.royaleoverlay.service.RoyaleAutoAccessibilityService
import com.example.royaleoverlay.service.RoyaleOverlayService

class MainActivity : AppCompatActivity() {

    private lateinit var multiplierSpinner: Spinner
    private lateinit var startElixirSeek: SeekBar
    private lateinit var startElixirLabel: TextView
    private lateinit var accStatusLabel: TextView

    private val multipliers = listOf("1x Normal", "2x Double", "3x Triple")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 56, 40, 56)
        }

        val title = TextView(this).apply {
            text = "Royale AI Overlay"
            textSize = 22f
        }

        val overlayPermBtn = Button(this).apply {
            text = "1. Grant Overlay Permission"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } else {
                    Toast.makeText(this@MainActivity, "Overlay permission already enabled.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        accStatusLabel = TextView(this).apply {
            text = "Auto-Tap Accessibility: Checking..."
            setPadding(0, 16, 0, 8)
        }

        val accBtn = Button(this).apply {
            text = "2. Open Accessibility Settings (For Auto AI)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val multLabel = TextView(this).apply {
            text = "Match Elixir Speed:"
            setPadding(0, 24, 0, 8)
        }

        multiplierSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(
                this@MainActivity,
                android.R.layout.simple_spinner_dropdown_item,
                multipliers
            )
        }

        startElixirLabel = TextView(this).apply {
            text = "Starting Opponent Elixir Estimate: 5"
            setPadding(0, 24, 0, 8)
        }

        startElixirSeek = SeekBar(this).apply {
            max = 10
            progress = 5
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, value: Int, fromUser: Boolean) {
                    startElixirLabel.text = "Starting Opponent Elixir Estimate: $value"
                }
                override fun onStartTrackingTouch(sb: SeekBar?) {}
                override fun onStopTrackingTouch(sb: SeekBar?) {}
            })
        }

        val deckSummary = TextView(this).apply {
            val names = RoyaleCatalog.defaultDeckIds.mapNotNull { RoyaleCatalog.byId(it)?.name }
            text = "Loaded Deck (${names.size} cards, Evo & Champion ready): ${names.joinToString(", ")}"
            setPadding(0, 20, 0, 24)
        }

        val startOverlayBtn = Button(this).apply {
            text = "3. Launch Royale Overlay"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    Toast.makeText(this@MainActivity, "Grant overlay permission first.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val multVal = when (multiplierSpinner.selectedItemPosition) {
                    1 -> 2.0
                    2 -> 3.0
                    else -> 1.0
                }
                val evoIds = arrayListOf("skeletons", "cannon")

                val svcIntent = Intent(this@MainActivity, RoyaleOverlayService::class.java).apply {
                    action = RoyaleOverlayService.ACTION_START
                    putStringArrayListExtra(
                        RoyaleOverlayService.EXTRA_DECK_IDS,
                        ArrayList(RoyaleCatalog.defaultDeckIds)
                    )
                    putStringArrayListExtra(RoyaleOverlayService.EXTRA_EVO_IDS, evoIds)
                    putExtra(RoyaleOverlayService.EXTRA_START_OPP_ELIXIR, startElixirSeek.progress.toDouble())
                    putExtra(RoyaleOverlayService.EXTRA_MULTIPLIER, multVal)
                }
                ContextCompat.startForegroundService(this@MainActivity, svcIntent)
                moveTaskToBack(true)
            }
        }

        val stopOverlayBtn = Button(this).apply {
            text = "Stop Overlay"
            setOnClickListener {
                startService(
                    Intent(this@MainActivity, RoyaleOverlayService::class.java).apply {
                        action = RoyaleOverlayService.ACTION_STOP
                    }
                )
            }
        }

        root.addView(title)
        root.addView(overlayPermBtn)
        root.addView(accStatusLabel)
        root.addView(accBtn)
        root.addView(multLabel)
        root.addView(multiplierSpinner)
        root.addView(startElixirLabel)
        root.addView(startElixirSeek)
        root.addView(deckSummary)
        root.addView(startOverlayBtn)
        root.addView(stopOverlayBtn)

        scroll.addView(root)
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        accStatusLabel.text = if (RoyaleAutoAccessibilityService.isServiceEnabled()) {
            "Auto-Tap Accessibility: ENABLED"
        } else {
            "Auto-Tap Accessibility: OFF (Enable in step 2 for auto-placement)"
        }
    }
}
