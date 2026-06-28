package com.example.fyp.activity

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.fyp.R
import com.example.fyp.api.ApiClient

class LiveFeedActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var txtCameraName: TextView
    private lateinit var txtStatus: TextView
    private lateinit var txtTime: TextView
    private lateinit var btnBack: ImageView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_live_feed)

        webView = findViewById(R.id.webViewFeed)
        txtCameraName = findViewById(R.id.txtCameraName)
        txtStatus = findViewById(R.id.txtStatus)
        txtTime = findViewById(R.id.txtTime)
        btnBack = findViewById(R.id.btnBack)

        btnBack.setOnClickListener {
            finish()
        }

        val name = intent.getStringExtra("camera_name") ?: "Unknown"
        val location = intent.getStringExtra("camera_location") ?: "Unknown"
        val status = intent.getStringExtra("camera_status") ?: "UNKNOWN"
        val time = intent.getStringExtra("camera_time") ?: ""

        val liveUrl = intent.getStringExtra("camera_url")
            ?: intent.getStringExtra("camera_image")
            ?: ""

        txtCameraName.text = "$name - $location"
        txtStatus.text = status
        txtTime.text = time

        loadLiveStream(
            webView = webView,
            liveUrl = liveUrl
        )
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadLiveStream(webView: WebView, liveUrl: String) {
        webView.setBackgroundColor(Color.BLACK)

        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.loadWithOverviewMode = true
        webView.settings.useWideViewPort = true
        webView.settings.mediaPlaybackRequiresUserGesture = false
        webView.settings.cacheMode = WebSettings.LOAD_NO_CACHE
        webView.settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        webView.settings.blockNetworkImage = false
        webView.settings.blockNetworkLoads = false
        webView.settings.builtInZoomControls = false
        webView.settings.displayZoomControls = false

        webView.webViewClient = WebViewClient()
        webView.webChromeClient = WebChromeClient()

        if (liveUrl.isBlank()) {
            webView.loadDataWithBaseURL(
                ApiClient.BASE_URL,
                getPlaceholderHtml("Camera not connected"),
                "text/html",
                "UTF-8",
                null
            )
            return
        }

        if (liveUrl.startsWith("rtsp://", ignoreCase = true)) {
            webView.loadDataWithBaseURL(
                ApiClient.BASE_URL,
                getPlaceholderHtml("RTSP stream cannot play directly in WebView"),
                "text/html",
                "UTF-8",
                null
            )
            return
        }

        val safeUrl = escapeHtml(liveUrl)

        val html = """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100%;
                        height: 100%;
                        background: #000000;
                        overflow: hidden;
                    }
                    .camera-box {
                        width: 100vw;
                        height: 100vh;
                        background: #000000;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                    }
                    img {
                        width: 100%;
                        height: 100%;
                        object-fit: contain;
                        background: #000000;
                    }
                    .msg {
                        color: white;
                        font-family: sans-serif;
                        font-size: 15px;
                        text-align: center;
                        padding: 12px;
                    }
                </style>
            </head>
            <body>
                <div class="camera-box">
                    <img src="$safeUrl" onerror="document.body.innerHTML='<div class=&quot;camera-box&quot;><div class=&quot;msg&quot;>Live stream not reachable<br>Check IP Webcam app, same WiFi, IP and port</div></div>';" />
                </div>
            </body>
            </html>
        """.trimIndent()

        webView.loadDataWithBaseURL(
            liveUrl,
            html,
            "text/html",
            "UTF-8",
            null
        )
    }

    private fun getPlaceholderHtml(message: String): String {
        val safeMessage = escapeHtml(message)

        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <style>
                    html, body {
                        margin: 0;
                        padding: 0;
                        width: 100%;
                        height: 100%;
                        background: #000000;
                        overflow: hidden;
                        font-family: sans-serif;
                    }
                    .box {
                        width: 100vw;
                        height: 100vh;
                        display: flex;
                        align-items: center;
                        justify-content: center;
                        color: #ffffff;
                        font-size: 15px;
                        text-align: center;
                        padding: 12px;
                        box-sizing: border-box;
                    }
                </style>
            </head>
            <body>
                <div class="box">$safeMessage</div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun escapeHtml(value: String): String {
        return value
            .replace("&", "&amp;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }

    override fun onDestroy() {
        try {
            webView.loadUrl("about:blank")
            webView.stopLoading()
            webView.destroy()
        } catch (_: Exception) {
        }

        super.onDestroy()
    }
}