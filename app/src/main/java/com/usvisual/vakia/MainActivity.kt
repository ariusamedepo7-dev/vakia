package com.usvisual.vakia

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("vakia_stats", MODE_PRIVATE) }
    private val handler = Handler(Looper.getMainLooper())
    private lateinit var timerText: TextView
    private lateinit var countText: TextView
    private var sessionStartMs: Long = 0L

    private val ticker = object : Runnable {
        override fun run() {
            if (::timerText.isInitialized) {
                val elapsed = ((System.currentTimeMillis() - sessionStartMs).coerceAtLeast(0L)) / 1000L
                val hours = elapsed / 3600
                val minutes = (elapsed % 3600) / 60
                val seconds = elapsed % 60
                timerText.text = "SÜRE  " + String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
            }
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.BLACK
        window.navigationBarColor = Color.BLACK
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)

        if (savedInstanceState != null) {
            sessionStartMs = savedInstanceState.getLong(KEY_START, System.currentTimeMillis())
        } else {
            sessionStartMs = System.currentTimeMillis()
            val launches = prefs.getInt(KEY_COUNT, 0) + 1
            prefs.edit().putInt(KEY_COUNT, launches).apply()
        }

        buildScreen()
        handler.post(ticker)
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            overScrollMode = View.OVER_SCROLL_NEVER
            setBackgroundColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val pages = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.BLACK)
            setPadding(0, dp(5), 0, dp(12))
        }

        val pageFiles = assets.list("pages")?.filter { it.endsWith(".jpg") }?.sorted().orEmpty()
        pageFiles.forEachIndexed { index, file ->
            val image = ImageView(this).apply {
                adjustViewBounds = true
                scaleType = ImageView.ScaleType.FIT_CENTER
                setBackgroundColor(Color.BLACK)
                setImageDrawable(android.graphics.drawable.Drawable.createFromStream(assets.open("pages/$file"), null))
                contentDescription = "Vakıa Suresi, sayfa ${index + 1}"
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    leftMargin = dp(5)
                    rightMargin = dp(5)
                    bottomMargin = dp(12)
                }
            }
            pages.addView(image)
        }
        scroll.addView(pages)
        root.addView(scroll)

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(14), dp(7), dp(14), dp(9))
            setBackgroundColor(Color.BLACK)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        timerText = TextView(this).apply {
            text = "SÜRE  00:00:00"
            textSize = 10f
            setTextColor(Color.rgb(205, 205, 205))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            includeFontPadding = false
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = outlinePill()
            layoutParams = LinearLayout.LayoutParams(0, dp(31), 1f).apply {
                rightMargin = dp(5)
            }
        }
        countText = TextView(this).apply {
            text = "AÇILIŞ  ${prefs.getInt(KEY_COUNT, 1)}"
            textSize = 10f
            setTextColor(Color.rgb(205, 205, 205))
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            gravity = Gravity.CENTER
            includeFontPadding = false
            setPadding(dp(10), dp(7), dp(10), dp(7))
            background = outlinePill()
            layoutParams = LinearLayout.LayoutParams(0, dp(31), 1f).apply {
                leftMargin = dp(5)
            }
        }
        footer.addView(timerText)
        footer.addView(countText)
        root.addView(footer)
        setContentView(root)
    }

    private fun outlinePill(): GradientDrawable = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(9).toFloat()
        setColor(Color.BLACK)
        setStroke(dp(1), Color.rgb(55, 55, 55))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLong(KEY_START, sessionStartMs)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    companion object {
        private const val KEY_COUNT = "launch_count"
        private const val KEY_START = "session_start_ms"
    }
}
