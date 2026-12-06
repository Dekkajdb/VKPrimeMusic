package com.vkprime.music.ui.screens

import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.palette.graphics.Palette
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.DesignStyle
import com.vkprime.music.model.PlaybackState
import com.vkprime.music.model.PlayerBackgroundStyle
import com.vkprime.music.model.RepeatModeState
import com.vkprime.music.ui.components.formatDurationMs
import com.vkprime.music.ui.theme.LocalPrimeDesign
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun FullScreenPlayer(
    playback: PlaybackState,
    settings: AppSettings,
    lyrics: String?,
    isLoadingLyrics: Boolean,
    onCollapse: () -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onSeek: (Long) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onSetSpeed: (Float) -> Unit,
    onSetSleepTimer: (Int) -> Unit,
    onOpenEqualizer: () -> Unit,
    onLoadLyrics: () -> Unit,
    onCloseLyrics: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    val context = LocalContext.current
    val track = playback.currentTrack ?: return

    var dominantColor by remember { mutableStateOf(tokens.surfaceElevated) }
    var showLyricsView by remember { mutableStateOf(false) }
    var showSpeedMenu by remember { mutableStateOf(false) }
    var showTimerMenu by remember { mutableStateOf(false) }

    LaunchedEffect(track.coverUrl, settings.playerBgStyle) {
        if (track.coverUrl.isNullOrBlank() || settings.playerBgStyle == PlayerBackgroundStyle.SOLID_DARK) {
            dominantColor = tokens.surfaceElevated
            return@LaunchedEffect
        }
        val extracted = withContext(Dispatchers.IO) {
            try {
                val loader = ImageLoader(context)
                val req = ImageRequest.Builder(context)
                    .data(track.coverUrl)
                    .allowHardware(false)
                    .size(200)
                    .build()
                val res = loader.execute(req)
                val bmp = ((res as? SuccessResult)?.drawable as? BitmapDrawable)?.bitmap
                if (bmp != null) {
                    val palette = Palette.from(bmp).generate()
                    val argb = palette.getDarkVibrantColor(
                        palette.getDarkMutedColor(
                            palette.getDominantColor(0xFF2B231C.toInt())
                        )
                    )
                    Color(argb)
                } else null
            } catch (_: Exception) {
                null
            }
        }
        if (extracted != null) dominantColor = extracted
    }

    val animatedBgTop by animateColorAsState(
        targetValue = when {
            settings.designStyle == DesignStyle.MINIMAL -> Color.Black
            settings.playerBgStyle == PlayerBackgroundStyle.SOLID_DARK -> tokens.background
            else -> dominantColor.copy(alpha = 0.88f)
        },
        label = "playerBgTop"
    )

    val coverScale by animateFloatAsState(
        targetValue = if (!settings.animateCoverScale || playback.isPlaying) 1.0f else 0.89f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "coverScale"
    )

    var isSeeking by remember { mutableStateOf(false) }
    var sliderPos by remember { mutableFloatStateOf(0f) }
    val durationMs = playback.durationMs.coerceAtLeast(1000L)
    val displayPosMs = if (isSeeking) (sliderPos * durationMs).toLong() else playback.positionMs

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(animatedBgTop, tokens.background, tokens.background)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onCollapse) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Свернуть",
                        tint = tokens.textPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "VK PRIME ENGINE",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        color = tokens.accent
                    )
                    if (playback.sleepTimerRemainingMin > 0) {
                        Text(
                            text = "Таймер сна: ${playback.sleepTimerRemainingMin} мин",
                            fontSize = 11.sp,
                            color = tokens.textSecondary
                        )
                    }
                }

                IconButton(onClick = onOpenEqualizer) {
                    Icon(
                        Icons.Rounded.Equalizer,
                        contentDescription = "Эквалайзер",
                        tint = tokens.textPrimary
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                if (showLyricsView) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(settings.coverCornerRadiusDp.dp),
                        color = Color.Black.copy(alpha = 0.35f)
                    ) {
                        if (isLoadingLyrics) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = tokens.accent)
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(20.dp)
                            ) {
                                Text(
                                    text = lyrics ?: "Текст песни загружается...",
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = 17.sp,
                                        lineHeight = 26.sp
                                    ),
                                    color = tokens.textPrimary
                                )
                            }
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .aspectRatio(1f)
                            .scale(coverScale)
                            .clip(RoundedCornerShape(settings.coverCornerRadiusDp.dp))
                            .background(tokens.surfaceCard)
                            .then(
                                if (settings.designStyle == DesignStyle.FLUENT) {
                                    Modifier.border(
                                        1.dp,
                                        Color.White.copy(alpha = 0.22f),
                                        RoundedCornerShape(settings.coverCornerRadiusDp.dp)
                                    )
                                } else Modifier
                            ),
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
                            Icon(
                                Icons.Rounded.MusicNote,
                                null,
                                tint = tokens.accent,
                                modifier = Modifier.size(84.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                    color = tokens.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp),
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(Modifier.height(14.dp))

            Slider(
                value = if (isSeeking) sliderPos else (playback.positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f),
                onValueChange = {
                    isSeeking = true
                    sliderPos = it
                },
                onValueChangeFinished = {
                    isSeeking = false
                    onSeek((sliderPos * durationMs).toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = tokens.accent,
                    activeTrackColor = tokens.accent,
                    inactiveTrackColor = tokens.textSecondary.copy(alpha = 0.28f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatDurationMs(displayPosMs),
                    fontSize = 12.sp,
                    color = tokens.textSecondary
                )
                Text(
                    text = formatDurationMs(durationMs),
                    fontSize = 12.sp,
                    color = tokens.textSecondary
                )
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onToggleShuffle) {
                    Icon(
                        Icons.Rounded.Shuffle,
                        contentDescription = "Перемешать",
                        tint = if (playback.shuffleEnabled) tokens.accent else tokens.textSecondary
                    )
                }

                IconButton(onClick = onPrev, modifier = Modifier.size(54.dp)) {
                    Icon(
                        Icons.Rounded.SkipPrevious,
                        contentDescription = "Назад",
                        tint = tokens.textPrimary,
                        modifier = Modifier.size(38.dp)
                    )
                }

                Surface(
                    shape = if (settings.designStyle == DesignStyle.FLUENT) RoundedCornerShape(20.dp) else CircleShape,
                    color = tokens.accent,
                    modifier = Modifier
                        .size(72.dp)
                        .clickable { onTogglePlay() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (playback.isBuffering) {
                            CircularProgressIndicator(
                                color = tokens.onAccent,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(30.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Пауза / Плей",
                                tint = tokens.onAccent,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }

                IconButton(onClick = onNext, modifier = Modifier.size(54.dp)) {
                    Icon(
                        Icons.Rounded.SkipNext,
                        contentDescription = "Вперёд",
                        tint = tokens.textPrimary,
                        modifier = Modifier.size(38.dp)
                    )
                }

                IconButton(onClick = onCycleRepeat) {
                    Icon(
                        imageVector = if (playback.repeatMode == RepeatModeState.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                        contentDescription = "Повтор",
                        tint = if (playback.repeatMode != RepeatModeState.OFF) tokens.accent else tokens.textSecondary
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    showLyricsView = !showLyricsView
                    if (showLyricsView) onLoadLyrics() else onCloseLyrics()
                }) {
                    Icon(
                        Icons.Rounded.Lyrics,
                        contentDescription = "Текст песни",
                        tint = if (showLyricsView) tokens.accent else tokens.textSecondary
                    )
                }

                Box {
                    IconButton(onClick = { showSpeedMenu = true }) {
                        Icon(
                            Icons.Rounded.Speed,
                            contentDescription = "Скорость",
                            tint = if (playback.playbackSpeed != 1.0f) tokens.accent else tokens.textSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = showSpeedMenu,
                        onDismissRequest = { showSpeedMenu = false },
                        containerColor = tokens.surfaceElevated
                    ) {
                        listOf(0.75f, 0.9f, 1.0f, 1.15f, 1.25f, 1.5f, 2.0f).forEach { sp ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        "${sp}x",
                                        color = if (playback.playbackSpeed == sp) tokens.accent else tokens.textPrimary,
                                        fontWeight = if (playback.playbackSpeed == sp) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                onClick = {
                                    showSpeedMenu = false
                                    onSetSpeed(sp)
                                }
                            )
                        }
                    }
                }

                Box {
                    IconButton(onClick = { showTimerMenu = true }) {
                        Icon(
                            Icons.Rounded.Bedtime,
                            contentDescription = "Таймер сна",
                            tint = if (playback.sleepTimerRemainingMin > 0) tokens.accent else tokens.textSecondary
                        )
                    }
                    DropdownMenu(
                        expanded = showTimerMenu,
                        onDismissRequest = { showTimerMenu = false },
                        containerColor = tokens.surfaceElevated
                    ) {
                        listOf(0 to "Выключить", 15 to "15 минут", 30 to "30 минут", 45 to "45 минут", 60 to "1 час").forEach { (min, label) ->
                            DropdownMenuItem(
                                text = { Text(label, color = tokens.textPrimary) },
                                onClick = {
                                    showTimerMenu = false
                                    onSetSleepTimer(min)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
