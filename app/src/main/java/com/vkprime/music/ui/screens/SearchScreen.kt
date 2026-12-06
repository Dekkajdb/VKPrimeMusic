package com.vkprime.music.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.PlaybackState
import com.vkprime.music.model.Track
import com.vkprime.music.ui.components.TrackRowItem
import com.vkprime.music.ui.theme.LocalPrimeDesign

@Composable
fun SearchScreen(
    query: String,
    results: List<Track>,
    isSearching: Boolean,
    playback: PlaybackState,
    settings: AppSettings,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onPlayTrack: (List<Track>, Int) -> Unit,
    onAddToMyMusic: (Track) -> Unit
) {
    val tokens = LocalPrimeDesign.current

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            placeholder = { Text("Поиск треков и исполнителей VK...") },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = tokens.accent) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, "Очистить", tint = tokens.textSecondary)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(tokens.buttonCorner),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearch() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )

        if (isSearching) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = tokens.accent)
            }
        } else if (results.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 60.dp, start = 24.dp, end = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (query.isBlank()) "Введите название трека или имя исполнителя и нажмите «Поиск»"
                    else "Ничего не найдено по запросу «$query»",
                    color = tokens.textSecondary
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 140.dp)
            ) {
                itemsIndexed(results, key = { idx, t -> "${t.id}_s_$idx" }) { index, track ->
                    TrackRowItem(
                        track = track,
                        isCurrent = playback.currentTrack?.id == track.id,
                        isPlaying = playback.isPlaying,
                        settings = settings,
                        onClick = { onPlayTrack(results, index) },
                        onAddToMyMusic = { onAddToMyMusic(track) }
                    )
                }
            }
        }
    }
}
