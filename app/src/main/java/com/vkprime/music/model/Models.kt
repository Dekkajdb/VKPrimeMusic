package com.vkprime.music.model

import com.vkprime.music.AppConfig

enum class DesignStyle(val title: String, val subtitle: String) {
    MD3("Material Design 3", "Фирменный стиль VK X 9.1 с мягкими карточками и Monet"),
    FLUENT("Fluent Glass", "Акриловое стекло, чёткие грани и глубина Windows 11"),
    MINIMAL("Минимализм", "Ультра-чистый AMOLED-интерфейс без лишних деталей")
}

enum class AccentPreset(val title: String, val primaryHex: Long, val secondaryHex: Long) {
    VK_GOLD("VK X Gold", 0xFFE8D5A3, 0xFFF2A8C2),
    PRIME_ROSE("Prime Rose", 0xFFF29AB8, 0xFFE8D5A3),
    ELECTRIC_BLUE("VK Blue", 0xFF66B2FF, 0xFF99CCFF),
    EMERALD("Emerald", 0xFF5CE0A8, 0xFF9AF0CB),
    VIOLET("Neon Violet", 0xFFB892FF, 0xFFE0B8FF),
    CRIMSON("Crimson", 0xFFFF6B7A, 0xFFFFB3BC),
    CYAN("Arctic Cyan", 0xFF4DD9E8, 0xFFA3F0F8),
    MONOCHROME("Mono Pure", 0xFFEAEAEA, 0xFFA0A0A0)
}

enum class MiniPlayerStyle(val title: String) {
    FLOATING_PILL("Плавающая капсула"),
    DOCKED_CLASSIC("Классическая панель"),
    COMPACT_MINIMAL("Компактная строка")
}

enum class PlayerBackgroundStyle(val title: String) {
    COVER_GRADIENT("Градиент из обложки"),
    BLURRED_AMBIENT("Мягкое свечение"),
    SOLID_DARK("Чистый тёмный фон")
}

enum class ListDensity(val title: String, val coverDp: Int, val verticalPaddingDp: Int) {
    COMFORTABLE("Стандартная (как в VK X)", 50, 8),
    COMPACT("Компактная", 42, 5),
    LARGE("Крупные обложки", 58, 10)
}

enum class RepeatModeState {
    OFF, ALL, ONE
}

data class Track(
    val id: String,
    val ownerId: Long,
    val audioId: Long,
    val title: String,
    val artist: String,
    val durationSec: Int,
    val url: String,
    val coverUrl: String? = null,
    val lyricsId: Long = 0L,
    val isExplicit: Boolean = false,
    val isDemo: Boolean = false
)

data class Playlist(
    val id: Long,
    val ownerId: Long,
    val accessKey: String = "",
    val title: String,
    val subtitle: String = "",
    val count: Int = 0,
    val coverUrl: String? = null
)

data class VkUser(
    val id: Long = 0L,
    val firstName: String = "Гость",
    val lastName: String = "VK Prime",
    val avatarUrl: String? = null,
    val isDemoMode: Boolean = true
) {
    val fullName: String get() = "$firstName $lastName".trim()
}

data class UpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val downloadUrl: String,
    val changelog: List<String>
)

data class AnnouncementInfo(
    val id: String,
    val enabled: Boolean,
    val text: String,
    val telegramUrl: String
)

data class RemoteConfig(
    val update: UpdateInfo? = null,
    val announcement: AnnouncementInfo? = null
)

data class EqualizerState(
    val enabled: Boolean = false,
    val bandLevels: List<Int> = listOf(0, 0, 0, 0, 0),
    val bassBoostStrength: Int = 0,
    val activePresetName: String = "Flat"
)

data class AppSettings(
    val designStyle: DesignStyle = DesignStyle.MD3,
    val accentPreset: AccentPreset = AccentPreset.VK_GOLD,
    val dynamicColor: Boolean = false,
    val amoledBlack: Boolean = false,
    val coverCornerRadiusDp: Int = 14,
    val miniPlayerStyle: MiniPlayerStyle = MiniPlayerStyle.FLOATING_PILL,
    val playerBgStyle: PlayerBackgroundStyle = PlayerBackgroundStyle.COVER_GRADIENT,
    val listDensity: ListDensity = ListDensity.COMFORTABLE,
    val animateCoverScale: Boolean = true,
    val showBottomBarLabels: Boolean = true,
    val showTrackDuration: Boolean = true,
    val crossfadeSeconds: Int = 0,
    val skipSilence: Boolean = false,
    val cacheSizeMb: Int = 1024,
    val telegramChannelUrl: String = AppConfig.DEFAULT_TELEGRAM_CHANNEL_URL,
    val remoteConfigUrl: String = AppConfig.DEFAULT_REMOTE_CONFIG_URL,
    val welcomeShown: Boolean = false,
    val dismissedAnnouncementId: String = "",
    val dismissedUpdateVersionCode: Int = 0,
    val ownerGithubRepo: String = "",
    val ownerGithubToken: String = "",
    val ownerTgBotToken: String = "",
    val ownerTgChannelId: String = ""
)

data class PlaybackState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatModeState = RepeatModeState.OFF,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerRemainingMin: Int = 0
)
