package com.vkprime.music.data

import android.util.Base64
import com.vkprime.music.model.AnnouncementInfo
import com.vkprime.music.model.RemoteConfig
import com.vkprime.music.model.UpdateInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class RemoteConfigRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun fetchRemoteConfig(rawUrl: String): Result<RemoteConfig> = withContext(Dispatchers.IO) {
        try {
            if (rawUrl.isBlank() || rawUrl.contains("YOUR_GITHUB_USER")) {
                return@withContext Result.success(RemoteConfig())
            }
            val bustUrl = if (rawUrl.contains("?")) "$rawUrl&t=${System.currentTimeMillis()}"
            else "$rawUrl?t=${System.currentTimeMillis()}"

            val request = Request.Builder().url(bustUrl).get().build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string().orEmpty()
                if (!response.isSuccessful || body.isBlank()) {
                    return@withContext Result.failure(Exception("HTTP ${response.code}"))
                }
                val root = JSONObject(body)

                val updateObj = root.optJSONObject("update")
                val updateInfo = updateObj?.let { u ->
                    val arr = u.optJSONArray("changelog") ?: JSONArray()
                    val notes = buildList {
                        for (i in 0 until arr.length()) {
                            val s = arr.optString(i).trim()
                            if (s.isNotEmpty()) add(s)
                        }
                    }
                    UpdateInfo(
                        versionCode = u.optInt("version_code", 0),
                        versionName = u.optString("version_name", ""),
                        downloadUrl = u.optString("download_url", ""),
                        changelog = notes
                    )
                }

                val annObj = root.optJSONObject("announcement")
                val announcementInfo = annObj?.let { a ->
                    AnnouncementInfo(
                        id = a.optString("id", ""),
                        enabled = a.optBoolean("enabled", false),
                        text = a.optString("text", ""),
                        telegramUrl = a.optString("telegram_url", "")
                    )
                }

                Result.success(RemoteConfig(update = updateInfo, announcement = announcementInfo))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buildConfigJson(
        updateInfo: UpdateInfo,
        announcement: AnnouncementInfo
    ): String {
        val root = JSONObject()
        val uObj = JSONObject().apply {
            put("version_code", updateInfo.versionCode)
            put("version_name", updateInfo.versionName)
            put("download_url", updateInfo.downloadUrl)
            put("changelog", JSONArray(updateInfo.changelog))
        }
        val aObj = JSONObject().apply {
            put("id", announcement.id)
            put("enabled", announcement.enabled)
            put("text", announcement.text)
            put("telegram_url", announcement.telegramUrl)
        }
        root.put("update", uObj)
        root.put("announcement", aObj)
        return root.toString(2)
    }

    suspend fun publishConfigToGitHub(
        repoSlug: String,
        githubToken: String,
        configJson: String,
        commitMessage: String = "Update VK Prime Music remote config"
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanRepo = repoSlug.trim().removePrefix("https://github.com/").trim('/')
            if (cleanRepo.isBlank() || !cleanRepo.contains("/")) {
                return@withContext Result.failure(Exception("Укажите репозиторий в формате логин/репозиторий"))
            }
            if (githubToken.isBlank()) {
                return@withContext Result.failure(Exception("Укажите GitHub Personal Access Token"))
            }

            val apiUrl = "https://api.github.com/repos/$cleanRepo/contents/remote/config.json"

            var currentSha: String? = null
            val getReq = Request.Builder()
                .url(apiUrl)
                .header("Authorization", "Bearer ${githubToken.trim()}")
                .header("Accept", "application/vnd.github+json")
                .get()
                .build()

            client.newCall(getReq).execute().use { resp ->
                if (resp.isSuccessful) {
                    val body = resp.body?.string().orEmpty()
                    currentSha = JSONObject(body).optString("sha").ifBlank { null }
                }
            }

            val encoded = Base64.encodeToString(configJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
            val payload = JSONObject().apply {
                put("message", commitMessage)
                put("content", encoded)
                if (currentSha != null) put("sha", currentSha)
            }

            val putReq = Request.Builder()
                .url(apiUrl)
                .header("Authorization", "Bearer ${githubToken.trim()}")
                .header("Accept", "application/vnd.github+json")
                .put(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()

            client.newCall(putReq).execute().use { resp ->
                if (!resp.isSuccessful) {
                    val err = resp.body?.string().orEmpty()
                    return@withContext Result.failure(Exception("GitHub API ${resp.code}: $err"))
                }
                Result.success("Успешно опубликовано в GitHub ($cleanRepo)!")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendTelegramMessage(
        botToken: String,
        channelId: String,
        messageText: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            if (botToken.isBlank() || channelId.isBlank()) {
                return@withContext Result.failure(Exception("Не указан Bot Token или ID канала"))
            }
            val url = "https://api.telegram.org/bot${botToken.trim()}/sendMessage"
            val payload = JSONObject().apply {
                put("chat_id", channelId.trim())
                put("text", messageText)
                put("parse_mode", "HTML")
            }
            val req = Request.Builder()
                .url(url)
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    return@withContext Result.failure(Exception("Telegram API ${resp.code}"))
                }
                Result.success("Отправлено в Telegram-канал!")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
