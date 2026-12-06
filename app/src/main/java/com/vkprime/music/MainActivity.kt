package com.vkprime.music

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vkprime.music.ui.components.AnnouncementDialog
import com.vkprime.music.ui.components.EqualizerBottomSheet
import com.vkprime.music.ui.components.OwnerPanelSheet
import com.vkprime.music.ui.components.OwnerPinDialog
import com.vkprime.music.ui.components.UpdateBottomSheet
import com.vkprime.music.ui.components.WelcomeDialog
import com.vkprime.music.ui.screens.FullScreenPlayer
import com.vkprime.music.ui.screens.MainScreen
import com.vkprime.music.ui.screens.VkAuthScreen
import com.vkprime.music.ui.theme.VKPrimeTheme
import com.vkprime.music.ui.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    private val notifPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val playback by viewModel.playbackState.collectAsStateWithLifecycle()
            val eqState by viewModel.equalizerState.collectAsStateWithLifecycle()

            VKPrimeTheme(settings = settings) {
                Box(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        uiState = uiState,
                        settings = settings,
                        playback = playback,
                        onPlayFromList = viewModel::playFromList,
                        onOpenPlaylist = viewModel::openPlaylist,
                        onAddTrackToMyMusic = viewModel::addTrackToMyMusic,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onExecuteSearch = viewModel::executeSearch,
                        onRefreshLibrary = viewModel::loadLibrary,
                        onTogglePlay = { viewModel.playerController.togglePlayPause() },
                        onSkipNext = { viewModel.playerController.skipNext() },
                        onSkipPrev = { viewModel.playerController.skipPrevious() },
                        onExpandPlayer = { viewModel.setPlayerSheetVisible(true) },
                        onOpenEqualizer = { viewModel.setEqualizerVisible(true) },
                        onOpenVkAuth = viewModel::openVkAuthScreen,
                        onLogoutVk = viewModel::logoutVk,
                        onClearCache = viewModel::clearAudioCache,
                        onCheckUpdates = { viewModel.checkRemoteUpdatesAndAnnouncements(forceShow = true) },
                        onOpenTelegram = { url -> openExternalUrl(url) },
                        onUpdateSettings = viewModel::updateSettings,
                        onSecretOwnerTriggered = viewModel::triggerSecretOwnerUnlock,
                        onClearStatusMessage = viewModel::clearStatusMessage
                    )

                    AnimatedVisibility(
                        visible = uiState.showPlayerSheet && playback.currentTrack != null,
                        enter = slideInVertically { it },
                        exit = slideOutVertically { it }
                    ) {
                        BackHandler { viewModel.setPlayerSheetVisible(false) }
                        FullScreenPlayer(
                            playback = playback,
                            settings = settings,
                            lyrics = uiState.activeLyrics,
                            isLoadingLyrics = uiState.isLoadingLyrics,
                            onCollapse = { viewModel.setPlayerSheetVisible(false) },
                            onTogglePlay = { viewModel.playerController.togglePlayPause() },
                            onNext = { viewModel.playerController.skipNext() },
                            onPrev = { viewModel.playerController.skipPrevious() },
                            onSeek = { viewModel.playerController.seekTo(it) },
                            onToggleShuffle = { viewModel.playerController.toggleShuffle() },
                            onCycleRepeat = { viewModel.playerController.cycleRepeatMode() },
                            onSetSpeed = { viewModel.playerController.setPlaybackSpeed(it) },
                            onSetSleepTimer = { viewModel.playerController.setSleepTimer(it) },
                            onOpenEqualizer = { viewModel.setEqualizerVisible(true) },
                            onLoadLyrics = viewModel::loadLyricsForCurrentTrack,
                            onCloseLyrics = viewModel::clearLyrics
                        )
                    }

                    AnimatedVisibility(
                        visible = uiState.showVkAuthScreen,
                        enter = slideInVertically { it },
                        exit = slideOutVertically { it }
                    ) {
                        BackHandler { viewModel.closeVkAuthScreen() }
                        VkAuthScreen(
                            onTokenCaptured = viewModel::onVkTokenReceived,
                            onClose = viewModel::closeVkAuthScreen
                        )
                    }

                    if (uiState.showWelcomeDialog) {
                        WelcomeDialog(
                            onLoginVk = { viewModel.dismissWelcome(openVkAuth = true) },
                            onContinueDemo = { viewModel.dismissWelcome(openVkAuth = false) }
                        )
                    }

                    uiState.activeUpdateDialog?.let { upd ->
                        UpdateBottomSheet(
                            updateInfo = upd,
                            onDismiss = viewModel::dismissUpdateDialog,
                            onUpdateClick = { url ->
                                viewModel.dismissUpdateDialog()
                                openExternalUrl(url.ifBlank { settings.telegramChannelUrl })
                            }
                        )
                    }

                    uiState.activeAnnouncementDialog?.let { ann ->
                        AnnouncementDialog(
                            announcement = ann,
                            onOpenTelegram = { url -> openExternalUrl(url) },
                            onDismiss = viewModel::dismissAnnouncementDialog
                        )
                    }

                    if (uiState.showEqualizerSheet) {
                        EqualizerBottomSheet(
                            eqState = eqState,
                            onUpdateEq = viewModel::updateEqualizer,
                            onDismiss = { viewModel.setEqualizerVisible(false) }
                        )
                    }

                    if (uiState.showOwnerPinDialog) {
                        OwnerPinDialog(
                            onDismiss = viewModel::closeOwnerPinDialog,
                            onSuccess = viewModel::onOwnerPinVerified
                        )
                    }

                    if (uiState.showOwnerPanelSheet) {
                        OwnerPanelSheet(
                            settings = settings,
                            publishStatus = uiState.ownerPublishStatus,
                            isPublishing = uiState.isPublishingOwnerAction,
                            onDismiss = viewModel::closeOwnerPanel,
                            onPreviewAnnouncement = viewModel::previewAnnouncementLocally,
                            onPreviewUpdate = viewModel::previewUpdateLocally,
                            onPublishGlobal = viewModel::publishGlobalFromOwner
                        )
                    }
                }
            }
        }
    }

    private fun openExternalUrl(rawUrl: String) {
        try {
            val safe = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
                rawUrl
            } else {
                "https://$rawUrl"
            }
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe)))
        } catch (_: Exception) {
        }
    }
}
