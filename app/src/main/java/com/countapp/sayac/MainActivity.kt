package com.countapp.sayac

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.widget.FrameLayout
import android.widget.TextView
import java.time.YearMonth

class MainActivity : Activity() {

    private lateinit var prefs: SharedPreferences
    private lateinit var engine: CounterEngine
    private lateinit var counterView: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val monthWatcher = object : Runnable {
        override fun run() {
            syncMonthIfNeeded()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        engine = CounterEngine(
            currentCount = prefs.getLong(KEY_COUNT, 0L),
            activeMonth = prefs.getString(KEY_MONTH, "") ?: ""
        )

        val pad = dp(24)
        counterView = TextView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT,
                Gravity.CENTER
            )
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#F5F5F7"))
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            fontFeatureSettings = "tnum"
            setSingleLine(true)
            includeFontPadding = false
            setPadding(pad, pad, pad, pad)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 120f)
            setAutoSizeTextTypeUniformWithConfiguration(
                36,
                120,
                2,
                TypedValue.COMPLEX_UNIT_SP
            )
        }

        val root = FrameLayout(this).apply {
            setBackgroundColor(Color.parseColor("#0B0B0E"))
            isClickable = true
            isFocusable = true
            isSoundEffectsEnabled = false
            isHapticFeedbackEnabled = true
            addView(counterView)
            setOnClickListener {
                val snap = engine.increment(currentMonthKey())
                persist(snap)
                counterView.text = snap.count.toString()
                performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                pulseCounter()
            }
        }

        setContentView(root)
        val initial = engine.sync(currentMonthKey())
        if (initial.changed) {
            persist(initial)
        }
        counterView.text = initial.count.toString()
    }

    override fun onResume() {
        super.onResume()
        syncMonthIfNeeded()
        handler.removeCallbacks(monthWatcher)
        handler.postDelayed(monthWatcher, 1000L)
    }

    override fun onPause() {
        handler.removeCallbacks(monthWatcher)
        super.onPause()
    }

    private fun syncMonthIfNeeded() {
        val snap = engine.sync(currentMonthKey())
        if (snap.changed) {
            persist(snap)
            counterView.text = snap.count.toString()
        }
    }

    private fun persist(snap: CounterEngine.Snapshot) {
        prefs.edit()
            .putLong(KEY_COUNT, snap.count)
            .putString(KEY_MONTH, snap.month)
            .apply()
    }

    private fun pulseCounter() {
        counterView.animate().cancel()
        counterView.scaleX = 1.05f
        counterView.scaleY = 1.05f
        counterView.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(90L)
            .start()
    }

    private fun currentMonthKey(): String = YearMonth.now().toString()

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()

    companion object {
        private const val PREFS_NAME = "count_prefs"
        private const val KEY_COUNT = "count"
        private const val KEY_MONTH = "month"
    }
}
