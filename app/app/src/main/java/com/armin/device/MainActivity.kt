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
import android.graphics.drawable.GradientDrawable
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
    private val bg = Color.rgb(2, 8, 5)
    private val green = Color.rgb(0, 235, 145)
    private val handler = Handler(Looper.getMainLooper())
    private var dashboardVisible = false
    private lateinit var root: LinearLayout
    private lateinit var batteryValue: TextView
    private lateinit var networkValue: TextView
    private lateinit var networkDetail: TextView
    private lateinit var updatedText: TextView
    private val refreshTask = object : Runnable {
        override fun run() {
            if (dashboardVisible) updateDashboard()
            if (dashboardVisible) handler.postDelayed(this, 5000L)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        showLanding()
    }

    private fun showLanding() {
        dashboardVisible = false
        handler.removeCallbacks(refreshTask)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(30), dp(28), dp(30))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 18, 10), bg, Color.rgb(0, 24, 13)))
        }
        val logo = text("◎", 76f, green, true).apply { gravity = Gravity.CENTER }
        val title = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        title.addView(text("Internet ", 29f, Color.WHITE, true))
        title.addView(text("Cache", 29f, green, true))
        val subtitle = text("", 12f, Color.LTGRAY, false).apply { gravity = Gravity.CENTER }
        root.addView(logo, matchWrap())
        root.addView(space(12))
        root.addView(title, matchWrap())
        root.addView(space(190))
        val start = actionButton("▶     │     START SETUP", true) { showDashboard() }
        root.addView(start, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(76)))
        setContentView(root)
    }

    private fun showDashboard() {
        dashboardVisible = true
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(42), dp(24), dp(24))
            setBackgroundColor(bg)
        }
        root.addView(text("Internet Cache", 27f, green, true).apply { gravity = Gravity.CENTER }, matchWrap())
        root.addView(space(38))
        root.addView(text("THIS DEVICE", 12f, Color.LTGRAY, true).apply { gravity = Gravity.CENTER }, matchWrap())
        root.addView(space(18))
        val batteryCard = card()
        batteryCard.addView(text("BATTERY", 12f, green, true))
        batteryValue = text("--%", 36f, Color.WHITE, true)
        batteryCard.addView(batteryValue)
        root.addView(batteryCard, matchWrap())
        root.addView(space(16))
        val netCard = card()
        netCard.addView(text("INTERNET", 12f, green, true))
        networkValue = text("CHECKING", 25f, Color.WHITE, true)
        networkDetail = text("Checking this device's connection", 12f, Color.LTGRAY, false)
        netCard.addView(networkValue)
        netCard.addView(networkDetail)
        root.addView(netCard, matchWrap())
        root.addView(space(18))
        updatedText = text("", 11f, Color.LTGRAY, false).apply { gravity = Gravity.CENTER }
        root.addView(updatedText, matchWrap())
        root.addView(space(40))
        root.addView(actionButton("DISCONNECT", false) { showLanding() },
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(62)))
        setContentView(root)
        handler.removeCallbacks(refreshTask)
        handler.post(refreshTask)
    }

    private fun updateDashboard() {
        val bm = getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        var p = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        if (p !in 0..100) {
            val i = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = i?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = i?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            p = if (level >= 0 && scale > 0) level * 100 / scale else -1
        }
        batteryValue.text = if (p in 0..100) "$p%" else "N/A"
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork)
        when {
            caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) == true -> {
                networkValue.text = "CONNECTED"; networkValue.setTextColor(green)
                networkDetail.text = "Internet access available on this device"
            }
            caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true -> {
                networkValue.text = "LIMITED"; networkValue.setTextColor(Color.YELLOW)
                networkDetail.text = "Network detected; internet not confirmed"
            }
            else -> {
                networkValue.text = "OFFLINE"; networkValue.setTextColor(Color.LTGRAY)
                networkDetail.text = "No active internet connection"
            }
        }
        updatedText.text = "Updated " + SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    }

    override fun onPause() { handler.removeCallbacks(refreshTask); super.onPause() }
    override fun onResume() { super.onResume(); if (dashboardVisible) handler.post(refreshTask) }

    private fun text(s: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = s; textSize = size; setTextColor(color); gravity = Gravity.CENTER_VERTICAL
        if (bold) setTypeface(typeface, Typeface.BOLD)
    }
    private fun card() = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
        setPadding(dp(20), dp(20), dp(20), dp(20))
        background = rounded(Color.rgb(8, 30, 19), green, 22)
    }
    private fun actionButton(label: String, primary: Boolean, click: () -> Unit) = TextView(this).apply {
        text = label; textSize = 18f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
        setTextColor(Color.WHITE); background = rounded(if (primary) Color.rgb(0, 35, 20) else bg, green, 40)
        setOnClickListener { click() }
    }
    private fun rounded(color: Int, stroke: Int, radius: Int) = GradientDrawable().apply {
        setColor(color); cornerRadius = dp(radius).toFloat(); setStroke(dp(2), stroke)
    }
    private fun space(h: Int) = View(this).apply { layoutParams = LinearLayout.LayoutParams(1, dp(h)) }
    private fun matchWrap() = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
}
