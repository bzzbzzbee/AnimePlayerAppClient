package com.example.myapplication.ui.auth // Укажите ваш актуальный пакет

import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.myapplication.presentation.auth.AuthViewModel
import com.example.myapplication.presentation.auth.AuthViewModel.Intent

@Composable
fun AuthScreen(viewModel: AuthViewModel) {
    val viewState by viewModel.state.collectAsState()
    var isWebPageLoading by remember { mutableStateOf(true) }

    // ТУЛБАР ПОЛНОСТЬЮ УДАЛЕН. WebView теперь царит на всем экране от края до края!
    Box(modifier = Modifier.fillMaxSize()) {

        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                            isWebPageLoading = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            isWebPageLoading = false

                            url?.let { currentUrl ->
                                if (currentUrl.contains("oauth/authorize/")) {
                                    view?.evaluateJavascript(
                                        "(document.getElementById('authorization_code') || document.getElementsByTagName('code')).innerText"
                                    ) { code ->
                                        val cleanCode = code?.replace("\"", "")?.trim()
                                        if (!cleanCode.isNullOrEmpty() && cleanCode != "null") {
                                            viewModel.onIntent(Intent.OnCodeReceived(cleanCode))
                                        }
                                    }
                                }
                            }
                        }

                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                            val url = request?.url?.toString() ?: return false
                            if (url.contains("code=")) {
                                val code = url.substringAfter("code=").substringBefore("&")
                                viewModel.onIntent(Intent.OnCodeReceived(code))
                                return true
                            }
                            return false
                        }
                    }
                    loadUrl(viewState.authUrl)
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        if (isWebPageLoading || viewState.isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter))
        }

        viewState.error?.let { error ->
            Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
        }
    }
}
