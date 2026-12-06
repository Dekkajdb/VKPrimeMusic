package com.vkprime.music.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.PlaybackState
import com.vkprime.music.model.Track
import com.vkprime.music.ui.components.PrimeCard
import com.vkprime.music.ui.components.TrackRowItem
import com.vkprime.music.ui.theme.LocalPrimeDesign

@Composable
fun HomeScreen(
    tracks: List<Track>,
    isLoggedIn: Boolean,
    isLoading: Boolean,
    playback: PlaybackState,
    settings: AppSettings,
    onPlayTrack: (List<Track>, Int) -> Unit,
    onShufflePlay: (List<Track>) -> Unit,
    onOpenVkAuth: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onRefresh: () -> Unit
) {
    val tokens = LocalPrimeDesign.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 140.dp)
    ) {
        if (!isLoggedIn) {
            item {
                PrimeCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Войдите в ВКонтакте",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Сейчас открыты демо-треки. Авторизуйтесь в VK, чтобы загрузить всю вашу медиатеку, плейлисты и рекомендации без рекламы.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onOpenVkAuth,
                            shape = RoundedCornerShape(tokens.buttonCorner),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accent,
                                contentColor = tokens.onAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Login, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Войти в VK", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { if (tracks.isNotEmpty()) onPlayTrack(tracks, 0) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(tokens.buttonCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accent,
                        contentColor = tokens.onAccent
                    )
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Слушать", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { if (tracks.isNotEmpty()) onShufflePlay(tracks.shuffled()) },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp),
                    shape = RoundedCornerShape(tokens.buttonCorner)
                ) {
                    Icon(Icons.Rounded.Shuffle, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Вперемешку", color = tokens.accent, fontWeight = FontWeight.SemiBold)
                }

                IconButton(onClick = onOpenEqualizer) {
                    Icon(Icons.Rounded.Equalizer, "Эквалайзер", tint = tokens.accent)
                }
            }
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isLoggedIn) "Моя музыка (${tracks.size})" else "Демо-коллекция (${tracks.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = tokens.textPrimary
                )
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, "Обновить", tint = tokens.textSecondary)
                }
            }
        }

        if (isLoading && tracks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = tokens.accent)
                }
            }
        } else {
            itemsIndexed(tracks, key = { idx, t -> "${t.id}_$idx" }) { index, track ->
                TrackRowItem(
                    track = track,
                    isCurrent = playback.currentTrack?.id == track.id,
                    isPlaying = playback.isPlaying,
                    settings = settings,
                    onClick = { onPlayTrack(tracks, index) }
                )
            }
        }
    }
}
