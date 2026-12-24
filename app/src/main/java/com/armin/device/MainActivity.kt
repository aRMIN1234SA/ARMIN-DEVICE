package com.armin.device

import android.app.Activity
import android.os.Bundle
import android.os.BatteryManager
import android.content.Context
import android.graphics.Color
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var batteryText: TextView
    private lateinit var networkText: TextView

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
        layout.addView(
            android.view.View(this),
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                height
            )
        )
    }

    private fun updateDashboard() {
        // Read battery capacity through BatteryManager instead of registering
        // a sticky broadcast receiver.
        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as? BatteryManager
        val batteryPercent = batteryManager?.getIntProperty(
            BatteryManager.BATTERY_PROPERTY_CAPACITY
        ) ?: -1

        batteryText.text = if (batteryPercent in 0..100) {
            "BATTERY\n$batteryPercent%"
        } else {
            "BATTERY\nUnavailable"
        }

        val connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

        val activeNetwork = connectivityManager?.activeNetwork
        val capabilities = connectivityManager?.getNetworkCapabilities(activeNetwork)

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
        if (::batteryText.isInitialized && ::networkText.isInitialized) {
            updateDashboard()
        }
    }
}
