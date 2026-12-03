package com.rishka.raspisanie9a

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.parseColor("#071327")
        window.navigationBarColor = Color.parseColor("#071327")

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#071327"))
            webViewClient = WebViewClient()
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.useWideViewPort = true
            settings.loadWithOverviewMode = true
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        // Обновляем виджет на рабочем столе при входе в приложение
        ScheduleWidgetProvider.updateAllWidgets(this)
    }

    override fun onResume() {
        super.onResume()
        ScheduleWidgetProvider.updateAllWidgets(this)
    }
}
