package com.gamebrowser.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var home: LinearLayout
    private val bg = Color.rgb(9, 11, 20)
    private val panel = Color.rgb(27, 32, 50)
    private val purple = Color.rgb(139, 92, 246)
    private val cyan = Color.rgb(34, 211, 238)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(12, 8, 12, 8)
        }

        val brand = TextView(this).apply {
            text = "GAMEBROWSER  •  ИГРОВОЙ ИНТЕРНЕТ"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 16)
        }
        root.addView(brand, LinearLayout.LayoutParams(-1, -2))

        val bar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        address = EditText(this).apply {
            hint = "Поиск или адрес сайта"
            isSingleLine = true
            textSize = 14f
            setTextColor(Color.WHITE)
            setHintTextColor(0xFF9CA3AF.toInt())
            setBackgroundColor(panel)
            setPadding(14, 4, 14, 4)
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO) {
                    openAddress()
                    true
                } else false
            }
        }
        bar.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        bar.addView(makeButton("ОТКРЫТЬ", cyan) { openAddress() },
            LinearLayout.LayoutParams(104, 48).apply { leftMargin = 6 })
        root.addView(bar)

        browser = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false
                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    address.setText(url ?: "")
                }
            }
        }

        home = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 24, 8, 24)
        }
        home.addView(TextView(this).apply {
            text = "ГОТОВ К ИГРЕ?"
            textSize = 27f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(4, 8, 4, 8)
        })
        home.addView(TextView(this).apply {
            text = "Твой игровой мир в интернете"
            textSize = 15f
            setTextColor(0xFFB8BED1.toInt())
            gravity = Gravity.CENTER
            setPadding(4, 0, 4, 24)
        })

        val games = listOf(
            "▶   MINECRAFT" to "https://www.minecraft.net/",
            "▶   ROBLOX" to "https://www.roblox.com/",
            "▶   YOUTUBE GAMING" to "https://www.youtube.com/gaming",
            "▶   TWITCH" to "https://www.twitch.tv/"
        )
        games.forEach { (name, url) ->
            home.addView(makeButton(name, purple) { load(url) },
                LinearLayout.LayoutParams(-1, 56).apply { bottomMargin = 10 })
        }

        root.addView(home, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f))
        browser.visibility = View.GONE

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        val navItems = listOf(
            "НАЗАД" to { if (browser.canGoBack()) browser.goBack() },
            "ВПЕРЁД" to { if (browser.canGoForward()) browser.goForward() },
            "ДОМОЙ" to { showHome() },
            "ОБНОВИТЬ" to { if (browser.visibility == View.VISIBLE) browser.reload() }
        )
        navItems.forEachIndexed { index, item ->
            controls.addView(makeButton(item.first, if (index == 2) purple else cyan, item.second),
                LinearLayout.LayoutParams(0, 48, 1f).apply {
                    if (index > 0) leftMargin = 5
                })
        }
        root.addView(controls)
        setContentView(root)
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 12f
            setTextColor(if (color == cyan) Color.rgb(5, 20, 30) else Color.WHITE)
            gravity = Gravity.CENTER
            includeFontPadding = true
            minHeight = 0
            setPadding(10, 8, 10, 8)
            background = GradientDrawable().apply {
                setColor(color)
                cornerRadius = 12f
            }
            isClickable = true
            isFocusable = true
            setOnClickListener { action() }
        }

    private fun openAddress() {
        var value = address.text.toString().trim()
        if (value.isEmpty()) return
        if (!value.contains(".") || value.contains(" ")) {
            value = "https://www.google.com/search?q=" + android.net.Uri.encode(value)
        } else if (!value.startsWith("http://") && !value.startsWith("https://")) {
            value = "https://$value"
        }
        load(value)
    }

    private fun load(url: String) {
        home.visibility = View.GONE
        browser.visibility = View.VISIBLE
        browser.loadUrl(url)
    }

    private fun showHome() {
        browser.stopLoading()
        browser.visibility = View.GONE
        home.visibility = View.VISIBLE
        address.setText("")
    }

    @Deprecated("Deprecated in Android")
    override fun onBackPressed() {
        if (::browser.isInitialized && browser.visibility == View.VISIBLE && browser.canGoBack()) {
            browser.goBack()
        } else if (::browser.isInitialized && browser.visibility == View.VISIBLE) {
            showHome()
        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        if (::browser.isInitialized) browser.destroy()
        super.onDestroy()
    }
}
