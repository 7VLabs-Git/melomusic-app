// File: app/src/main/java/com/melomusic/app/ui/DownloadQualitySheet.kt
package com.melomusic.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.melomusic.app.data.Song

private val DlSheetBg = Color(0xFF0E0E14)
private val DlCardBg = Color(0xFF171720)
private val DlGold = Color(0xFFFFCD01)
private val DlCyan = Color(0xFF00E5FF)
private val DlEmerald = Color(0xFF00E676)
private val DlTextPure = Color(0xFFF7F8FA)
private val DlTextMuted = Color(0x99FFFFFF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadQualityModalSheet(
    song: Song,
    onDismiss: () -> Unit,
    onSelectQuality: (Int) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DlSheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Choose Download Quality",
                        color = DlTextPure,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${song.title} • ${song.artist}",
                        color = DlTextMuted,
                        fontSize = 12.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            QualityOptionRow(
                icon = Icons.Rounded.HighQuality,
                accent = DlGold,
                title = "Extreme • 320 kbps",
                subtitle = "Highest clarity AAC audio • Larger file size",
                badge = "BEST",
                onClick = { onSelectQuality(320) }
            )
            Spacer(Modifier.height(10.dp))
            QualityOptionRow(
                icon = Icons.Rounded.GraphicEq,
                accent = DlCyan,
                title = "High • 160 kbps",
                subtitle = "Crisp balanced sound • Recommended",
                badge = null,
                onClick = { onSelectQuality(160) }
            )
            Spacer(Modifier.height(10.dp))
            QualityOptionRow(
                icon = Icons.Rounded.DataSaverOn,
                accent = DlEmerald,
                title = "Data Saver • 96 kbps",
                subtitle = "Compact file • Fast download & low storage",
                badge = null,
                onClick = { onSelectQuality(96) }
            )
        }
    }
}

@Composable
private fun QualityOptionRow(
    icon: ImageVector,
    accent: Color,
    title: String,
    subtitle: String,
    badge: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(DlCardBg)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(accent.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    color = DlTextPure,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
                if (badge != null) {
                    Spacer(Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(accent.copy(alpha = 0.18f))
                            .padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            color = accent,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = DlTextMuted,
                fontSize = 12.sp
            )
        }
        Icon(
            imageVector = Icons.Rounded.Download,
            contentDescription = "Download",
            tint = accent,
            modifier = Modifier.size(20.dp)
        )
    }
}
