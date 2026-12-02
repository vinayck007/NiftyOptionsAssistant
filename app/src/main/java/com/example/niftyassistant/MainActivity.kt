package com.example.niftyassistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var spot: EditText
    private lateinit var vwap: EditText
    private lateinit var ema: EditText
    private lateinit var rsi: EditText
    private lateinit var premium: EditText
    private lateinit var result: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(22), dp(20), dp(24))
            setBackgroundColor(Color.rgb(244, 247, 251))
        }
        val scroll = ScrollView(this)
        val content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(content)
        root.addView(scroll, ViewGroup.LayoutParams(-1, -1))

        content.addView(text("NIFTY Options Assistant", 25, Color.rgb(11,31,51), true))
        content.addView(text("Manual analysis • No broker login required", 14, Color.DKGRAY, false))
        content.addView(space(14))
        spot = field(content, "NIFTY spot price", "e.g. 24000")
        vwap = field(content, "VWAP", "Enter current VWAP")
        ema = field(content, "EMA 20", "Enter EMA 20")
        rsi = field(content, "RSI (14)", "0–100")
        premium = field(content, "Option premium (optional)", "CE or PE premium")
        content.addView(space(10))

        val button = Button(this).apply {
            text = "ANALYSE MARKET"
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(21,101,192))
        }
        content.addView(button, LinearLayout.LayoutParams(-1, dp(52)))
        content.addView(space(14))

        result = TextView(this).apply {
            text = "Enter current values from Kite and tap Analyse Market."
            textSize = 16f
            setTextColor(Color.rgb(20,35,50))
            setPadding(dp(16), dp(16), dp(16), dp(16))
            setBackgroundColor(Color.WHITE)
        }
        content.addView(result, LinearLayout.LayoutParams(-1, -2))
        content.addView(space(12))
        content.addView(text(
            "Important: This is a rule-based prototype, not a live-data app or a prediction guarantee. " +
            "It does not place orders. Options can lose their entire premium; verify every setup yourself.",
            13, Color.DKGRAY, false
        ))

        button.setOnClickListener { analyse() }
        setContentView(root)
    }

    private fun analyse() {
        val s = spot.text.toString().toDoubleOrNull()
        val v = vwap.text.toString().toDoubleOrNull()
        val e = ema.text.toString().toDoubleOrNull()
        val r = rsi.text.toString().toDoubleOrNull()
        val p = premium.text.toString().toDoubleOrNull()

        if (s == null || v == null || e == null || r == null || s <= 0 || v <= 0 || e <= 0 || r !in 0.0..100.0) {
            result.text = "Please enter valid Spot, VWAP, EMA 20 and RSI values."
            return
        }

        var score = 0
        if (s > v) score++ else if (s < v) score--
        if (s > e) score++ else if (s < e) score--
        if (r >= 55 && r <= 70) score++ else if (r <= 45 && r >= 30) score--

        val bias = when {
            score >= 2 -> "BULLISH BIAS • CE setup only after confirmation"
            score <= -2 -> "BEARISH BIAS • PE setup only after confirmation"
            else -> "NO CLEAR EDGE • WAIT / NO TRADE"
        }
        val risk = when {
            kotlin.math.abs(score) == 3 && r in 45.0..70.0 -> 3
            kotlin.math.abs(score) == 2 -> 5
            kotlin.math.abs(score) == 1 -> 7
            else -> 8
        }
        val premiumText = if (p != null && p > 0) {
            "\nOption premium entered: ₹${"%.2f".format(p)}" +
            "\nIllustrative 20% premium stop: ₹${"%.2f".format(p * 0.80)}" +
            "\nIllustrative 30% premium target: ₹${"%.2f".format(p * 1.30)}"
        } else ""
        val action = if (kotlin.math.abs(score) >= 2) {
            "\nEntry: wait for a candle close confirming the bias; avoid chasing a large candle." +
            "\nInvalidation: spot closes back across VWAP/EMA against the trade."
        } else {
            "\nEntry: none. Wait for price to align above/below VWAP and EMA with RSI confirmation."
        }
        result.text = "$bias\n\nRule score: $score / 3\nRisk score: $risk / 10 (higher = riskier)" +
                action + premiumText +
                "\n\nUse a predefined quantity and risk only a small portion of capital. " +
                "These example premium levels are not calculated from volatility or market structure."
    }

    private fun field(parent: LinearLayout, label: String, hint: String): EditText {
        parent.addView(text(label, 14, Color.rgb(30,45,60), true))
        val input = EditText(this).apply {
            this.hint = hint
            textSize = 16f
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL or
                    android.text.InputType.TYPE_NUMBER_FLAG_SIGNED
            setSingleLine(true)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            setBackgroundColor(Color.WHITE)
        }
        parent.addView(input, LinearLayout.LayoutParams(-1, dp(52)))
        parent.addView(space(8))
        return input
    }

    private fun text(value: String, size: Int, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(color)
            if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
        }

    private fun space(height: Int) = android.view.View(this).apply {
        layoutParams = LinearLayout.LayoutParams(1, dp(height))
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
