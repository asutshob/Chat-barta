package com.example

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

class MainActivity : ComponentActivity() {
  @SuppressLint("SetJavaScriptEnabled")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        AndroidView(
          factory = { context ->
            WebView(context).apply {
              settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                databaseEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
              }
              webViewClient = WebViewClient()
              
              // Retrieve API key safely from BuildConfig via Reflection
              val apiKey = try {
                val buildConfigClass = Class.forName("com.example.BuildConfig")
                val field = buildConfigClass.getField("GEMINI_API_KEY")
                field.get(null) as? String ?: ""
              } catch (e: Exception) {
                ""
              }

              addJavascriptInterface(
                object {
                  @JavascriptInterface
                  fun getGeminiApiKey(): String = apiKey
                },
                "AndroidInterface"
              )

              loadUrl("file:///android_asset/index.html")
            }
          },
          modifier = Modifier.fillMaxSize()
        )
      }
    }
  }
}
