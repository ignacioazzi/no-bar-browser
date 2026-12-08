package com.nobar.browser

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var btnBack: ImageButton
    private lateinit var btnForward: ImageButton
    private lateinit var btnRefresh: ImageButton
    private lateinit var progressBar: ProgressBar

    private val DEFAULT_URL = "about:blank"

    // Distraction blocklist: each domain also covers its subdomains
    private val BLOCKED = listOf(
        "x.com", "twitter.com", "youtube.com", "youtu.be", "reddit.com", "redd.it"
    )

    private fun isBlocked(url: String): Boolean {
        val host = Uri.parse(url).host?.lowercase()?.trimEnd('.') ?: return false
        return BLOCKED.any { host == it || host.endsWith(".$it") }
    }

    private fun open(url: String) {
        if (isBlocked(url)) showBlocked() else webView.loadUrl(url)
    }

    private fun showBlocked() {
        Toast.makeText(this, "Blocked", Toast.LENGTH_SHORT).show()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Go edge-to-edge
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT

        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webview)
        btnBack = findViewById(R.id.btn_back)
        btnForward = findViewById(R.id.btn_forward)
        btnRefresh = findViewById(R.id.btn_refresh)
        progressBar = findViewById(R.id.progress_bar)

        setupWebView()
        setupButtons()

        val url = intent?.data?.toString() ?: DEFAULT_URL
        if (url != DEFAULT_URL) {
            open(url)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            builtInZoomControls = true
            displayZoomControls = false
            setSupportZoom(true)
            mediaPlaybackRequiresUserGesture = false
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                open(request.url.toString())
                return true
            }

            // Catches redirects, back/forward and in-page navigation
            override fun doUpdateVisitedHistory(view: WebView, url: String, isReload: Boolean) {
                if (isBlocked(url)) {
                    view.stopLoading()
                    view.loadUrl("about:blank")
                    showBlocked()
                }
                updateNavButtons()
            }

            override fun onPageFinished(view: WebView, url: String?) {
                updateNavButtons()
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
                updateNavButtons()
            }
        }
    }

    private fun setupButtons() {
        btnBack.setOnClickListener {
            if (webView.canGoBack()) webView.goBack()
            else finish()
        }

        btnForward.setOnClickListener {
            if (webView.canGoForward()) webView.goForward()
        }

        btnRefresh.setOnClickListener {
            webView.reload()
        }
    }

    private fun updateNavButtons() {
        btnBack.alpha = if (webView.canGoBack()) 1.0f else 0.35f
        btnBack.isEnabled = webView.canGoBack()
        btnForward.alpha = if (webView.canGoForward()) 1.0f else 0.35f
        btnForward.isEnabled = webView.canGoForward()
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        intent?.data?.toString()?.let { open(it) }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }
}
