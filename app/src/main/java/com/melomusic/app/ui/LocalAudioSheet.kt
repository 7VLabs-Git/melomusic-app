package com.melomusic.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.melomusic.app.data.LocalAudioScanner
import com.melomusic.app.data.LocalAudioTrack
import com.melomusic.app.data.Song
import kotlinx.coroutines.launch

private val LocalBg: Color @Composable get() = MeloTheme.colors.sheetBg
private val LocalCard: Color @Composable get() = MeloTheme.colors.cardSurfaceElevated
private val LocalGold: Color @Composable get() = MeloTheme.accentGold
private val LocalCyan = Color(0xFF00E5FF)
private val LocalPure: Color @Composable get() = MeloTheme.colors.textPure
private val LocalMuted: Color @Composable get() = MeloTheme.colors.textMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LocalAudioModalSheet(
    onDismiss: () -> Unit,
    onPlayTrack: (Song, List<Song>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var hasPermission by remember { mutableStateOf(LocalAudioScanner.hasAudioPermission(context)) }
    var isScanning by remember { mutableStateOf(false) }
    var tracks by remember { mutableStateOf<List<LocalAudioTrack>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }

    fun triggerScan() {
        if (isScanning || !LocalAudioScanner.hasAudioPermission(context)) return
        isScanning = true
        scope.launch {
            tracks = LocalAudioScanner.scanDeviceAudio(context)
            isScanning = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
        if (granted) triggerScan()
    }

    LaunchedEffect(hasPermission) {
        if (hasPermission && tracks.isEmpty()) {
            triggerScan()
        }
    }

    val filteredTracks = remember(tracks, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) tracks
        else tracks.filter {
            it.song.title.contains(q, ignoreCase = true) ||
                it.song.artist.contains(q, ignoreCase = true) ||
                it.formatLabel.contains(q, ignoreCase = true) ||
                it.folderLabel.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = LocalBg,
        contentColor = LocalPure
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(LocalGold.copy(alpha = 0.24f), LocalCyan.copy(alpha = 0.16f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = LocalGold,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "On This Device",
                            color = LocalPure,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasPermission) {
                                "${tracks.size} local tracks"
                            } else {
                                "Music & Downloads audio scanner"
                            },
                            color = LocalMuted,
                            fontSize = 12.sp
                        )
                    }
                }

                if (hasPermission) {
                    val spin = if (isScanning) {
                        val inf = rememberInfiniteTransition(label = "scan_spin")
                        val deg by inf.animateFloat(
                            initialValue = 0f,
                            targetValue = 360f,
                            animationSpec = infiniteRepeatable(
                                tween(900, easing = LinearEasing),
                                RepeatMode.Restart
                            ),
                            label = "scan_deg"
                        )
                        deg
                    } else 0f

                    IconButton(
                        onClick = { if (!isScanning) triggerScan() },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(LocalCard)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Rescan",
                            tint = LocalGold,
                            modifier = Modifier
                                .size(20.dp)
                                .rotate(spin)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (!hasPermission) {
                // Permission Prompt Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(LocalCard)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(LocalGold.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AudioFile,
                            contentDescription = null,
                            tint = LocalGold,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Scan your local music",
                        color = LocalPure,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Allow audio access to scan Music/ and Downloads/ for audio files.",
                        color = LocalMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(
                        onClick = {
                            permissionLauncher.launch(LocalAudioScanner.requiredAudioPermission())
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LocalGold,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Allow Audio Access", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                    }
                }
            } else {
                // Search Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(LocalCard)
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = LocalMuted,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        textStyle = TextStyle(color = LocalPure, fontSize = 14.sp),
                        cursorBrush = SolidColor(LocalGold),
                        modifier = Modifier.weight(1f),
                        decorationBox = { inner ->
                            if (searchQuery.isEmpty()) {
                                Text("Search local tracks…", color = LocalMuted, fontSize = 14.sp)
                            } else {
                                inner()
                            }
                        }
                    )
                }

                if (filteredTracks.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val songs = filteredTracks.map { it.song }
                                onPlayTrack(songs.first(), songs)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LocalGold,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play All", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                        }
                        Button(
                            onClick = {
                                val songs = filteredTracks.map { it.song }.shuffled()
                                onPlayTrack(songs.first(), songs)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = LocalCard,
                                contentColor = LocalPure
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(17.dp), tint = LocalCyan)
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle", fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                if (isScanning && tracks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = LocalGold)
                    }
                } else if (filteredTracks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (tracks.isEmpty()) "No local audio files found in Music/ or Downloads/"
                            else "No matching local tracks",
                            color = LocalMuted,
                            fontSize = 13.5.sp
                        )
                    }
                } else {
                    val queueSongs = remember(filteredTracks) { filteredTracks.map { it.song } }
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(filteredTracks, key = { it.song.id }) { item ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(LocalCard)
                                    .clickable {
                                        onPlayTrack(item.song, queueSongs)
                                        onDismiss()
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MeloTheme.colors.cardSurfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MusicNote,
                                        contentDescription = null,
                                        tint = LocalGold.copy(alpha = 0.7f),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    AsyncImage(
                                        model = item.song.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                Spacer(Modifier.width(12.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.song.title,
                                        color = LocalPure,
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${item.song.artist} • ${item.folderLabel}",
                                        color = LocalMuted,
                                        fontSize = 12.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Column(horizontalAlignment = Alignment.End) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(LocalGold.copy(alpha = 0.14f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = item.formatLabel,
                                            color = LocalGold,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    val secs = item.song.durationText.toLongOrNull() ?: 0L
                                    Text(
                                        text = "%d:%02d".format(secs / 60L, secs % 60L),
                                        color = LocalMuted,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
