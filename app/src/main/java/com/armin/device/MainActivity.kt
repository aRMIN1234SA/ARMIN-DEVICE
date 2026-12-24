package com.armin.device

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val backgroundColor = Color.rgb(2, 8, 5)
    private val neonGreen = Color.rgb(0, 235, 145)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility = 0
        showInternetCacheOnly()
    }

    private fun showInternetCacheOnly() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(30), dp(28), dp(30))
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(0, 18, 10), backgroundColor, Color.rgb(0, 24, 13))
            )
        }

        val logo = TextView(this).apply {
            text = "◎"
            textSize = 76f
            setTextColor(neonGreen)
            gravity = Gravity.CENTER
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        }
        val title = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        title.addView(TextView(this).apply {
            text = "Internet "
            textSize = 29f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        title.addView(TextView(this).apply {
            text = "Cache"
            textSize = 29f
            setTextColor(neonGreen)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        })
        root.addView(logo, LinearLayout.LayoutParams(-1, -2))
        root.addView(TextView(this).apply { text = "" }, LinearLayout.LayoutParams(1, dp(18)))
        root.addView(title, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
