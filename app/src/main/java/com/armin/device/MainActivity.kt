package com.armin.device

import android.app.Activity
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.BatteryManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.Typeface
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var batteryValue: TextView
    private lateinit var batteryDetail: TextView
    private lateinit var networkValue: TextView
    private lateinit var networkDetail: TextView
    private lateinit var updatedText: TextView
    private val handler = Handler(Looper.getMainLooper())
    private val refreshTask = object : Runnable {
        override fun run() {
            updateDashboard()
            handler.postDelayed(this, 5000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(5, 15, 10)
        window.navigationBarColor = Color.rgb(5, 15, 10)
        window.decorView.systemUiVisibility = 0

        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(34), dp(24), dp(24))
            setBackgroundColor(Color.rgb(5, 15, 10))
        }
        val title = text("ARMIN DEVICE", 28f, Color.rgb(0, 235, 125), true).apply {
            gravity = Gravity.CENTER
        }
        val subtitle = text("DEVICE DASHBOARD", 12f, Color.LTGRAY, false).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.18f
        }
        page.addView(title, matchWrap())
        page.addView(subtitle, matchWrap())
        page.addView(space(34))

        val deviceLabel = text("THIS PHONE", 11f, Color.rgb(135, 165, 145), true).apply {
            gravity = Gravity.CENTER
        }
        page.addView(deviceLabel, matchWrap())
        page.addView(space(14))

        val batteryCard = card()
        batteryCard.addView(text("BATTERY", 12f, Color.rgb(145, 180, 155), true))
        batteryValue = text("--%", 30f, Color.WHITE, true)
        batteryCard.addView(batteryValue)
        batteryDetail = text("Reading battery status…", 12f, Color.LTGRAY, false)
        batteryCard.addView(batteryDetail)
        page.addView(batteryCard, matchWrap())

        page.addView(space(16))
        val networkCard = card()
        networkCard.addView(text("INTERNET", 12f, Color.rgb(145, 180, 155), true))
        networkValue = text("CHECKING", 25f, Color.WHITE, true)
        networkCard.addView(networkValue)
        networkDetail = text("Checking network connection…", 12f, Color.LTGRAY, false)
        networkCard.addView(networkDetail)
        page.addView(networkCard, matchWrap())

        page.addView(space(24))
        updatedText = text("Last updated: --", 11f, Color.rgb(145, 165, 150), false).apply {
            gravity = Gravity.CENTER
        }
        page.addView(updatedText, matchWrap())
        page.addView(space(10))
        val note = text("Automatic refresh every 5 seconds", 11f, Color.rgb(110, 135, 118), false).apply {
            gravity = Gravity.CENTER
        }
        page.addView(note, matchWrap())
        setContentView(page)
    }

    private fun updateDashboard() {
        val batteryManager = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        var percent = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        if (percent !in 0..100) {
            val intent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            percent = if (level >= 0 && scale > 0) level * 100 / scale else -1
        }
        batteryValue.text = if (percent in 0..100) "$percent%" else "N/A"
        batteryDetail.text = if (percent in 0..100) "Current battery level" else "Battery information unavailable"

        val manager = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = manager.activeNetwork
        val caps = manager.getNetworkCapabilities(network)
        val hasInternet = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        val validated = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true
        when {
            validated -> {
                networkValue.text = "CONNECTED"
                networkValue.setTextColor(Color.rgb(0, 235, 125))
                networkDetail.text = "Internet access is available"
            }
            hasInternet -> {
                networkValue.text = "LIMITED"
                networkValue.setTextColor(Color.rgb(255, 190, 75))
                networkDetail.text = "Network detected; internet not confirmed"
            }
            else -> {
                networkValue.text = "OFFLINE"
                networkValue.setTextColor(Color.rgb(255, 110, 100))
                networkDetail.text = "No active internet connection"
            }
        }
        updatedText.text = "Last updated: " + SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }

    override fun onResume() {
        super.onResume()
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    override fun onPause() {
        handler.removeCallbacks(refreshTask)
        super.onPause()
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(color)
        if (bold) setTypeface(typeface, Typeface.BOLD)
        gravity = Gravity.CENTER_VERTICAL
    }

    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        gravity = Gravity.CENTER
        setPadding(dp(20), dp(18), dp(20), dp(18))
        setBackgroundColor(Color.rgb(15, 35, 24))
    }

    private fun space(height: Int) = View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }
    private fun matchWrap() = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
