package com.melomusic.app.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrackQualityFilterTest {

    @Test
    fun filtersOutRingtonesCallerTunesAndShortClips() {
        val ringtone = Song(id = "1", title = "Kesariya Ringtone", artist = "Arijit Singh", durationText = "180")
        val shortClip = Song(id = "2", title = "Kesariya Tune", artist = "Arijit Singh", durationText = "28")
        val podcast = Song(id = "3", title = "Bollywood Music Podcast Episode 5", artist = "Host", durationText = "1200")
        val realSong = Song(id = "4", title = "Kesariya", artist = "Arijit Singh", durationText = "268")

        assertFalse(TrackQualityFilter.isRealSong(ringtone, "Kesariya"))
        assertFalse(TrackQualityFilter.isRealSong(shortClip, "Kesariya"))
        assertFalse(TrackQualityFilter.isRealSong(podcast, "Kesariya"))
        assertTrue(TrackQualityFilter.isRealSong(realSong, "Kesariya"))
    }

    @Test
    fun allowsRingtoneOrShortTrackWhenExplicitlyRequested() {
        val ringtone = Song(id = "1", title = "iPhone Ringtone Classic", artist = "Apple", durationText = "25")
        assertTrue(TrackQualityFilter.isRealSong(ringtone, "iphone ringtone"))
    }

    @Test
    fun deduplicatesAcrossSourcesAndPrefersYouTubeMusic() {
        val ytm = Song(id = "ytm_abc", title = "Blinding Lights (Official Audio)", artist = "The Weeknd", durationText = "3:22", source = "ytmusic")
        val saavn = Song(id = "s_123", title = "Blinding Lights", artist = "The Weeknd", durationText = "200", thumbnailUrl = "https://img/cover.jpg", source = "jiosaavn")
        val uniqueYtm = Song(id = "ytm_xyz", title = "Blinding Lights (Live Coachella)", artist = "The Weeknd", durationText = "3:45", source = "ytmusic")

        val merged = TrackQualityFilter.mergeAndRank(listOf(saavn, ytm, uniqueYtm), "Blinding Lights")
        assertEquals(2, merged.size)
        assertEquals("ytm_abc", merged.first().id)
        assertEquals("ytm_xyz", merged[1].id)
    }
}
