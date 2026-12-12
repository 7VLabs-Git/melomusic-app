package com.melomusic.app.data

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class LocalAudioTrack(
    val song: Song,
    val formatLabel: String,
    val folderLabel: String
)

object LocalAudioScanner {

    fun requiredAudioPermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun hasAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            requiredAudioPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun scanDeviceAudio(context: Context): List<LocalAudioTrack> = withContext(Dispatchers.IO) {
        if (!hasAudioPermission(context)) return@withContext emptyList()

        val tracks = mutableListOf<LocalAudioTrack>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val pathColName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.RELATIVE_PATH
        } else {
            MediaStore.Audio.Media.DATA
        }
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            pathColName
        )

        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        val allowedExts = setOf("mp3", "flac", "m4a", "aac", "wav", "ogg", "opus")

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                val dataCol = cursor.getColumnIndex(pathColName)

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val displayName = cursor.getString(nameCol).orEmpty()
                    val filePath = if (dataCol >= 0) cursor.getString(dataCol).orEmpty() else ""
                    val ext = displayName.substringAfterLast('.', "").lowercase()
                    val mime = cursor.getString(mimeCol).orEmpty().lowercase()

                    val isAudioFile = ext in allowedExts || mime.startsWith("audio/")
                    if (!isAudioFile) continue

                    val durationMs = cursor.getLong(durationCol)
                    if (durationMs < 15_000L) continue // Skip short UI/notification clips

                    val rawTitle = cursor.getString(titleCol).orEmpty().trim()
                    val title = rawTitle.ifBlank { displayName.substringBeforeLast('.') }
                    val rawArtist = cursor.getString(artistCol).orEmpty().trim()
                    val artist = if (rawArtist.isBlank() || rawArtist == "<unknown>") "Local Artist" else rawArtist
                    val album = cursor.getString(albumCol).orEmpty().trim()
                    val albumId = cursor.getLong(albumIdCol)

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    ).toString()

                    val artUri = if (albumId > 0L) {
                        ContentUris.withAppendedId(
                            Uri.parse("content://media/external/audio/albumart"),
                            albumId
                        ).toString()
                    } else {
                        ""
                    }

                    val formatLabel = when {
                        ext == "flac" || mime.contains("flac") -> "FLAC"
                        ext == "m4a" || ext == "aac" || mime.contains("mp4") || mime.contains("aac") -> "M4A"
                        ext == "wav" || mime.contains("wav") -> "WAV"
                        ext == "ogg" || ext == "opus" -> ext.uppercase()
                        else -> "MP3"
                    }

                    val lowerPath = filePath.lowercase()
                    val folderLabel = when {
                        lowerPath.contains("/download") -> "Downloads"
                        lowerPath.contains("/music") -> "Music"
                        else -> "Device"
                    }

                    val song = Song(
                        id = "local_$id",
                        title = title,
                        artist = artist,
                        album = album.ifBlank { "Local Audio" },
                        thumbnailUrl = artUri,
                        durationText = (durationMs / 1000L).coerceAtLeast(1L).toString(),
                        encryptedMediaUrl = contentUri,
                        localPath = contentUri
                    )

                    tracks.add(
                        LocalAudioTrack(
                            song = song,
                            formatLabel = formatLabel,
                            folderLabel = folderLabel
                        )
                    )
                }
            }
        }
        tracks
    }
}
