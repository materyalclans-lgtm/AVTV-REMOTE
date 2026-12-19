package com.bgg.avize

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.InetAddress

class MainActivity : Activity() {
    private lateinit var web: WebView

    class Bridge {
        // Wake-on-LAN: TV'yi ağdan açar (mac: AA:BB:CC:DD:EE:FF)
        @JavascriptInterface
        fun wol(mac: String) {
            Thread {
                try {
                    val m = mac.split(":", "-").map { it.toInt(16).toByte() }.toByteArray()
                    if (m.size != 6) return@Thread
                    val data = ByteArray(6) { 0xFF.toByte() } + (1..16).flatMap { m.toList() }.toByteArray()
                    DatagramSocket().use { s ->
                        s.broadcast = true
                        s.send(DatagramPacket(data, data.size, InetAddress.getByName("255.255.255.255"), 9))
                    }
                } catch (_: Exception) {}
            }.start()
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#14110F"))
        web.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        web.addJavascriptInterface(Bridge(), "Android")
        web.webViewClient = WebViewClient()
        setContentView(web)
        web.loadUrl("file:///android_asset/index.html")
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
