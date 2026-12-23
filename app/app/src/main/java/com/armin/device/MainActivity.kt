package com.armin.device

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

class MainActivity : Activity() {

    private lateinit var batteryText: TextView
    private lateinit var networkText: TextView
    private val handler = Handler(Looper.getMainLooper())

    private val refreshTask = object : Runnable {
        override fun run() {
            updateDashboard()
            handler.postDelayed(this, 3000)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(5, 15, 10)
        window.navigationBarColor = Color.rgb(5, 15, 10)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(5, 15, 10))
        }

        val title = TextView(this).apply {
            text = "ARMIN DEVICE"
            textSize = 30f
            setTextColor(Color.rgb(0, 255, 130))
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "DEVICE DASHBOARD"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }

        batteryText = createStatusText()
        networkText = createStatusText()

        layout.addView(title)
        layout.addView(subtitle)

        addSpace(layout, 50)

        layout.addView(batteryText)
        addSpace(layout, 25)
        layout.addView(networkText)

        setContentView(layout)
        updateDashboard()
    }

    private fun createStatusText(): TextView {
        return TextView(this).apply {
            textSize = 21f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(12, 20, 12, 20)
        }
    }

    private fun addSpace(layout: LinearLayout, height: Int) {
        layout.addView(View(this), LinearLayout.LayoutParams(
            1, height
        ))
    }

    private fun updateDashboard() {
        val batteryIntent = registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        val level = batteryIntent?.getIntExtra(
            "level", -1
        ) ?: -1

        val scale = batteryIntent?.getIntExtra(
            "scale", 100
        ) ?: 100

        val percent = if (level >= 0 && scale > 0) {
            level * 100 / scale
        } else {
            -1
        }

        batteryText.text = if (percent >= 0) {
            "BATTERY\n$percent%"
        } else {
            "BATTERY\nUnavailable"
        }

        val manager = getSystemService(
            Context.CONNECTIVITY_SERVICE
        ) as ConnectivityManager

        val network = manager.activeNetwork
        val capabilities = manager.getNetworkCapabilities(network)

        val connected = capabilities?.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) == true

        networkText.text = if (connected) {
            "INTERNET\nCONNECTED"
        } else {
            "INTERNET\nDISCONNECTED"
        }
    }

    override fun onResume() {
        super.onResume()
        handler.post(refreshTask)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(refreshTask)
    }
}
