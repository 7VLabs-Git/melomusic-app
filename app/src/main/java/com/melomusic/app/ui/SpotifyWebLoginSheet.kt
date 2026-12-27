// File: app/src/main/java/com/melomusic/app/ui/SpotifyWebLoginSheet.kt
// WebView login flow adapted from Echo Music (GPL-3.0, https://github.com/EchoMusicApp/Echo-Music)
// and Vivi Music (https://github.com/vivizzz007/vivi-music).
package com.melomusic.app.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Message
import android.view.MotionEvent
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.zIndex

private const val ECHO_SPOTIFY_LOGIN_URL =
    "https://accounts.spotify.com/login?continue=https%3A%2F%2Fopen.spotify.com%2F"

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun SpotifyWebLoginOverlay(
    onSessionCaptured: (spDc: String, spKey: String) -> Unit,
    onDismiss: () -> Unit
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var hasCaptured by remember { mutableStateOf(false) }
    var isLoadingPage by remember { mutableStateOf(true) }
    var pageError by remember { mutableStateOf<String?>(null) }

    fun readSpotifyCookieMap(currentUrl: String?): Map<String, String> {
        val cm = CookieManager.getInstance()
        val urls = linkedSetOf(
            "https://open.spotify.com",
            "https://accounts.spotify.com",
            "https://spotify.com"
        )
        runCatching {
            val uri = Uri.parse(currentUrl.orEmpty())
            val host = uri.host?.lowercase().orEmpty()
            if (host == "spotify.com" || host.endsWith(".spotify.com")) {
                val scheme = if (uri.scheme.equals("http", ignoreCase = true)) "http" else "https"
                urls.add("$scheme://$host")
            }
        }
        val map = linkedMapOf<String, String>()
        cm.flush()
        for (u in urls) {
            cm.getCookie(u)
                ?.split(";")
                ?.map(String::trim)
                ?.filter(String::isNotBlank)
                ?.forEach { part ->
                    val sep = part.indexOf('=')
                    if (sep <= 0) return@forEach
                    val k = part.substring(0, sep).trim()
                    val v = part.substring(sep + 1).trim()
                    if (k.isNotBlank()) map[k] = v
                }
        }
        return map
    }

    fun tryCaptureCookies(url: String?): Boolean {
        if (hasCaptured) return true
        val cookies = readSpotifyCookieMap(url)
        val spDc = cookies["sp_dc"].orEmpty()
        if (spDc.isBlank()) return false
        hasCaptured = true
        CookieManager.getInstance().flush()
        onSessionCaptured(spDc, cookies["sp_key"].orEmpty())
        return true
    }

    BackHandler {
        if (webViewRef?.canGoBack() == true) {
            webViewRef?.goBack()
        } else {
            onDismiss()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.apply {
                    stopLoading()
                    loadUrl("about:blank")
                    (parent as? ViewGroup)?.removeView(this)
                    destroy()
                }
            }
            webViewRef = null
        }
    }

    @Suppress("DEPRECATION")
    fun WebView.configureEchoWebSettings() {
        settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            loadsImagesAutomatically = true
            javaScriptCanOpenWindowsAutomatically = true
            setSupportMultipleWindows(true)
            allowFileAccess = false
            allowContentAccess = false
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            loadWithOverviewMode = true
            useWideViewPort = true
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            // Match installed WebView Chrome version and strip "; wv" marker
            val defaultUa = userAgentString ?: WebSettings.getDefaultUserAgent(context)
            userAgentString = defaultUa
                .replace("; wv", "")
                .replace(Regex("Version/\\d+\\.\\d+\\s*"), "")
        }
    }

    fun createLoginClient(): WebViewClient = object : WebViewClient() {
        private fun handleUrl(view: WebView, target: String?): Boolean {
            tryCaptureCookies(target)
            val url = target?.takeIf(String::isNotBlank) ?: return false
            val scheme = runCatching { Uri.parse(url).scheme?.lowercase() }.getOrNull()
            if (scheme == "https" || scheme == "http") return false
            val fallback = runCatching {
                Intent.parseUri(url, Intent.URI_INTENT_SCHEME)
                    .getStringExtra("browser_fallback_url")
            }.getOrNull()
            if (!fallback.isNullOrBlank()) {
                val fbScheme = runCatching { Uri.parse(fallback).scheme?.lowercase() }.getOrNull()
                if (fbScheme == "https" || fbScheme == "http") {
                    view.loadUrl(fallback)
                }
            }
            return true
        }

        override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean =
            handleUrl(view, request.url?.toString())

        @Deprecated("Deprecated in Java")
        override fun shouldOverrideUrlLoading(view: WebView, url: String?): Boolean =
            handleUrl(view, url)

        override fun onPageStarted(view: WebView, url: String?, favicon: Bitmap?) {
            isLoadingPage = true
            pageError = null
            tryCaptureCookies(url)
        }

        override fun onPageFinished(view: WebView, url: String?) {
            isLoadingPage = false
            tryCaptureCookies(url)
        }

        override fun onReceivedError(
            view: WebView?,
            request: WebResourceRequest?,
            error: WebResourceError?
        ) {
            if (request?.isForMainFrame == true) {
                isLoadingPage = false
                pageError = "Could not load Spotify login (${error?.description ?: "network error"})."
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f)
            .background(MeloTheme.colors.voidBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MeloTheme.colors.glassSurface)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = MeloTheme.colors.textPure
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Spotify Login",
                color = MeloTheme.colors.textPure,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF1ED760))
                    .clickable { tryCaptureCookies(webViewRef?.url) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Done",
                    color = Color(0xFF061209),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        if (isLoadingPage) {
            LinearProgressIndicator(
                color = Color(0xFF1ED760),
                trackColor = MeloTheme.colors.divider,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
            )
        }

        if (pageError != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MeloTheme.accentPrimary.copy(alpha = 0.14f))
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = pageError.orEmpty(),
                    color = MeloTheme.accentPrimary,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { ctx ->
                val container = FrameLayout(ctx)
                val cm = CookieManager.getInstance()
                cm.setAcceptCookie(true)

                val mainWebView = WebView(ctx).apply {
                    cm.setAcceptThirdPartyCookies(this, true)
                    configureEchoWebSettings()
                    webViewClient = createLoginClient()
                    setOnTouchListener { v, event ->
                        when (event.action) {
                            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE ->
                                v.parent?.requestDisallowInterceptTouchEvent(true)
                            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                                v.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        false
                    }
                }

                // Support Google / Facebook / Apple OAuth popup windows
                mainWebView.webChromeClient = object : WebChromeClient() {
                    override fun onCreateWindow(
                        view: WebView,
                        isDialog: Boolean,
                        isUserGesture: Boolean,
                        resultMsg: Message
                    ): Boolean {
                        for (i in container.childCount - 1 downTo 0) {
                            val child = container.getChildAt(i) as? WebView ?: continue
                            if (child !== mainWebView) {
                                runCatching {
                                    child.stopLoading()
                                    child.loadUrl("about:blank")
                                    container.removeView(child)
                                    child.destroy()
                                }
                            }
                        }
                        val popup = WebView(view.context).apply {
                            cm.setAcceptCookie(true)
                            cm.setAcceptThirdPartyCookies(this, true)
                            configureEchoWebSettings()
                            webViewClient = createLoginClient()
                        }
                        val transport = resultMsg.obj as? WebView.WebViewTransport ?: return false
                        container.addView(
                            popup,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                        popup.bringToFront()
                        popup.requestFocus()
                        webViewRef = popup
                        transport.webView = popup
                        resultMsg.sendToTarget()
                        return true
                    }

                    override fun onCloseWindow(window: WebView) {
                        runCatching {
                            window.stopLoading()
                            window.loadUrl("about:blank")
                            container.removeView(window)
                            window.destroy()
                        }
                        webViewRef = mainWebView
                    }
                }

                webViewRef = mainWebView
                container.addView(
                    mainWebView,
                    FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                )
                cm.removeAllCookies(null)
                cm.flush()
                mainWebView.loadUrl(ECHO_SPOTIFY_LOGIN_URL)
                container
            }
        )
    }
}
