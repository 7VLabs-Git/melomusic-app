// File: app/src/main/java/com/melomusic/app/ui/ArtistDetailScene.kt
package com.melomusic.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.melomusic.app.data.ArtistAlbumItem
import com.melomusic.app.data.ArtistDetailData
import com.melomusic.app.data.JioSaavnRepository
import com.melomusic.app.data.SimilarArtistItem
import com.melomusic.app.data.Song
import kotlinx.coroutines.launch

private val ArtistVoid: Color @Composable get() = MeloTheme.colors.voidBg
private val ArtistCard: Color @Composable get() = MeloTheme.colors.cardSurface
private val ArtistGold: Color @Composable get() = MeloTheme.accentGold
private val ArtistPure: Color @Composable get() = MeloTheme.colors.textPure
private val ArtistMuted: Color @Composable get() = MeloTheme.colors.textMuted

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun ArtistDetailScene(
    artistName: String,
    repo: JioSaavnRepository,
    onBack: () -> Unit,
    onPlay: (Song, List<Song>) -> Unit,
    onSongOptions: (Song) -> Unit,
    onOpenArtist: (String) -> Unit = {},
    onOpenAlbum: (String, String, List<Song>) -> Unit = { _, _, songs ->
        if (songs.isNotEmpty()) onPlay(songs.first(), songs)
    }
) {
    var data by remember(artistName) { mutableStateOf<ArtistDetailData?>(null) }
    var isLoading by remember(artistName) { mutableStateOf(true) }
    var isAlbumLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(artistName) {
        isLoading = true
        data = repo.fetchArtistDetails(artistName)
        isLoading = false
    }

    val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ArtistVoid)
    ) {
        if (isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = ArtistGold)
            }
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .padding(top = topPadding + 10.dp, start = 14.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = "Back",
                    tint = ArtistPure,
                    modifier = Modifier.size(18.dp)
                )
            }
            return@Box
        }

        val artistData = data ?: ArtistDetailData(
            name = artistName,
            imageUrl = "",
            subtitle = "Artist",
            topSongs = emptyList(),
            albums = emptyList()
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 170.dp)
        ) {
            // Full-bleed Artist Hero Header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                ) {
                    if (artistData.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = artistData.imageUrl,
                            contentDescription = artistData.name,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            when {
                                                MeloTheme.isSpidey -> Color(0xFF360B18)
                                                MeloTheme.isSakura -> Color(0xFFFFB6D2)
                                                MeloTheme.isLight -> Color(0xFF7B5CFF).copy(alpha = 0.28f)
                                                else -> Color(0xFF282042)
                                            },
                                            ArtistVoid
                                        )
                                    )
                                )
                        )
                    }

                    // Smooth bottom fade into pure black
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color.Black.copy(alpha = 0.35f),
                                    0.42f to Color.Transparent,
                                    0.72f to ArtistVoid.copy(alpha = 0.72f),
                                    1.0f to ArtistVoid
                                )
                            )
                    )

                    // Back Button
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .padding(top = topPadding + 10.dp, start = 14.dp)
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ArrowBackIosNew,
                            contentDescription = "Back",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Artist Title & Details
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = artistData.name,
                            color = if (MeloTheme.isLight && artistData.imageUrl.isBlank()) ArtistPure else Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = artistData.subtitle.ifBlank { "Artist" },
                            color = ArtistMuted,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Action Buttons (Play Top / Shuffle)
            if (artistData.topSongs.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { onPlay(artistData.topSongs.first(), artistData.topSongs) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArtistGold,
                                contentColor = Color.Black
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Play Top", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        }
                        Button(
                            onClick = {
                                val shuffled = artistData.topSongs.shuffled()
                                onPlay(shuffled.first(), shuffled)
                            },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ArtistCard,
                                contentColor = ArtistPure
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Shuffle", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                }
            }

            // Top Songs Section (capped at 20, grouped 5 per horizontal column)
            val topTwenty = artistData.topSongs.take(20)
            if (topTwenty.isNotEmpty()) {
                item {
                    Text(
                        text = "Top Songs",
                        color = ArtistPure,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                    )
                    val pages = remember(topTwenty) { topTwenty.chunked(5) }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(pages) { pageIndex, columnSongs ->
                            Column(
                                modifier = Modifier.width(308.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                columnSongs.forEachIndexed { rowIndex, song ->
                                    val globalIndex = pageIndex * 5 + rowIndex + 1
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(ArtistCard)
                                            .combinedClickable(
                                                onClick = { onPlay(song, topTwenty) },
                                                onLongClick = { onSongOptions(song) }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$globalIndex",
                                            color = ArtistMuted,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.width(22.dp)
                                        )
                                        AsyncImage(
                                            model = song.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(MeloTheme.colors.cardSurfaceElevated)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = song.title,
                                                color = ArtistPure,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = if (song.album.isNotBlank() && !song.album.equals("Single", ignoreCase = true)) {
                                                    song.album
                                                } else {
                                                    song.artist
                                                },
                                                color = ArtistMuted,
                                                fontSize = 11.5.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = { onSongOptions(song) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MoreVert,
                                                contentDescription = "Options",
                                                tint = ArtistMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No tracks found for ${artistData.name}",
                            color = ArtistMuted,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            // Albums Section
            if (artistData.albums.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "Albums",
                        color = ArtistPure,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                    )
                    ReleaseHorizontalRow(
                        items = artistData.albums,
                        enabled = !isAlbumLoading,
                        onClick = { album ->
                            scope.launch {
                                isAlbumLoading = true
                                val albumSongs = if (album.id.isNotBlank()) {
                                    repo.fetchAlbumTracksById(album.id, artistData.name)
                                } else {
                                    repo.searchSongsUnified("${album.title} ${artistData.name}")
                                }
                                isAlbumLoading = false
                                if (albumSongs.isNotEmpty()) {
                                    onOpenAlbum(album.title, album.imageUrl, albumSongs)
                                }
                            }
                        }
                    )
                }
            }

            // Singles & EPs Section
            if (artistData.singlesAndEps.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(22.dp))
                    Text(
                        text = "Singles & EPs",
                        color = ArtistPure,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                    )
                    ReleaseHorizontalRow(
                        items = artistData.singlesAndEps,
                        enabled = !isAlbumLoading,
                        onClick = { release ->
                            scope.launch {
                                isAlbumLoading = true
                                val releaseSongs = if (release.id.isNotBlank()) {
                                    repo.fetchAlbumTracksById(release.id, artistData.name)
                                } else {
                                    repo.searchSongsUnified("${release.title} ${artistData.name}")
                                }
                                isAlbumLoading = false
                                if (releaseSongs.isNotEmpty()) {
                                    onOpenAlbum(release.title, release.imageUrl, releaseSongs)
                                }
                            }
                        }
                    )
                }
            }

            // Similar Artists Section (up to 10 horizontally)
            val similarList = artistData.similarArtists.take(10)
            if (similarList.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = "Similar Artists",
                        color = ArtistPure,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 10.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 22.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(similarList) { sim: SimilarArtistItem ->
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .clickable { onOpenArtist(sim.name) }
                                    .padding(vertical = 4.dp, horizontal = 2.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = sim.imageUrl,
                                    contentDescription = sim.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(82.dp)
                                        .clip(CircleShape)
                                        .background(ArtistCard)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = sim.name,
                                    color = ArtistPure,
                                    fontSize = 12.5.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // About Artist Section
            if (artistData.about.isNotBlank()) {
                item {
                    Spacer(Modifier.height(24.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(ArtistCard)
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "About ${artistData.name}",
                            color = ArtistPure,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = artistData.about,
                            color = ArtistMuted,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseHorizontalRow(
    items: List<ArtistAlbumItem>,
    enabled: Boolean,
    onClick: (ArtistAlbumItem) -> Unit
) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 22.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(items) { release ->
            Column(
                modifier = Modifier
                    .width(142.dp)
                    .clickable(enabled = enabled) { onClick(release) }
                    .padding(bottom = 6.dp)
            ) {
                AsyncImage(
                    model = release.imageUrl,
                    contentDescription = release.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(142.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(ArtistCard)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = release.title,
                    color = ArtistPure,
                    fontSize = 13.5.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (release.year.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = release.year,
                        color = ArtistMuted,
                        fontSize = 11.5.sp,
                        lineHeight = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
