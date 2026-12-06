package com.vkprime.music.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.vkprime.music.AppConfig
import com.vkprime.music.model.AccentPreset
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.DesignStyle
import com.vkprime.music.model.ListDensity
import com.vkprime.music.model.MiniPlayerStyle
import com.vkprime.music.model.PlayerBackgroundStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.vkPrimeDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "vk_prime_settings"
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val DESIGN_STYLE = stringPreferencesKey("design_style")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val AMOLED_BLACK = booleanPreferencesKey("amoled_black")
        val COVER_RADIUS = intPreferencesKey("cover_radius")
        val MINI_PLAYER_STYLE = stringPreferencesKey("mini_player_style")
        val PLAYER_BG_STYLE = stringPreferencesKey("player_bg_style")
        val LIST_DENSITY = stringPreferencesKey("list_density")
        val ANIMATE_COVER = booleanPreferencesKey("animate_cover")
        val SHOW_NAV_LABELS = booleanPreferencesKey("show_nav_labels")
        val SHOW_TRACK_DURATION = booleanPreferencesKey("show_track_duration")
        val CROSSFADE_SEC = intPreferencesKey("crossfade_sec")
        val SKIP_SILENCE = booleanPreferencesKey("skip_silence")
        val CACHE_SIZE_MB = intPreferencesKey("cache_size_mb")
        val TELEGRAM_URL = stringPreferencesKey("telegram_url")
        val REMOTE_CONFIG_URL = stringPreferencesKey("remote_config_url")
        val WELCOME_SHOWN = booleanPreferencesKey("welcome_shown")
        val DISMISSED_ANNOUNCEMENT = stringPreferencesKey("dismissed_announcement")
        val DISMISSED_UPDATE_CODE = intPreferencesKey("dismissed_update_code")

        val VK_ACCESS_TOKEN = stringPreferencesKey("vk_access_token")
        val VK_USER_ID = stringPreferencesKey("vk_user_id")

        val OWNER_GH_REPO = stringPreferencesKey("owner_gh_repo")
        val OWNER_GH_TOKEN = stringPreferencesKey("owner_gh_token")
        val OWNER_TG_BOT = stringPreferencesKey("owner_tg_bot")
        val OWNER_TG_CHAT = stringPreferencesKey("owner_tg_chat")
    }

    private fun readSettings(p: Preferences): AppSettings = AppSettings(
        designStyle = p[Keys.DESIGN_STYLE]?.let { runCatching { DesignStyle.valueOf(it) }.getOrNull() }
            ?: DesignStyle.MD3,
        accentPreset = p[Keys.ACCENT_PRESET]?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() }
            ?: AccentPreset.VK_GOLD,
        dynamicColor = p[Keys.DYNAMIC_COLOR] ?: false,
        amoledBlack = p[Keys.AMOLED_BLACK] ?: false,
        coverCornerRadiusDp = p[Keys.COVER_RADIUS] ?: 14,
        miniPlayerStyle = p[Keys.MINI_PLAYER_STYLE]?.let { runCatching { MiniPlayerStyle.valueOf(it) }.getOrNull() }
            ?: MiniPlayerStyle.FLOATING_PILL,
        playerBgStyle = p[Keys.PLAYER_BG_STYLE]?.let { runCatching { PlayerBackgroundStyle.valueOf(it) }.getOrNull() }
            ?: PlayerBackgroundStyle.COVER_GRADIENT,
        listDensity = p[Keys.LIST_DENSITY]?.let { runCatching { ListDensity.valueOf(it) }.getOrNull() }
            ?: ListDensity.COMFORTABLE,
        animateCoverScale = p[Keys.ANIMATE_COVER] ?: true,
        showBottomBarLabels = p[Keys.SHOW_NAV_LABELS] ?: true,
        showTrackDuration = p[Keys.SHOW_TRACK_DURATION] ?: true,
        crossfadeSeconds = p[Keys.CROSSFADE_SEC] ?: 0,
        skipSilence = p[Keys.SKIP_SILENCE] ?: false,
        cacheSizeMb = p[Keys.CACHE_SIZE_MB] ?: 1024,
        telegramChannelUrl = p[Keys.TELEGRAM_URL] ?: AppConfig.DEFAULT_TELEGRAM_CHANNEL_URL,
        remoteConfigUrl = p[Keys.REMOTE_CONFIG_URL] ?: AppConfig.DEFAULT_REMOTE_CONFIG_URL,
        welcomeShown = p[Keys.WELCOME_SHOWN] ?: false,
        dismissedAnnouncementId = p[Keys.DISMISSED_ANNOUNCEMENT] ?: "",
        dismissedUpdateVersionCode = p[Keys.DISMISSED_UPDATE_CODE] ?: 0,
        ownerGithubRepo = p[Keys.OWNER_GH_REPO] ?: "",
        ownerGithubToken = p[Keys.OWNER_GH_TOKEN] ?: "",
        ownerTgBotToken = p[Keys.OWNER_TG_BOT] ?: "",
        ownerTgChannelId = p[Keys.OWNER_TG_CHAT] ?: ""
    )

    val settingsFlow: Flow<AppSettings> = context.vkPrimeDataStore.data.map { readSettings(it) }

    val vkTokenFlow: Flow<String> = context.vkPrimeDataStore.data.map { p ->
        p[Keys.VK_ACCESS_TOKEN] ?: ""
    }

    suspend fun saveVkSession(token: String, userId: String = "") {
        context.vkPrimeDataStore.edit {
            it[Keys.VK_ACCESS_TOKEN] = token.trim()
            if (userId.isNotBlank()) it[Keys.VK_USER_ID] = userId
        }
    }

    suspend fun clearVkSession() {
        context.vkPrimeDataStore.edit {
            it.remove(Keys.VK_ACCESS_TOKEN)
            it.remove(Keys.VK_USER_ID)
        }
    }

    suspend fun updateSettings(transform: (AppSettings) -> AppSettings) {
        context.vkPrimeDataStore.edit { p ->
            val updated = transform(readSettings(p))
            p[Keys.DESIGN_STYLE] = updated.designStyle.name
            p[Keys.ACCENT_PRESET] = updated.accentPreset.name
            p[Keys.DYNAMIC_COLOR] = updated.dynamicColor
            p[Keys.AMOLED_BLACK] = updated.amoledBlack
            p[Keys.COVER_RADIUS] = updated.coverCornerRadiusDp
            p[Keys.MINI_PLAYER_STYLE] = updated.miniPlayerStyle.name
            p[Keys.PLAYER_BG_STYLE] = updated.playerBgStyle.name
            p[Keys.LIST_DENSITY] = updated.listDensity.name
            p[Keys.ANIMATE_COVER] = updated.animateCoverScale
            p[Keys.SHOW_NAV_LABELS] = updated.showBottomBarLabels
            p[Keys.SHOW_TRACK_DURATION] = updated.showTrackDuration
            p[Keys.CROSSFADE_SEC] = updated.crossfadeSeconds
            p[Keys.SKIP_SILENCE] = updated.skipSilence
            p[Keys.CACHE_SIZE_MB] = updated.cacheSizeMb
            p[Keys.TELEGRAM_URL] = updated.telegramChannelUrl
            p[Keys.REMOTE_CONFIG_URL] = updated.remoteConfigUrl
            p[Keys.WELCOME_SHOWN] = updated.welcomeShown
            p[Keys.DISMISSED_ANNOUNCEMENT] = updated.dismissedAnnouncementId
            p[Keys.DISMISSED_UPDATE_CODE] = updated.dismissedUpdateVersionCode
            p[Keys.OWNER_GH_REPO] = updated.ownerGithubRepo
            p[Keys.OWNER_GH_TOKEN] = updated.ownerGithubToken
            p[Keys.OWNER_TG_BOT] = updated.ownerTgBotToken
            p[Keys.OWNER_TG_CHAT] = updated.ownerTgChannelId
        }
    }
}
