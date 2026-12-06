package com.vkprime.music.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explicit
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.DesignStyle
import com.vkprime.music.model.Track
import com.vkprime.music.ui.theme.LocalPrimeDesign

fun formatDuration(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val m = safe / 60
    val s = safe % 60
    return "%d:%02d".format(m, s)
}

fun formatDurationMs(ms: Long): String {
    return formatDuration((ms / 1000L).toInt())
}

@Composable
fun PrimeCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    val shape = RoundedCornerShape(tokens.cardCorner)
    val border = if (tokens.borderWidth > 0.dp) {
        BorderStroke(tokens.borderWidth, tokens.borderStroke)
    } else null

    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.clip(shape).clickable { onClick() } else Modifier
        ),
        shape = shape,
        color = tokens.surfaceCard,
        border = border,
        content = content
    )
}

@Composable
fun TrackRowItem(
    track: Track,
    isCurrent: Boolean,
    isPlaying: Boolean,
    settings: AppSettings,
    onClick: () -> Unit,
    onAddToMyMusic: (() -> Unit)? = null
) {
    val tokens = LocalPrimeDesign.current
    var menuExpanded by remember { mutableStateOf(false) }

    val coverSize = settings.listDensity.coverDp.dp
    val vertPad = settings.listDensity.verticalPaddingDp.dp
    val coverRadius = (settings.coverCornerRadiusDp * 0.65f).dp.coerceIn(2.dp, 20.dp)

    val rowBg = when {
        isCurrent && tokens.style == DesignStyle.FLUENT -> tokens.accent.copy(alpha = 0.14f)
        isCurrent -> tokens.accent.copy(alpha = 0.10f)
        else -> Color.Transparent
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (tokens.style == DesignStyle.MINIMAL) 8.dp else 12.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(tokens.cardCorner * 0.7f))
                .background(rowBg)
                .then(
                    if (isCurrent && tokens.style == DesignStyle.FLUENT) {
                        Modifier.border(
                            1.dp,
                            tokens.accent.copy(alpha = 0.35f),
                            RoundedCornerShape(tokens.cardCorner * 0.7f)
                        )
                    } else Modifier
                )
                .clickable { onClick() }
                .padding(horizontal = 10.dp, vertical = vertPad),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(coverSize)
                    .clip(RoundedCornerShape(coverRadius))
                    .background(tokens.surfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                if (!track.coverUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = track.coverUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(coverSize)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = tokens.accent.copy(alpha = 0.75f),
                        modifier = Modifier.size(24.dp)
                    )
                }

                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.48f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Rounded.GraphicEq else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = tokens.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 15.sp,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isCurrent) tokens.accent else tokens.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (track.isExplicit) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Explicit,
                            contentDescription = "Explicit",
                            tint = tokens.textSecondary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                    color = tokens.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (settings.showTrackDuration && track.durationSec > 0) {
                Text(
                    text = formatDuration(track.durationSec),
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                    color = tokens.textSecondary,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "Меню",
                        tint = tokens.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = tokens.surfaceElevated
                ) {
                    DropdownMenuItem(
                        text = { Text("Воспроизвести", color = tokens.textPrimary) },
                        leadingIcon = {
                            Icon(Icons.Rounded.PlayArrow, null, tint = tokens.accent)
                        },
                        onClick = {
                            menuExpanded = false
                            onClick()
                        }
                    )
                    if (onAddToMyMusic != null) {
                        DropdownMenuItem(
                            text = { Text("Добавить в Мою музыку", color = tokens.textPrimary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Add, null, tint = tokens.accent)
                            },
                            onClick = {
                                menuExpanded = false
                                onAddToMyMusic()
                            }
                        )
                    }
                }
            }
        }

        if (tokens.style == DesignStyle.MINIMAL) {
            HorizontalDivider(
                color = tokens.divider,
                thickness = 0.5.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}
