package com.gamebrowser.app

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var home: LinearLayout
    private lateinit var controls: LinearLayout
    private val bg = Color.rgb(9, 11, 20)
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
            setPadding(16, 12, 16, 8)
        }
        val brand = TextView(this).apply {
            text = "GAMEBROWSER  •  PLAY THE WEB"
            textSize = 18f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(4, 10, 4, 16)
        }
        root.addView(brand)

        val bar = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        address = EditText(this).apply {
            hint = "Search or enter website"; isSingleLine = true; textSize = 14f
            setTextColor(Color.WHITE); setHintTextColor(0xFF9CA3AF.toInt())
            setBackgroundColor(0xFF1B2032.toInt()); setPadding(14, 4, 14, 4)
            imeOptions = EditorInfo.IME_ACTION_GO
            setOnEditorActionListener { _, action, _ ->
                if (action == EditorInfo.IME_ACTION_GO) { openAddress(); true } else false
            }
        }
        bar.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        bar.addView(makeButton("GO", cyan) { openAddress() })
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
            setPadding(8, 26, 8, 20)
        }
        val welcome = TextView(this).apply {
            text = "READY PLAYER ONE?"
            textSize = 25f; setTextColor(Color.WHITE); gravity = Gravity.CENTER
            setPadding(4, 10, 4, 8)
        }
        home.addView(welcome)
        home.addView(TextView(this).apply {
            text = "Your gaming corner on the web"
            textSize = 14f; setTextColor(0xFFB8BED1.toInt()); gravity = Gravity.CENTER
            setPadding(4, 0, 4, 24)
        })
        val games = listOf(
            "MINECRAFT" to "https://www.minecraft.net/",
            "ROBLOX" to "https://www.roblox.com/",
            "YOUTUBE GAMING" to "https://www.youtube.com/gaming",
            "TWITCH" to "https://www.twitch.tv/"
        )
        games.forEach { (name, url) ->
            val btn = makeButton("▶   $name", purple) { load(url) }
            home.addView(btn, LinearLayout.LayoutParams(-1, 54).apply { bottomMargin = 10 })
        }

        root.addView(home, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(browser, LinearLayout.LayoutParams(-1, 0, 1f).also { it.height = 0 })
        browser.visibility = View.GONE

        controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 10, 0, 0)
        }
        controls.addView(makeButton("‹", cyan) { if (browser.canGoBack()) browser.goBack() })
        controls.addView(makeButton("›", cyan) { if (browser.canGoForward()) browser.goForward() })
        controls.addView(makeButton("⌂", purple) { showHome() })
        controls.addView(makeButton("↻", cyan) { browser.reload() })
        root.addView(controls)
        setContentView(root)
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit): Button =
        Button(this).apply {
            text = label; textSize = 12f; setTextColor(Color.WHITE)
            backgroundTintList = android.content.res.ColorStateList.valueOf(color)
            isAllCaps = false
            setOnClickListener { action() }
        }

    private fun openAddress() {
        var value = address.text.toString().trim()
        if (value.isEmpty()) return
        if (!value.contains(".") || value.contains(" ")) value = "https://www.google.com/search?q=" + android.net.Uri.encode(value)
        else if (!value.startsWith("http://") && !value.startsWith("https://")) value = "https://$value"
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
        if (::browser.isInitialized && browser.visibility == View.VISIBLE && browser.canGoBack()) browser.goBack()
        else if (::browser.isInitialized && browser.visibility == View.VISIBLE) showHome()
        else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::browser.isInitialized) browser.destroy()
        super.onDestroy()
    }
}
