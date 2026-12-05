package com.painel.app

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var bubble: View? = null
    private var panel: View? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        showBubble()
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun showBubble() {
        val button = TextView(this).apply {
            text = "🚘"
            textSize = 24f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(138, 43, 226))
            setOnClickListener { showPanel() }
        }

        val params = WindowManager.LayoutParams(
            56,
            56,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 24
            y = 160
        }

        bubble = button
        windowManager.addView(button, params)
    }

    private fun showPanel() {
        if (panel != null) return

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(26, 11, 46))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 8, 12, 8)
        }

        val title = TextView(this).apply {
            text = "Painel"
            textSize = 18f
            setTextColor(Color.WHITE)
        }

        val minimize = Button(this).apply {
            text = "—"
            setOnClickListener { closePanel() }
        }

        val close = Button(this).apply {
            text = "✕"
            setOnClickListener { stopSelf() }
        }

        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))
        header.addView(minimize)
        header.addView(close)
        container.addView(header)

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            webViewClient = WebViewClient()
            loadUrl("file:///android_asset/painel.html")
        }
        container.addView(webView, LinearLayout.LayoutParams(-1, 0, 1f))

        val params = WindowManager.LayoutParams(
            320,
            520,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        panel = container
        windowManager.addView(container, params)
    }

    private fun closePanel() {
        panel?.let {
            windowManager.removeView(it)
            panel = null
        }
    }

    override fun onDestroy() {
        closePanel()
        bubble?.let {
            windowManager.removeView(it)
            bubble = null
        }
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
