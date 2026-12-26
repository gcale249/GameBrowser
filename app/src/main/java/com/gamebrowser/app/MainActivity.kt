package com.gamebrowser.app

import android.annotation.SuppressLint
import android.app.PictureInPictureParams
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.ByteArrayInputStream
import android.util.Rational

class MainActivity : AppCompatActivity() {
    private lateinit var browser: WebView
    private lateinit var address: EditText
    private lateinit var home: LinearLayout
    private lateinit var header: TextView
    private lateinit var addressBar: LinearLayout
    private lateinit var settingsRow: LinearLayout
    private lateinit var controls: LinearLayout
    private var adBlockEnabled = true
    private var gameModeEnabled = false
    private val bg = Color.rgb(9, 11, 20)
    private val panel = Color.rgb(27, 32, 50)
    private val purple = Color.rgb(139, 92, 246)
    private val cyan = Color.rgb(34, 211, 238)

    private val blockedHosts = setOf(
        "doubleclick.net", "googlesyndication.com", "googleadservices.com",
        "adservice.google.com", "adnxs.com", "adform.net", " تبلیغ",
        "scorecardresearch.com", "zedo.com", "taboola.com", "outbrain.com",
        "amazon-adsystem.com", "criteo.com", "pubmatic.com", "openx.net",
        "rubiconproject.com", "casalemedia.com", "moatads.com", "adsrvr.org",
        "adroll.com", "branch.io"
    )
    private val blockedUrlParts = listOf(
        "/pagead/", "/adsystem/", "/advertising/", "doubleclick.",
        "googlesyndication.", "googleadservices.", "adservice."
    )

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bg
        window.navigationBarColor = bg
        adBlockEnabled = getPreferences(MODE_PRIVATE).getBoolean("ad_block", true)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
            setPadding(12, 8, 12, 8)
        }

        header = TextView(this).apply {
            text = "GAMEBROWSER  •  ИГРОВОЙ ИНТЕРНЕТ"
            textSize = 17f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            setPadding(4, 12, 4, 16)
        }
        root.addView(header, LinearLayout.LayoutParams(-1, -2))

        addressBar = LinearLayout(this).apply {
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
        addressBar.addView(address, LinearLayout.LayoutParams(0, 48, 1f))
        addressBar.addView(makeButton("ОТКРЫТЬ", cyan) { openAddress() },
            LinearLayout.LayoutParams(104, 48).apply { leftMargin = 6 })
        root.addView(addressBar)

        settingsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }
        settingsRow.addView(makeButton(adBlockLabel(), purple) { toggleAdBlock() },
            LinearLayout.LayoutParams(0, 42, 1f).apply { rightMargin = 5 })
        settingsRow.addView(makeButton("ИГРОВОЙ РЕЖИМ: ВЫКЛ", cyan) { toggleGameMode() },
            LinearLayout.LayoutParams(0, 42, 1f).apply { leftMargin = 5 })
        root.addView(settingsRow)

        browser = WebView(this).apply {
            setBackgroundColor(Color.WHITE)
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.javaScriptCanOpenWindowsAutomatically = false
            settings.setSupportMultipleWindows(false)
            webChromeClient = WebChromeClient()
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = false

                override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                    if (!adBlockEnabled) return super.shouldInterceptRequest(view, request)
                    val url = request?.url?.toString()?.lowercase() ?: return super.shouldInterceptRequest(view, request)
                    val host = request.url.host?.lowercase().orEmpty()
                    val blockedHost = blockedHosts.any { host == it || host.endsWith(".$it") }
                    val blockedUrl = blockedUrlParts.any { url.contains(it) }
                    return if (blockedHost || blockedUrl) {
                        WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                    } else {
                        super.shouldInterceptRequest(view, request)
                    }
                }

                override fun onPageStarted(view: WebView?, url: String?, favicon: android.graphics.Bitmap?) {
                    address.setText(url ?: "")
                }
            }
        }

        home = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(8, 20, 8, 20)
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

        controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 0)
        }
        val navItems = listOf(
            "НАЗАД" to { if (browser.canGoBack()) browser.goBack() },
            "ВПЕРЁД" to { if (browser.canGoForward()) browser.goForward() },
            "ДОМОЙ" to { showHome() },
            "ОБНОВИТЬ" to { if (browser.visibility == View.VISIBLE) browser.reload() },
            "ОКНО" to { enterFloatingWindow() }
        )
        navItems.forEachIndexed { index, item ->
            controls.addView(makeButton(item.first, if (index == 2) purple else cyan, item.second),
                LinearLayout.LayoutParams(0, 48, 1f).apply {
                    if (index > 0) leftMargin = 4
                })
        }
        root.addView(controls)
        setContentView(root)
    }

    private fun adBlockLabel() = if (adBlockEnabled) "БЛОКИРОВКА: ВКЛ" else "БЛОКИРОВКА: ВЫКЛ"

    private fun toggleAdBlock() {
        adBlockEnabled = !adBlockEnabled
        getPreferences(MODE_PRIVATE).edit().putBoolean("ad_block", adBlockEnabled).apply()
        settingsRow.getChildAt(0).let { (it as TextView).text = adBlockLabel() }
        Toast.makeText(this, if (adBlockEnabled) "Блокировка рекламы включена" else "Блокировка рекламы выключена", Toast.LENGTH_SHORT).show()
        if (browser.visibility == View.VISIBLE) browser.reload()
    }

    private fun toggleGameMode() {
        gameModeEnabled = !gameModeEnabled
        if (gameModeEnabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            browser.setLayerType(View.LAYER_TYPE_HARDWARE, null)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            browser.setLayerType(View.LAYER_TYPE_NONE, null)
        }
        (settingsRow.getChildAt(1) as TextView).text =
            if (gameModeEnabled) "ИГРОВОЙ РЕЖИМ: ВКЛ" else "ИГРОВОЙ РЕЖИМ: ВЫКЛ"
        Toast.makeText(this,
            if (gameModeEnabled) "Экран не будет гаснуть во время работы браузера" else "Обычный режим",
            Toast.LENGTH_SHORT).show()
    }

    private fun enterFloatingWindow() {
        if (browser.visibility != View.VISIBLE) {
            Toast.makeText(this, "Сначала открой сайт", Toast.LENGTH_SHORT).show()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)) {
            val params = PictureInPictureParams.Builder()
                .setAspectRatio(Rational(16, 9))
                .build()
            enterPictureInPictureMode(params)
        } else {
            Toast.makeText(this, "Плавающее окно не поддерживается этой версией Android", Toast.LENGTH_LONG).show()
        }
    }

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        val visibility = if (isInPictureInPictureMode) View.GONE else View.VISIBLE
        header.visibility = visibility
        addressBar.visibility = visibility
        settingsRow.visibility = visibility
        controls.visibility = visibility
        if (isInPictureInPictureMode) {
            home.visibility = View.GONE
            browser.visibility = View.VISIBLE
        }
    }

    private fun makeButton(label: String, color: Int, action: () -> Unit): TextView =
        TextView(this).apply {
            text = label
            textSize = 11f
            setTextColor(if (color == cyan) Color.rgb(5, 20, 30) else Color.WHITE)
            gravity = Gravity.CENTER
            includeFontPadding = true
            minHeight = 0
            setPadding(6, 6, 6, 6)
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
        if (gameModeEnabled) window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (::browser.isInitialized) browser.destroy()
        super.onDestroy()
    }
}
