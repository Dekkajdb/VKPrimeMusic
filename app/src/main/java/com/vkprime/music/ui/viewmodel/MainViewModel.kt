package com.vkprime.music.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vkprime.music.BuildConfig
import com.vkprime.music.VKPrimeApp
import com.vkprime.music.data.RemoteConfigRepository
import com.vkprime.music.data.SettingsRepository
import com.vkprime.music.data.VkMusicRepository
import com.vkprime.music.model.AnnouncementInfo
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.EqualizerState
import com.vkprime.music.model.Playlist
import com.vkprime.music.model.Track
import com.vkprime.music.model.UpdateInfo
import com.vkprime.music.model.VkUser
import com.vkprime.music.player.PlayerController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val user: VkUser = VkUser(),
    val isLoggedIn: Boolean = false,
    val myTracks: List<Track> = emptyList(),
    val recommendations: List<Track> = emptyList(),
    val popularTracks: List<Track> = emptyList(),
    val playlists: List<Playlist> = emptyList(),
    val searchQuery: String = "",
    val searchResults: List<Track> = emptyList(),
    val isLoadingLibrary: Boolean = false,
    val isSearching: Boolean = false,
    val statusMessage: String? = null,
    val activeLyrics: String? = null,
    val isLoadingLyrics: Boolean = false,
    val showWelcomeDialog: Boolean = false,
    val showVkAuthScreen: Boolean = false,
    val showPlayerSheet: Boolean = false,
    val showEqualizerSheet: Boolean = false,
    val activeUpdateDialog: UpdateInfo? = null,
    val activeAnnouncementDialog: AnnouncementInfo? = null,
    val showOwnerPinDialog: Boolean = false,
    val showOwnerPanelSheet: Boolean = false,
    val ownerPublishStatus: String? = null,
    val isPublishingOwnerAction: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepo = SettingsRepository(application)
    private val vkRepo = VkMusicRepository()
    private val remoteRepo = RemoteConfigRepository()
    val playerController = PlayerController(application)

    val settings: StateFlow<AppSettings> = settingsRepo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppSettings()
    )

    val playbackState = playerController.playbackState
    val equalizerState = playerController.equalizerState

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var currentToken: String = ""

    init {
        playerController.connect()
        viewModelScope.launch {
            val savedSettings = settingsRepo.settingsFlow.first()
            playerController.updateAudioOptions(
                crossfadeSeconds = savedSettings.crossfadeSeconds,
                skipSilence = savedSettings.skipSilence
            )
            if (!savedSettings.welcomeShown) {
                _uiState.update { it.copy(showWelcomeDialog = true) }
            }
            currentToken = settingsRepo.vkTokenFlow.first()
            loadLibrary()
            checkRemoteUpdatesAndAnnouncements(forceShow = false)
        }
    }

    fun dismissWelcome(openVkAuth: Boolean = false) {
        viewModelScope.launch {
            settingsRepo.updateSettings { it.copy(welcomeShown = true) }
            _uiState.update {
                it.copy(
                    showWelcomeDialog = false,
                    showVkAuthScreen = openVkAuth
                )
            }
        }
    }

    fun openVkAuthScreen() {
        _uiState.update { it.copy(showVkAuthScreen = true) }
    }

    fun closeVkAuthScreen() {
        _uiState.update { it.copy(showVkAuthScreen = false) }
    }

    fun onVkTokenReceived(token: String) {
        viewModelScope.launch {
            val clean = token.trim()
            if (clean.isBlank()) return@launch
            currentToken = clean
            settingsRepo.saveVkSession(clean)
            _uiState.update { it.copy(showVkAuthScreen = false, statusMessage = "Успешный вход в ВКонтакте!") }
            loadLibrary()
        }
    }

    fun logoutVk() {
        viewModelScope.launch {
            currentToken = ""
            settingsRepo.clearVkSession()
            _uiState.update {
                it.copy(
                    isLoggedIn = false,
                    user = VkUser(),
                    statusMessage = "Вы вышли из аккаунта VK. Включён демо-режим."
                )
            }
            loadLibrary()
        }
    }

    fun loadLibrary() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLibrary = true) }
            val userRes = vkRepo.getCurrentUser(currentToken)
            val user = userRes.getOrElse { VkUser() }
            val myAudio = vkRepo.getMyAudio(currentToken).getOrElse { vkRepo.demoTracks() }
            val recs = vkRepo.getRecommendations(currentToken).getOrElse { vkRepo.demoTracks().reversed() }
            val popular = vkRepo.getPopular(currentToken).getOrElse { vkRepo.demoTracks().shuffled() }
            val playlists = vkRepo.getPlaylists(currentToken, user.id).getOrElse { vkRepo.demoPlaylists() }

            _uiState.update {
                it.copy(
                    user = user,
                    isLoggedIn = currentToken.isNotBlank() && !user.isDemoMode,
                    myTracks = myAudio,
                    recommendations = recs,
                    popularTracks = popular,
                    playlists = playlists,
                    isLoadingLibrary = false
                )
            }
        }
    }

    fun openPlaylist(playlist: Playlist) {
        viewModelScope.launch {
            val res = vkRepo.getPlaylistTracks(currentToken, playlist)
            val tracks = res.getOrElse { vkRepo.demoTracks() }
            if (tracks.isNotEmpty()) {
                playerController.playTracks(tracks, 0)
                _uiState.update {
                    it.copy(
                        showPlayerSheet = true,
                        statusMessage = "Плейлист «${playlist.title}» (${tracks.size} треков)"
                    )
                }
            }
        }
    }

    fun updateSearchQuery(q: String) {
        _uiState.update { it.copy(searchQuery = q) }
    }

    fun executeSearch() {
        val q = _uiState.value.searchQuery.trim()
        if (q.isBlank()) {
            _uiState.update { it.copy(searchResults = emptyList()) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSearching = true) }
            val res = vkRepo.searchAudio(currentToken, q)
            _uiState.update {
                it.copy(
                    searchResults = res.getOrElse { emptyList() },
                    isSearching = false,
                    statusMessage = res.exceptionOrNull()?.message
                )
            }
        }
    }

    fun playFromList(tracks: List<Track>, index: Int) {
        playerController.playTracks(tracks, index)
    }

    fun addTrackToMyMusic(track: Track) {
        viewModelScope.launch {
            val res = vkRepo.addAudioToMyMusic(currentToken, track)
            if (res.isSuccess) {
                _uiState.update { it.copy(statusMessage = "Добавлено в Мою музыку: ${track.title}") }
                loadLibrary()
            } else {
                _uiState.update { it.copy(statusMessage = res.exceptionOrNull()?.message) }
            }
        }
    }

    fun loadLyricsForCurrentTrack() {
        val track = playbackState.value.currentTrack ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingLyrics = true, activeLyrics = null) }
            val res = vkRepo.getLyrics(currentToken, track.lyricsId)
            _uiState.update {
                it.copy(
                    isLoadingLyrics = false,
                    activeLyrics = res.getOrElse { "Не удалось загрузить текст." }
                )
            }
        }
    }

    fun clearLyrics() {
        _uiState.update { it.copy(activeLyrics = null) }
    }

    fun setPlayerSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showPlayerSheet = visible) }
    }

    fun setEqualizerVisible(visible: Boolean) {
        _uiState.update { it.copy(showEqualizerSheet = visible) }
    }

    fun updateEqualizer(state: EqualizerState) {
        playerController.updateEqualizer(state)
    }

    fun updateSettings(transform: (AppSettings) -> AppSettings) {
        viewModelScope.launch {
            settingsRepo.updateSettings(transform)
            val updated = settingsRepo.settingsFlow.first()
            playerController.updateAudioOptions(updated.crossfadeSeconds, updated.skipSilence)
        }
    }

    fun clearAudioCache() {
        VKPrimeApp.clearMediaCache(getApplication())
        _uiState.update { it.copy(statusMessage = "Кэш аудио успешно очищен") }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    fun checkRemoteUpdatesAndAnnouncements(forceShow: Boolean = true) {
        viewModelScope.launch {
            val s = settingsRepo.settingsFlow.first()
            val result = remoteRepo.fetchRemoteConfig(s.remoteConfigUrl)
            result.onSuccess { cfg ->
                val upd = cfg.update
                if (upd != null && upd.versionCode > BuildConfig.VERSION_CODE) {
                    if (forceShow || upd.versionCode != s.dismissedUpdateVersionCode) {
                        _uiState.update { it.copy(activeUpdateDialog = upd) }
                    }
                } else if (forceShow) {
                    _uiState.update {
                        it.copy(statusMessage = "У вас установлена актуальная версия (${BuildConfig.VERSION_NAME})")
                    }
                }

                val ann = cfg.announcement
                if (ann != null && ann.enabled && ann.text.isNotBlank()) {
                    if (forceShow || ann.id != s.dismissedAnnouncementId) {
                        _uiState.update { it.copy(activeAnnouncementDialog = ann) }
                    }
                }
            }.onFailure { err ->
                if (forceShow) {
                    _uiState.update {
                        it.copy(statusMessage = "Ошибка проверки обновлений: ${err.message}")
                    }
                }
            }
        }
    }

    fun dismissUpdateDialog() {
        val code = _uiState.value.activeUpdateDialog?.versionCode ?: 0
        viewModelScope.launch {
            if (code > 0) {
                settingsRepo.updateSettings { it.copy(dismissedUpdateVersionCode = code) }
            }
            _uiState.update { it.copy(activeUpdateDialog = null) }
        }
    }

    fun dismissAnnouncementDialog() {
        val id = _uiState.value.activeAnnouncementDialog?.id.orEmpty()
        viewModelScope.launch {
            if (id.isNotBlank()) {
                settingsRepo.updateSettings { it.copy(dismissedAnnouncementId = id) }
            }
            _uiState.update { it.copy(activeAnnouncementDialog = null) }
        }
    }

    fun triggerSecretOwnerUnlock() {
        _uiState.update { it.copy(showOwnerPinDialog = true) }
    }

    fun closeOwnerPinDialog() {
        _uiState.update { it.copy(showOwnerPinDialog = false) }
    }

    fun onOwnerPinVerified() {
        _uiState.update {
            it.copy(
                showOwnerPinDialog = false,
                showOwnerPanelSheet = true,
                ownerPublishStatus = null
            )
        }
    }

    fun closeOwnerPanel() {
        _uiState.update { it.copy(showOwnerPanelSheet = false, ownerPublishStatus = null) }
    }

    fun previewAnnouncementLocally(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        val tg = settings.value.telegramChannelUrl
        _uiState.update {
            it.copy(
                showOwnerPanelSheet = false,
                activeAnnouncementDialog = AnnouncementInfo(
                    id = "preview_${System.currentTimeMillis()}",
                    enabled = true,
                    text = clean,
                    telegramUrl = tg
                )
            )
        }
    }

    fun previewUpdateLocally(versionCode: Int, versionName: String, changelogRaw: String) {
        val notes = changelogRaw.lines()
            .map { it.trim().removePrefix("•").removePrefix("-").trim() }
            .filter { it.isNotEmpty() }
        val tg = settings.value.telegramChannelUrl
        _uiState.update {
            it.copy(
                showOwnerPanelSheet = false,
                activeUpdateDialog = UpdateInfo(
                    versionCode = versionCode,
                    versionName = versionName.ifBlank { "1.1.0_prime" },
                    downloadUrl = tg,
                    changelog = if (notes.isEmpty()) listOf("Улучшения стабильности и скорости Media3.") else notes
                )
            )
        }
    }

    fun publishGlobalFromOwner(
        announcementText: String,
        announcementEnabled: Boolean,
        versionCode: Int,
        versionName: String,
        changelogRaw: String,
        downloadUrl: String,
        githubRepo: String,
        githubToken: String,
        tgBotToken: String,
        tgChannelId: String,
        alsoPostToTelegram: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isPublishingOwnerAction = true, ownerPublishStatus = "Отправка конфигурации...")
            }

            val cleanRepo = githubRepo.trim().removePrefix("https://github.com/").trim('/')
            settingsRepo.updateSettings { s ->
                s.copy(
                    ownerGithubRepo = cleanRepo,
                    ownerGithubToken = githubToken.trim(),
                    ownerTgBotToken = tgBotToken.trim(),
                    ownerTgChannelId = tgChannelId.trim(),
                    remoteConfigUrl = if (cleanRepo.contains("/")) {
                        "https://raw.githubusercontent.com/$cleanRepo/main/remote/config.json"
                    } else s.remoteConfigUrl
                )
            }

            val notes = changelogRaw.lines()
                .map { it.trim().removePrefix("•").removePrefix("-").trim() }
                .filter { it.isNotEmpty() }

            val updateObj = UpdateInfo(
                versionCode = versionCode,
                versionName = versionName.ifBlank { BuildConfig.VERSION_NAME },
                downloadUrl = downloadUrl.ifBlank { settings.value.telegramChannelUrl },
                changelog = notes
            )
            val annObj = AnnouncementInfo(
                id = "ann_${System.currentTimeMillis()}",
                enabled = announcementEnabled && announcementText.isNotBlank(),
                text = announcementText.trim(),
                telegramUrl = downloadUrl.ifBlank { settings.value.telegramChannelUrl }
            )

            val json = remoteRepo.buildConfigJson(updateObj, annObj)
            val messages = mutableListOf<String>()

            if (cleanRepo.isNotBlank() && githubToken.isNotBlank()) {
                val ghRes = remoteRepo.publishConfigToGitHub(
                    repoSlug = cleanRepo,
                    githubToken = githubToken,
                    configJson = json,
                    commitMessage = "VK Prime Owner Push: ${annObj.id}"
                )
                messages.add(ghRes.getOrElse { "GitHub ошибка: ${it.message}" })
            } else {
                messages.add("GitHub не настроен — использован локальный предпросмотр.")
            }

            if (alsoPostToTelegram && tgBotToken.isNotBlank() && tgChannelId.isNotBlank()) {
                val tgText = buildString {
                    if (annObj.enabled) {
                        append("<b>Объявление!</b>\n«${annObj.text}»\n\n")
                    }
                    if (updateObj.versionCode > BuildConfig.VERSION_CODE) {
                        append("<b>Вышло обновление VK Prime ${updateObj.versionName}</b>\n")
                        updateObj.changelog.forEach { append("• $it\n") }
                    }
                }.trim()
                if (tgText.isNotBlank()) {
                    val tgRes = remoteRepo.sendTelegramMessage(tgBotToken, tgChannelId, tgText)
                    messages.add(tgRes.getOrElse { "Telegram ошибка: ${it.message}" })
                }
            }

            _uiState.update {
                it.copy(
                    isPublishingOwnerAction = false,
                    ownerPublishStatus = messages.joinToString("\n")
                )
            }
        }
    }

    override fun onCleared() {
        playerController.release()
        super.onCleared()
    }
}
