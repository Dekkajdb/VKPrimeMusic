package com.vkprime.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Album
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.PlaybackState
import com.vkprime.music.model.Playlist
import com.vkprime.music.model.Track
import com.vkprime.music.ui.components.PrimeCard
import com.vkprime.music.ui.components.TrackRowItem
import com.vkprime.music.ui.theme.LocalPrimeDesign

@Composable
fun ExploreScreen(
    playlists: List<Playlist>,
    recommendations: List<Track>,
    popularTracks: List<Track>,
    playback: PlaybackState,
    settings: AppSettings,
    onOpenPlaylist: (Playlist) -> Unit,
    onPlayTrack: (List<Track>, Int) -> Unit,
    onAddToMyMusic: (Track) -> Unit
) {
    val tokens = LocalPrimeDesign.current
    var selectedSection by remember { mutableIntStateOf(0) }
    val activeTracks = if (selectedSection == 0) recommendations else popularTracks

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        if (playlists.isNotEmpty()) {
            item {
                Text(
                    text = "Плейлисты",
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                    color = tokens.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(playlists, key = { "${it.ownerId}_${it.id}" }) { pl ->
                        PrimeCard(
                            modifier = Modifier.width(152.dp),
                            onClick = { onOpenPlaylist(pl) }
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(132.dp)
                                        .clip(RoundedCornerShape(settings.coverCornerRadiusDp.dp))
                                        .background(tokens.surfaceElevated),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!pl.coverUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = pl.coverUrl,
                                            contentDescription = pl.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.Album,
                                            null,
                                            tint = tokens.accent,
                                            modifier = Modifier.size(44.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = pl.title,
                                    color = tokens.textPrimary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pl.count} треков",
                                    color = tokens.textSecondary,
                                    fontSize = 12.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    label = { Text("Рекомендации") }
                )
                FilterChip(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    label = { Text("Популярное / Чарт") }
                )
            }
        }

        itemsIndexed(activeTracks, key = { idx, t -> "${t.id}_exp_$idx" }) { index, track ->
            TrackRowItem(
                track = track,
                isCurrent = playback.currentTrack?.id == track.id,
                isPlaying = playback.isPlaying,
                settings = settings,
                onClick = { onPlayTrack(activeTracks, index) },
                onAddToMyMusic = { onAddToMyMusic(track) }
            )
        }
    }
}
