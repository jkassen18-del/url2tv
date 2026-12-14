package com.url2tv.app

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Bundle
import android.os.SystemClock
import android.util.Base64
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {
    private lateinit var web: WebView
    private lateinit var retryPanel: LinearLayout
    private lateinit var pointerView: RemotePointerView
    private lateinit var pointerHint: TextView
    private var siteUrl = ""
    private var pointerMode = false
    private var pointerX = 0f
    private var pointerY = 0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
                View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        siteUrl = try {
            String(Base64.decode(BuildConfig.SITE_URL_B64, Base64.DEFAULT), Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }

        val root = FrameLayout(this)
        web = WebView(this).apply {
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.mediaPlaybackRequiresUserGesture = false
            settings.setSupportZoom(false)
            settings.builtInZoomControls = false
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri = request.url
                    val configuredHost = android.net.Uri.parse(siteUrl).host
                    if (uri.scheme == "https" && uri.host.equals(configuredHost, ignoreCase = true)) {
                        return false
                    }
                    if (uri.scheme == "https") {
                        startActivity(android.content.Intent(android.content.Intent.ACTION_VIEW, uri))
                    }
                    return true
                }

                override fun onReceivedSslError(
                    view: WebView,
                    handler: SslErrorHandler,
                    error: android.net.http.SslError
                ) {
                    handler.cancel()
                    showError()
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError
                ) {
                    if (request.isForMainFrame) showError()
                }
            }
            webChromeClient = object : WebChromeClient() {}
        }

        retryPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
            addView(TextView(this@MainActivity).apply {
                text = "Unable to load website. Check connection and retry."
                textSize = 22f
            })
            addView(Button(this@MainActivity).apply {
                text = getString(R.string.retry)
                setOnClickListener { loadSite() }
            })
        }

        pointerView = RemotePointerView(this).apply {
            visibility = View.GONE
            isClickable = false
            isFocusable = false
        }
        pointerHint = TextView(this).apply {
            text = "POINTER MODE  •  MENU/INFO to return to D-pad"
            textSize = 14f
            setTextColor(android.graphics.Color.WHITE)
            setBackgroundColor(0xCC202124.toInt())
            setPadding(dp(14), dp(9), dp(14), dp(9))
            visibility = View.GONE
        }

        root.addView(web, FrameLayout.LayoutParams(-1, -1))
        root.addView(retryPanel, FrameLayout.LayoutParams(-1, -1))
        root.addView(pointerView, FrameLayout.LayoutParams(-1, -1))
        root.addView(
            pointerHint,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.TOP or Gravity.END
            ).apply {
                topMargin = dp(18)
                marginEnd = dp(18)
            }
        )
        setContentView(root)

        if (siteUrl.startsWith("https://")) {
            loadSite()
            Toast.makeText(this, "Press MENU (or INFO) for pointer mode", Toast.LENGTH_LONG).show()
        } else {
            showError()
        }
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun loadSite() {
        retryPanel.visibility = View.GONE
        web.visibility = View.VISIBLE
        web.loadUrl(siteUrl)
    }

    private fun showError() {
        runOnUiThread {
            web.visibility = View.GONE
            retryPanel.visibility = View.VISIBLE
            pointerView.visibility = View.GONE
            pointerHint.visibility = View.GONE
        }
    }

    private fun setPointerMode(enabled: Boolean) {
        pointerMode = enabled
        pointerView.visibility = if (enabled) View.VISIBLE else View.GONE
        pointerHint.visibility = if (enabled) View.VISIBLE else View.GONE
        if (enabled) {
            pointerX = web.width / 2f
            pointerY = web.height / 2f
            pointerView.invalidate()
            sendHover()
            Toast.makeText(this, "Pointer: arrows move, OK clicks", Toast.LENGTH_SHORT).show()
        } else {
            web.requestFocus()
            Toast.makeText(this, "D-pad mode", Toast.LENGTH_SHORT).show()
        }
    }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        val toggleKey = event.keyCode == KeyEvent.KEYCODE_MENU || event.keyCode == KeyEvent.KEYCODE_INFO
        if (toggleKey) {
            if (event.action == KeyEvent.ACTION_DOWN && event.repeatCount == 0) {
                setPointerMode(!pointerMode)
            }
            return true
        }

        if (pointerMode) {
            if (event.action == KeyEvent.ACTION_DOWN) {
                when (event.keyCode) {
                    KeyEvent.KEYCODE_DPAD_UP -> movePointer(0f, -1f)
                    KeyEvent.KEYCODE_DPAD_DOWN -> movePointer(0f, 1f)
                    KeyEvent.KEYCODE_DPAD_LEFT -> movePointer(-1f, 0f)
                    KeyEvent.KEYCODE_DPAD_RIGHT -> movePointer(1f, 0f)
                    KeyEvent.KEYCODE_DPAD_CENTER,
                    KeyEvent.KEYCODE_ENTER,
                    KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                        if (event.repeatCount == 0) clickAtPointer()
                    }
                    else -> return super.dispatchKeyEvent(event)
                }
                return true
            }

            if (event.action == KeyEvent.ACTION_UP && isPointerControlKey(event.keyCode)) {
                return true
            }
        }

        return super.dispatchKeyEvent(event)
    }

    private fun isPointerControlKey(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_DPAD_UP ||
            keyCode == KeyEvent.KEYCODE_DPAD_DOWN ||
            keyCode == KeyEvent.KEYCODE_DPAD_LEFT ||
            keyCode == KeyEvent.KEYCODE_DPAD_RIGHT ||
            keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
            keyCode == KeyEvent.KEYCODE_ENTER ||
            keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER

    private fun movePointer(horizontal: Float, vertical: Float) {
        val step = dp(34).toFloat()
        pointerX = min(max(pointerX + horizontal * step, 1f), max(1f, web.width - 1f))
        pointerY = min(max(pointerY + vertical * step, 1f), max(1f, web.height - 1f))
        pointerView.invalidate()
        sendHover()
    }

    private fun sendHover() {
        val now = SystemClock.uptimeMillis()
        val hover = MotionEvent.obtain(
            now, now, MotionEvent.ACTION_HOVER_MOVE, pointerX, pointerY, 0
        )
        hover.source = InputDevice.SOURCE_MOUSE
        web.dispatchGenericMotionEvent(hover)
        hover.recycle()
    }

    private fun clickAtPointer() {
        val downTime = SystemClock.uptimeMillis()
        val down = MotionEvent.obtain(
            downTime, downTime, MotionEvent.ACTION_DOWN, pointerX, pointerY, 0
        )
        val up = MotionEvent.obtain(
            downTime, downTime + 60, MotionEvent.ACTION_UP, pointerX, pointerY, 0
        )
        web.dispatchTouchEvent(down)
        web.dispatchTouchEvent(up)
        down.recycle()
        up.recycle()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK) {
            if (pointerMode) {
                setPointerMode(false)
                return true
            }
            if (web.canGoBack()) {
                web.goBack()
                return true
            }
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        web.stopLoading()
        web.destroy()
        super.onDestroy()
    }

    private inner class RemotePointerView(context: Context) : View(context) {
        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xCC111111.toInt()
            style = Paint.Style.FILL
        }
        private val crosshairPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            strokeWidth = dp(2).toFloat()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            if (!pointerMode) return
            val radius = dp(12).toFloat()
            canvas.drawCircle(pointerX, pointerY, radius + dp(2), fillPaint)
            canvas.drawCircle(pointerX, pointerY, radius, ringPaint)
            canvas.drawLine(pointerX - dp(17), pointerY, pointerX + dp(17), pointerY, crosshairPaint)
            canvas.drawLine(pointerX, pointerY - dp(17), pointerX, pointerY + dp(17), crosshairPaint)
        }
    }
}
