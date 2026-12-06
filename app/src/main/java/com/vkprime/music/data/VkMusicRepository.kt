package com.vkprime.music.data

import com.vkprime.music.AppConfig
import com.vkprime.music.model.Playlist
import com.vkprime.music.model.Track
import com.vkprime.music.model.VkUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class VkMusicRepository {

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request().newBuilder()
                .header("User-Agent", AppConfig.VK_USER_AGENT)
                .build()
            chain.proceed(req)
        }
        .build()

    private suspend fun callVkMethod(
        method: String,
        token: String,
        params: Map<String, String> = emptyMap()
    ): Result<JSONObject> = withContext(Dispatchers.IO) {
        try {
            val urlBuilder = "${AppConfig.VK_API_BASE}$method".toHttpUrl().newBuilder()
                .addQueryParameter("access_token", token)
                .addQueryParameter("v", AppConfig.VK_API_VERSION)
            params.forEach { (k, v) -> urlBuilder.addQueryParameter(k, v) }

            val request = Request.Builder().url(urlBuilder.build()).get().build()
            httpClient.newCall(request).execute().use { resp ->
                val body = resp.body?.string().orEmpty()
                if (!resp.isSuccessful || body.isBlank()) {
                    return@withContext Result.failure(Exception("HTTP ${resp.code}"))
                }
                val json = JSONObject(body)
                if (json.has("error")) {
                    val err = json.getJSONObject("error")
                    val msg = err.optString("error_msg", "Ошибка VK API")
                    return@withContext Result.failure(Exception(msg))
                }
                Result.success(json)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCurrentUser(token: String): Result<VkUser> {
        if (token.isBlank()) return Result.success(VkUser())
        return callVkMethod("users.get", token, mapOf("fields" to "photo_200")).map { json ->
            val arr = json.optJSONArray("response")
            if (arr != null && arr.length() > 0) {
                val u = arr.getJSONObject(0)
                VkUser(
                    id = u.optLong("id"),
                    firstName = u.optString("first_name", "Пользователь"),
                    lastName = u.optString("last_name", "VK"),
                    avatarUrl = u.optString("photo_200").ifBlank { null },
                    isDemoMode = false
                )
            } else {
                VkUser(isDemoMode = false)
            }
        }
    }

    suspend fun getMyAudio(token: String, count: Int = 150, offset: Int = 0): Result<List<Track>> {
        if (token.isBlank()) return Result.success(demoTracks())
        return callVkMethod(
            "audio.get",
            token,
            mapOf("count" to count.toString(), "offset" to offset.toString())
        ).map { parseTrackList(it.optJSONObject("response")?.optJSONArray("items")) }
    }

    suspend fun getRecommendations(token: String, count: Int = 60): Result<List<Track>> {
        if (token.isBlank()) return Result.success(demoTracks().reversed())
        return callVkMethod(
            "audio.getRecommendations",
            token,
            mapOf("count" to count.toString(), "shuffle" to "1")
        ).map { parseTrackList(it.optJSONObject("response")?.optJSONArray("items")) }
    }

    suspend fun getPopular(token: String, count: Int = 60): Result<List<Track>> {
        if (token.isBlank()) return Result.success(demoTracks().shuffled())
        return callVkMethod(
            "audio.getPopular",
            token,
            mapOf("count" to count.toString())
        ).map { json ->
            val arr = json.optJSONArray("response")
                ?: json.optJSONObject("response")?.optJSONArray("items")
            parseTrackList(arr)
        }
    }

    suspend fun searchAudio(token: String, query: String, count: Int = 80): Result<List<Track>> {
        if (query.isBlank()) return Result.success(emptyList())
        if (token.isBlank()) {
            val filtered = demoTracks().filter {
                it.title.contains(query, ignoreCase = true) ||
                    it.artist.contains(query, ignoreCase = true)
            }
            return Result.success(filtered)
        }
        return callVkMethod(
            "audio.search",
            token,
            mapOf("q" to query, "count" to count.toString(), "auto_complete" to "1", "sort" to "2")
        ).map { parseTrackList(it.optJSONObject("response")?.optJSONArray("items")) }
    }

    suspend fun getPlaylists(token: String, ownerId: Long): Result<List<Playlist>> {
        if (token.isBlank() || ownerId == 0L) return Result.success(demoPlaylists())
        return callVkMethod(
            "audio.getPlaylists",
            token,
            mapOf("owner_id" to ownerId.toString(), "count" to "50")
        ).map { json ->
            val items = json.optJSONObject("response")?.optJSONArray("items") ?: JSONArray()
            val list = mutableListOf<Playlist>()
            for (i in 0 until items.length()) {
                val obj = items.getJSONObject(i)
                val photoObj = obj.optJSONObject("photo")
                val cover = photoObj?.optString("photo_600")?.ifBlank { null }
                    ?: photoObj?.optString("photo_300")?.ifBlank { null }
                list.add(
                    Playlist(
                        id = obj.optLong("id"),
                        ownerId = obj.optLong("owner_id"),
                        accessKey = obj.optString("access_key", ""),
                        title = obj.optString("title", "Плейлист"),
                        subtitle = obj.optString("description", ""),
                        count = obj.optInt("count", 0),
                        coverUrl = cover
                    )
                )
            }
            list
        }
    }

    suspend fun getPlaylistTracks(token: String, playlist: Playlist): Result<List<Track>> {
        if (token.isBlank()) return Result.success(demoTracks())
        val params = mutableMapOf(
            "owner_id" to playlist.ownerId.toString(),
            "album_id" to playlist.id.toString(),
            "count" to "150"
        )
        if (playlist.accessKey.isNotBlank()) {
            params["access_key"] = playlist.accessKey
        }
        return callVkMethod("audio.get", token, params)
            .map { parseTrackList(it.optJSONObject("response")?.optJSONArray("items")) }
    }

    suspend fun getLyrics(token: String, lyricsId: Long): Result<String> {
        if (token.isBlank() || lyricsId <= 0L) {
            return Result.success(
                "Текст песни недоступен для этого трека.\n\nВойдите в аккаунт ВКонтакте, чтобы загружать тексты песен напрямую из каталога VK."
            )
        }
        return callVkMethod(
            "audio.getLyrics",
            token,
            mapOf("lyrics_id" to lyricsId.toString())
        ).map { json ->
            json.optJSONObject("response")?.optString("text")?.ifBlank { "Текст песни не найден." }
                ?: "Текст песни не найден."
        }
    }

    suspend fun addAudioToMyMusic(token: String, track: Track): Result<Boolean> {
        if (token.isBlank()) return Result.failure(Exception("Войдите в VK, чтобы добавлять треки"))
        return callVkMethod(
            "audio.add",
            token,
            mapOf("audio_id" to track.audioId.toString(), "owner_id" to track.ownerId.toString())
        ).map { true }
    }

    private fun parseTrackList(items: JSONArray?): List<Track> {
        if (items == null) return emptyList()
        val result = mutableListOf<Track>()
        for (i in 0 until items.length()) {
            val obj = items.optJSONObject(i) ?: continue
            val url = obj.optString("url", "")
            if (url.isBlank()) continue
            val ownerId = obj.optLong("owner_id")
            val audioId = obj.optLong("id")
            val album = obj.optJSONObject("album")
            val thumb = album?.optJSONObject("thumb")
            val coverUrl = thumb?.optString("photo_600")?.ifBlank { null }
                ?: thumb?.optString("photo_300")?.ifBlank { null }
                ?: thumb?.optString("photo_270")?.ifBlank { null }
                ?: thumb?.optString("photo_135")?.ifBlank { null }

            result.add(
                Track(
                    id = "${ownerId}_${audioId}",
                    ownerId = ownerId,
                    audioId = audioId,
                    title = obj.optString("title", "Без названия"),
                    artist = obj.optString("artist", "Неизвестный исполнитель"),
                    durationSec = obj.optInt("duration", 0),
                    url = url,
                    coverUrl = coverUrl,
                    lyricsId = obj.optLong("lyrics_id", 0L),
                    isExplicit = obj.optBoolean("is_explicit", false),
                    isDemo = false
                )
            )
        }
        return result
    }

    fun demoTracks(): List<Track> = listOf(
        Track(
            id = "demo_1",
            ownerId = 0,
            audioId = 1,
            title = "Midnight Drift (Demo)",
            artist = "VK Prime Showcase",
            durationSec = 372,
            url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
            coverUrl = "https://picsum.photos/seed/vkprime1/600/600",
            isDemo = true
        ),
        Track(
            id = "demo_2",
            ownerId = 0,
            audioId = 2,
            title = "Neon Skyline (Demo)",
            artist = "Prime Audio Engine",
            durationSec = 425,
            url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
            coverUrl = "https://picsum.photos/seed/vkprime2/600/600",
            isDemo = true
        ),
        Track(
            id = "demo_3",
            ownerId = 0,
            audioId = 3,
            title = "Golden Espresso Waves (Demo)",
            artist = "Media3 Lab",
            durationSec = 344,
            url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
            coverUrl = "https://picsum.photos/seed/vkprime3/600/600",
            isDemo = true
        ),
        Track(
            id = "demo_4",
            ownerId = 0,
            audioId = 4,
            title = "Velvet Night Phonk (Demo)",
            artist = "Studio Prime",
            durationSec = 302,
            url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
            coverUrl = "https://picsum.photos/seed/vkprime4/600/600",
            isDemo = true
        ),
        Track(
            id = "demo_5",
            ownerId = 0,
            audioId = 5,
            title = "Glass Horizon (Demo)",
            artist = "Fluent Acoustics",
            durationSec = 353,
            url = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
            coverUrl = "https://picsum.photos/seed/vkprime5/600/600",
            isDemo = true
        )
    )

    fun demoPlaylists(): List<Playlist> = listOf(
        Playlist(1, 0, "", "Ночной драйв", "Подборка VK Prime", 5, "https://picsum.photos/seed/pl1/600/600"),
        Playlist(2, 0, "", "Без рекламы 24/7", "Прямой поток Media3", 5, "https://picsum.photos/seed/pl2/600/600"),
        Playlist(3, 0, "", "Эквалайзер тест", "Глубокий бас и сцена", 5, "https://picsum.photos/seed/pl3/600/600")
    )
}
