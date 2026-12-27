// File: app/src/main/java/com/melomusic/app/ui/YouTubeMusicLoginSheet.kt
package com.melomusic.app.ui

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView

private const val YTM_LOGIN_URL =
    "https://accounts.google.com/ServiceLogin?service=youtube&continue=https%3A%2F%2Fmusic.youtube.com%2F"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeMusicLoginOverlay(
    onCookiesCaptured: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var hasCaptured by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MeloTheme.colors.voidBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Minimal top bar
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
                text = "YouTube Music",
                color = MeloTheme.colors.textPure,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFFFF0000))
                    .clickable {
                        val cookies = CookieManager.getInstance().getCookie("https://music.youtube.com/").orEmpty()
                        if (cookies.contains("SAPISID=") || cookies.contains("__Secure-3PAPISID=")) {
                            hasCaptured = true
                            onCookiesCaptured(cookies)
                        }
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "Done",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.databaseEnabled = true
                    // Remove "wv" marker so Google Sign-In works cleanly
                    settings.userAgentString = settings.userAgentString
                        .replace("; wv", "")
                        .replace("Version/4.0 ", "")

                    val cm = CookieManager.getInstance()
                    cm.setAcceptCookie(true)
                    cm.setAcceptThirdPartyCookies(this, true)

                    webViewClient = object : WebViewClient() {
                        override fun shouldOverrideUrlLoading(
                            view: WebView?,
                            request: WebResourceRequest?
                        ): Boolean = false

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                            if (hasCaptured) return
                            val cur = url.orEmpty()
                            if (cur.startsWith("https://music.youtube.com")) {
                                val cookies = CookieManager.getInstance()
                                    .getCookie("https://music.youtube.com/")
                                    .orEmpty()
                                if (cookies.contains("SAPISID=") || cookies.contains("__Secure-3PAPISID=")) {
                                    hasCaptured = true
                                    onCookiesCaptured(cookies)
                                }
                            }
                        }
                    }
                    loadUrl(YTM_LOGIN_URL)
                }
            }
        )
    }
}
