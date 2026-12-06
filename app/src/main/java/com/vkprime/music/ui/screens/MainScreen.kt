package com.vkprime.music.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vkprime.music.AppConfig
import com.vkprime.music.R
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.DesignStyle
import com.vkprime.music.model.MiniPlayerStyle
import com.vkprime.music.model.PlaybackState
import com.vkprime.music.model.Playlist
import com.vkprime.music.model.Track
import com.vkprime.music.ui.theme.LocalPrimeDesign
import com.vkprime.music.ui.viewmodel.MainUiState

@Composable
fun MainScreen(
    uiState: MainUiState,
    settings: AppSettings,
    playback: PlaybackState,
    onPlayFromList: (List<Track>, Int) -> Unit,
    onOpenPlaylist: (Playlist) -> Unit,
    onAddTrackToMyMusic: (Track) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onExecuteSearch: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onTogglePlay: () -> Unit,
    onSkipNext: () -> Unit,
    onSkipPrev: () -> Unit,
    onExpandPlayer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenVkAuth: () -> Unit,
    onLogoutVk: () -> Unit,
    onClearCache: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenTelegram: (String) -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onSecretOwnerTriggered: () -> Unit,
    onClearStatusMessage: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    var currentTab by remember { mutableIntStateOf(0) }
    var topMenuExpanded by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearStatusMessage()
        }
    }

    Scaffold(
        containerColor = tokens.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    Surface(
                        shape = RoundedCornerShape(
                            if (settings.designStyle == DesignStyle.MINIMAL) 8.dp else 24.dp
                        ),
                        color = tokens.surfaceCard,
                        border = if (tokens.borderWidth > 0.dp) BorderStroke(tokens.borderWidth, tokens.borderStroke) else null,
                        modifier = Modifier.clickable { topMenuExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_vk_prime_logo),
                                contentDescription = "VK Prime",
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = AppConfig.APP_DISPLAY_NAME,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = tokens.textPrimary
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = tokens.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = topMenuExpanded,
                        onDismissRequest = { topMenuExpanded = false },
                        containerColor = tokens.surfaceElevated
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (uiState.isLoggedIn) uiState.user.fullName else "Войти в ВКонтакте",
                                    color = tokens.textPrimary
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Login, null, tint = tokens.accent) },
                            onClick = {
                                topMenuExpanded = false
                                onOpenVkAuth()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Telegram-канал", color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Send, null, tint = tokens.accent) },
                            onClick = {
                                topMenuExpanded = false
                                onOpenTelegram(settings.telegramChannelUrl)
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Проверить обновления", color = tokens.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.SystemUpdate, null, tint = tokens.accent) },
                            onClick = {
                                topMenuExpanded = false
                                onCheckUpdates()
                            }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = tokens.surfaceCard,
                    modifier = Modifier.clickable { onOpenTelegram(settings.telegramChannelUrl) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Rounded.Send,
                            contentDescription = "Telegram",
                            tint = tokens.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text("TG", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tokens.accent)
                    }
                }
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .navigationBarsPadding()
            ) {
                AnimatedVisibility(
                    visible = playback.currentTrack != null,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut()
                ) {
                    playback.currentTrack?.let { track ->
                        MiniPlayerBar(
                            track = track,
                            playback = playback,
                            settings = settings,
                            onExpand = onExpandPlayer,
                            onTogglePlay = onTogglePlay,
                            onNext = onSkipNext,
                            onPrev = onSkipPrev
                        )
                    }
                }

                NavigationBar(
                    containerColor = if (settings.designStyle == DesignStyle.MINIMAL) Color.Black else tokens.surfaceCard,
                    tonalElevation = 0.dp
                ) {
                    val tabs = listOf(
                        Triple(0, "Главная", Icons.Rounded.LibraryMusic),
                        Triple(1, "Обзор", Icons.Rounded.Explore),
                        Triple(2, "Поиск", Icons.Rounded.Search),
                        Triple(3, "Кастом", Icons.Rounded.Settings)
                    )
                    tabs.forEach { (idx, label, icon) ->
                        NavigationBarItem(
                            selected = currentTab == idx,
                            onClick = { currentTab = idx },
                            icon = { Icon(icon, contentDescription = label) },
                            label = if (settings.showBottomBarLabels) {
                                { Text(label, fontSize = 11.5.sp) }
                            } else null,
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = tokens.onAccent,
                                selectedTextColor = tokens.accent,
                                indicatorColor = tokens.accent,
                                unselectedIconColor = tokens.textSecondary,
                                unselectedTextColor = tokens.textSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            when (currentTab) {
                0 -> HomeScreen(
                    tracks = uiState.myTracks,
                    isLoggedIn = uiState.isLoggedIn,
                    isLoading = uiState.isLoadingLibrary,
                    playback = playback,
                    settings = settings,
                    onPlayTrack = onPlayFromList,
                    onShufflePlay = { shuffled -> onPlayFromList(shuffled, 0) },
                    onOpenVkAuth = onOpenVkAuth,
                    onOpenEqualizer = onOpenEqualizer,
                    onRefresh = onRefreshLibrary
                )

                1 -> ExploreScreen(
                    playlists = uiState.playlists,
                    recommendations = uiState.recommendations,
                    popularTracks = uiState.popularTracks,
                    playback = playback,
                    settings = settings,
                    onOpenPlaylist = onOpenPlaylist,
                    onPlayTrack = onPlayFromList,
                    onAddToMyMusic = onAddTrackToMyMusic
                )

                2 -> SearchScreen(
                    query = uiState.searchQuery,
                    results = uiState.searchResults,
                    isSearching = uiState.isSearching,
                    playback = playback,
                    settings = settings,
                    onQueryChange = onSearchQueryChange,
                    onSearch = onExecuteSearch,
                    onPlayTrack = onPlayFromList,
                    onAddToMyMusic = onAddTrackToMyMusic
                )

                3 -> SettingsScreen(
                    settings = settings,
                    user = uiState.user,
                    isLoggedIn = uiState.isLoggedIn,
                    onUpdateSettings = onUpdateSettings,
                    onOpenVkAuth = onOpenVkAuth,
                    onLogoutVk = onLogoutVk,
                    onOpenEqualizer = onOpenEqualizer,
                    onClearCache = onClearCache,
                    onCheckUpdates = onCheckUpdates,
                    onOpenTelegram = onOpenTelegram,
                    onSecretOwnerTriggered = onSecretOwnerTriggered
                )
            }
        }
    }
}

@Composable
private fun MiniPlayerBar(
    track: Track,
    playback: PlaybackState,
    settings: AppSettings,
    onExpand: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    var dragAccum by remember { mutableFloatStateOf(0f) }

    val horizontalPad = when (settings.miniPlayerStyle) {
        MiniPlayerStyle.FLOATING_PILL -> 12.dp
        MiniPlayerStyle.DOCKED_CLASSIC -> 0.dp
        MiniPlayerStyle.COMPACT_MINIMAL -> 8.dp
    }
    val shape = when (settings.miniPlayerStyle) {
        MiniPlayerStyle.FLOATING_PILL -> RoundedCornerShape(20.dp)
        MiniPlayerStyle.DOCKED_CLASSIC -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
        MiniPlayerStyle.COMPACT_MINIMAL -> RoundedCornerShape(10.dp)
    }

    val progress = if (playback.durationMs > 0L) {
        (playback.positionMs.toFloat() / playback.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = horizontalPad,
                vertical = if (settings.miniPlayerStyle == MiniPlayerStyle.DOCKED_CLASSIC) 0.dp else 6.dp
            )
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragAccum < -90f) onNext()
                        else if (dragAccum > 90f) onPrev()
                        dragAccum = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        dragAccum += dragAmount
                    }
                )
            }
            .clickable { onExpand() },
        shape = shape,
        color = tokens.surfaceElevated,
        border = BorderStroke(1.dp, tokens.borderStroke)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = if (settings.miniPlayerStyle == MiniPlayerStyle.COMPACT_MINIMAL) 6.dp else 9.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (settings.miniPlayerStyle == MiniPlayerStyle.COMPACT_MINIMAL) 36.dp else 44.dp)
                        .clip(RoundedCornerShape((settings.coverCornerRadiusDp * 0.6f).dp.coerceIn(4.dp, 14.dp)))
                        .background(tokens.surfaceCard),
                    contentAlignment = Alignment.Center
                ) {
                    if (!track.coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = track.coverUrl,
                            contentDescription = track.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.MusicNote, null, tint = tokens.accent, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        color = tokens.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        color = tokens.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(onClick = onTogglePlay) {
                    Icon(
                        imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = tokens.accent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = tokens.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp),
                color = tokens.accent,
                trackColor = tokens.divider
            )
        }
    }
}
