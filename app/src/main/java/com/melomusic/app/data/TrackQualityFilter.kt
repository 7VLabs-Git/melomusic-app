// File: app/src/main/java/com/melomusic/app/data/TrackQualityFilter.kt
package com.melomusic.app.data

import kotlin.math.min

/**
 * Filters out non-song clutter (ringtones, caller tunes, notification sounds, tiny clips,
 * podcasts, dialogues, karaoke/status edits, bloated full-album jukeboxes) unless the user
 * explicitly searched for them, and scores real songs for clean cross-source ranking.
 */
object TrackQualityFilter {

    private val hardJunkKeywords = listOf(
        "ringtone", "ring tone", "caller tune", "callertune", "hellotune", "hello tune",
        "jio tune", "jiotune", "sms tone", "message tone", "notification tone",
        "notification sound", "alarm tone", "alarm sound", "whatsapp status",
        "status video", "insta reel", "instagram reel", "tiktok sound", "reel audio",
        "short video", "youtube shorts", "#shorts", "sound effect", "sfx ",
        "dialer tone", "dial tone", "iphone ringtone", "mobile ringtone"
    )

    private val conditionalNonSongKeywords = listOf(
        "karaoke", "minus one", "dialogue", "teaser", "trailer", "promo",
        "podcast", "interview", "reaction", "tutorial", "guitar lesson",
        "piano tutorial", "drum cover", "explained", "review", "making of",
        "behind the scenes", "jukebox", "non stop mix", "nonstop mix",
        "full album", "all songs", "top 10", "top 20", "top 50", "mashup mix",
        "1 hour", "2 hour", "3 hour", "10 hour"
    )

    private val softPenaltyKeywords = listOf(
        "8d audio", "16d audio", "bass boosted", "earrape", "chipmunk",
        "nightcore", "sped up", "slowed", "reverb", "cover by", "tribute to",
        "karaoke", "instrumental", "live at", "fan made"
    )

    private val bracketNoiseRegex = Regex(
        """\s*[\(\[\{](?:official\s*(?:music\s*)?video|official\s*audio|lyric(?:s|al)?(?:\s*video)?|hd|hq|4k|full\s*song|full\s*video|audio\s*only|music\s*video|from\s+["']?[^)\]}]+["']?|feat\.?[^)\]}]*|ft\.?[^)\]}]*|prod\.?[^)\]}]*|video\s*song)[\)\]\}]""",
        RegexOption.IGNORE_CASE
    )

    private val genericParenRegex = Regex("""\s*[\(\[\{].*?[\)\]\}]""")
    private val nonAlphaNumRegex = Regex("""[^a-z0-9\s]""")
    private val multiSpaceRegex = Regex("""\s+""")

    fun parseDurationSeconds(durationText: String): Int {
        val raw = durationText.trim()
        if (raw.isBlank()) return -1
        raw.toIntOrNull()?.let { return it }
        val parts = raw.split(":").mapNotNull { it.trim().toIntOrNull() }
        return when (parts.size) {
            2 -> parts[0] * 60 + parts[1]
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
            else -> -1
        }
    }

    fun cleanSearchQuery(query: String): String {
        return query
            .replace(bracketNoiseRegex, " ")
            .replace(Regex("""\s+(?:feat\.?|ft\.?)\s+.*$""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s*-\s*(?:single|ep|official|audio|lyrics).*$""", RegexOption.IGNORE_CASE), "")
            .replace(multiSpaceRegex, " ")
            .trim()
    }

    fun cleanDisplayTitle(title: String): String {
        return title
            .replace(bracketNoiseRegex, "")
            .replace(multiSpaceRegex, " ")
            .trim()
            .ifBlank { title.trim() }
    }

    fun normalizeKey(title: String): String {
        return title.lowercase()
            .replace(bracketNoiseRegex, " ")
            .replace(Regex("""\b(feat|ft|official|video|audio|lyric|lyrics|lyrical|song|full|hd|hq|4k|from|remastered|remaster|single|original|motion\s*picture)\b"""), " ")
            .replace(nonAlphaNumRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
    }

    fun normalizeArtist(artist: String): String {
        return artist.lowercase()
            .replace(" - topic", "")
            .replace("vevo", "")
            .split(",", "&", "/", "feat", "ft.", "x ", " with ")
            .firstOrNull()
            .orEmpty()
            .replace(nonAlphaNumRegex, " ")
            .replace(multiSpaceRegex, " ")
            .trim()
    }

    fun fingerprint(song: Song): String {
        val t = normalizeKey(song.title)
        val a = normalizeArtist(song.artist)
        return if (t.isNotBlank()) "$t|$a" else song.id
    }

    /**
     * Returns true if [song] looks like a real, playable full-length song for [userQuery].
     */
    fun isRealSong(song: Song, userQuery: String = ""): Boolean {
        val qLower = userQuery.lowercase()
        val titleLower = song.title.lowercase()
        val combined = "${song.title} ${song.album} ${song.artist}".lowercase()

        if (song.title.isBlank() || song.title.length < 2) return false
        if (titleLower == "unknown track") return false

        // 1. Block obvious ringtones / caller tunes / notification sounds unless explicitly requested
        for (token in hardJunkKeywords) {
            if (combined.contains(token) && !qLower.contains(token.trim())) {
                return false
            }
        }

        // 2. Block teasers, dialogues, podcasts, karaoke, full-album jukeboxes unless requested
        for (token in conditionalNonSongKeywords) {
            if (combined.contains(token) && !qLower.contains(token.trim())) {
                return false
            }
        }

        // 3. Enforce realistic full-song duration (55s .. 25m) when duration is known
        val durationSec = parseDurationSeconds(song.durationText)
        if (durationSec > 0) {
            val userWantsShort = qLower.contains("ringtone") || qLower.contains("interlude") ||
                qLower.contains("skit") || qLower.contains("intro") || qLower.contains("outro")
            val userWantsLong = qLower.contains("mix") || qLower.contains("jukebox") ||
                qLower.contains("nonstop") || qLower.contains("symphony") || qLower.contains("live") ||
                qLower.contains("qawwali")

            if (!userWantsShort && durationSec < 55) return false
            if (!userWantsLong && durationSec > 1500) return false
        }

        return true
    }

    /**
     * Higher score = better match & better audio/provider quality.
     */
    fun scoreCandidate(song: Song, query: String): Int {
        val qNorm = normalizeKey(query)
        val tNorm = normalizeKey(song.title)
        val aNorm = normalizeArtist(song.artist)
        val qLower = query.lowercase()
        val tLower = song.title.lowercase()
        var score = 0

        // Title relevance
        if (qNorm.isNotBlank() && tNorm.isNotBlank()) {
            when {
                tNorm == qNorm -> score += 120
                tNorm.startsWith(qNorm) -> score += 90
                qNorm.contains(tNorm) && tNorm.length >= 4 -> score += 70
                tNorm.contains(qNorm) -> score += 65
                else -> {
                    val qTokens = qNorm.split(" ").filter { it.length >= 2 }
                    val tTokens = "$tNorm $aNorm".split(" ").filter { it.length >= 2 }.toSet()
                    if (qTokens.isNotEmpty()) {
                        val matched = qTokens.count { it in tTokens }
                        score += (matched * 48) / qTokens.size
                    }
                }
            }
        }

        // Artist relevance bonus
        if (aNorm.length >= 3 && qLower.contains(aNorm)) {
            score += 35
        }

        // Provider preference: YouTube Music is primary, JioSaavn is fallback
        score += when (song.source.lowercase()) {
            "ytmusic" -> 28
            "jiosaavn" -> 18
            else -> 6
        }

        // Prefer real album metadata and artwork
        if (song.thumbnailUrl.isNotBlank()) score += 8
        val dur = parseDurationSeconds(song.durationText)
        if (dur in 120..360) score += 10
        else if (dur in 75..540) score += 5

        // Soft penalty for unofficial derivative edits unless user asked for them
        for (penalty in softPenaltyKeywords) {
            if (tLower.contains(penalty) && !qLower.contains(penalty)) {
                score -= 22
            }
        }

        return score
    }

    /**
     * Merges candidates from multiple providers, filters out junk/ringtones, deduplicates
     * matching songs (keeping the highest-scoring / best-quality source), and returns ranked results.
     */
    fun mergeAndRank(
        candidates: List<Song>,
        query: String,
        maxResults: Int = 60
    ): List<Song> {
        val realSongs = candidates.filter { isRealSong(it, query) }
        val bestByFingerprint = linkedMapOf<String, Pair<Song, Int>>()
        val bestById = mutableSetOf<String>()

        for (song in realSongs) {
            if (!bestById.add(song.id)) continue
            val s = scoreCandidate(song, query)
            val fp = fingerprint(song)
            val titleOnlyKey = normalizeKey(song.title)

            // Match exact title+artist fingerprint, or fallback to title match when artist is missing
            val existingFp = bestByFingerprint[fp]
            if (existingFp == null || s > existingFp.second) {
                bestByFingerprint[fp] = song to s
            } else if (existingFp.first.thumbnailUrl.isBlank() && song.thumbnailUrl.isNotBlank()) {
                bestByFingerprint[fp] = existingFp.first.copy(thumbnailUrl = song.thumbnailUrl) to existingFp.second
            }

            // Avoid keeping an artistless duplicate of a known title
            if (titleOnlyKey.length >= 4 && normalizeArtist(song.artist).isBlank()) {
                val hasStrongerWithArtist = bestByFingerprint.entries.any { (k, v) ->
                    k.startsWith("$titleOnlyKey|") && k != fp && v.second >= s
                }
                if (hasStrongerWithArtist) {
                    bestByFingerprint.remove(fp)
                }
            }
        }

        val sorted = bestByFingerprint.values
            .sortedByDescending { it.second }
            .map { it.first }

        return sorted.take(min(maxResults, sorted.size))
    }
}
