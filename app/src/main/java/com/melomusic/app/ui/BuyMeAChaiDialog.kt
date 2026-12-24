// File: app/src/main/java/com/melomusic/app/ui/BuyMeAChaiDialog.kt
package com.melomusic.app.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.melomusic.app.R

private val ChaiCardTop: Color @Composable get() = when {
    MeloTheme.isSpidey -> Color(0xFF1F0C18)
    MeloTheme.isSakura -> Color(0xFFFFE5F0)
    MeloTheme.isLight -> Color(0xFFFFF8F2)
    else -> Color(0xFF211815)
}
private val ChaiCardBottom: Color @Composable get() = when {
    MeloTheme.isSpidey -> Color(0xFF090E1E)
    MeloTheme.isSakura -> Color(0xFFFFF8FB)
    MeloTheme.isLight -> Color(0xFFFFFFFF)
    else -> Color(0xFF100E14)
}
private val ChaiWarmCream: Color @Composable get() = when {
    MeloTheme.isSpidey -> Color(0xFFFFDDE0)
    MeloTheme.isSakura -> Color(0xFF6B1D42)
    MeloTheme.isLight -> Color(0xFF4E2A12)
    else -> Color(0xFFFFE0B2)
}
private val ChaiGold: Color @Composable get() = when {
    MeloTheme.isSpidey -> Color(0xFFE62429)
    MeloTheme.isSakura -> Color(0xFFE05288)
    else -> Color(0xFFFFCD01)
}
private val ChaiRose = Color(0xFFFF80AB)
private val ChaiTextPure: Color @Composable get() = when {
    MeloTheme.isSpidey -> Color(0xFFF7F9FF)
    MeloTheme.isSakura -> Color(0xFF3A1426)
    MeloTheme.isLight -> Color(0xFF1D1614)
    else -> Color(0xFFFDF8F5)
}
private val ChaiTextMuted: Color @Composable get() = when {
    MeloTheme.isSpidey -> Color(0xFFB4BFDD)
    MeloTheme.isSakura -> Color(0xFF7B445E)
    MeloTheme.isLight -> Color(0xFF5A4E4A)
    else -> Color(0xC4FFFFFF)
}

@Composable
fun BuyMeAChaiDialog(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    if (!visible) return
    val context = LocalContext.current

    fun launchUpiPayment() {
        val upiUri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", "kumarayush7070-1@oksbi")
            .appendQueryParameter("pn", "Ayush Kumar")
            .appendQueryParameter("tn", "Chai for Melo Music")
            .appendQueryParameter("am", "10.00")
            .appendQueryParameter("cu", "INR")
            .build()
        val intent = Intent(Intent.ACTION_VIEW, upiUri)
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Pay ₹10 via UPI"))
        }.onFailure {
            Toast.makeText(
                context,
                "No UPI app found on this device.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        // Full-screen dim scrim: tapping anywhere outside the card dismisses the popup
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MeloTheme.colors.scrim)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn() + scaleIn(
                    initialScale = 0.88f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ),
                exit = fadeOut() + scaleOut(targetScale = 0.90f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 380.dp)
                        // Consume clicks inside the card so tapping the card doesn't dismiss it
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    contentAlignment = Alignment.TopCenter
                ) {
                    // Main wholesome card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 48.dp)
                            .shadow(
                                elevation = 28.dp,
                                shape = RoundedCornerShape(30.dp),
                                ambientColor = ChaiGold.copy(alpha = 0.25f),
                                spotColor = ChaiRose.copy(alpha = 0.25f)
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(ChaiCardTop, ChaiCardBottom)
                                )
                            )
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 22.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top row with X close button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(MeloTheme.colors.glassSurface)
                                    .clickable(onClick = onDismiss),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = ChaiTextPure,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // Cute Panda badge + Title
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.chai_panda),
                                contentDescription = "Cute Panda",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Buy me a Chai ☕",
                                color = ChaiWarmCream,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        // Warm heartfelt message
                        Text(
                            text = "Hey, you! ❤️\n\n" +
                                "If my little creation made your day a bit easier, consider buying me a chai. Every little bit of support keeps my dreams brewing and my code running. ☕\n\n" +
                                "No pressure, just lots of love. Thank you for being here! 💗",
                            color = ChaiTextMuted,
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center
                        )

                        Spacer(Modifier.height(20.dp))

                        // Direct 1-tap UPI Deep Link CTA
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(25.dp))
                                .background(ChaiGold)
                                .clickable { launchUpiPayment() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Treat me to a ₹10 chai ☕",
                                color = if (MeloTheme.isSakura || MeloTheme.isSpidey) Color.White else Color(0xFF0A0807),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        Spacer(Modifier.height(8.dp))
                    }

                    // Cute Panda Cutout peeking over the top edge of the card
                    Image(
                        painter = painterResource(id = R.drawable.chai_panda_cutout),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .size(96.dp)
                            .align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}
