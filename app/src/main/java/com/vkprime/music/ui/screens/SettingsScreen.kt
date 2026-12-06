package com.vkprime.music.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cached
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vkprime.music.BuildConfig
import com.vkprime.music.model.AccentPreset
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.DesignStyle
import com.vkprime.music.model.ListDensity
import com.vkprime.music.model.MiniPlayerStyle
import com.vkprime.music.model.PlayerBackgroundStyle
import com.vkprime.music.model.VkUser
import com.vkprime.music.ui.components.PrimeCard
import com.vkprime.music.ui.theme.LocalPrimeDesign

@Composable
fun SettingsScreen(
    settings: AppSettings,
    user: VkUser,
    isLoggedIn: Boolean,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onOpenVkAuth: () -> Unit,
    onLogoutVk: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onClearCache: () -> Unit,
    onCheckUpdates: () -> Unit,
    onOpenTelegram: (String) -> Unit,
    onSecretOwnerTriggered: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    var secretTapCount by remember { mutableIntStateOf(0) }
    var lastTapMs by remember { mutableLongStateOf(0L) }
    var tgUrlDraft by remember(settings.telegramChannelUrl) { mutableStateOf(settings.telegramChannelUrl) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            PrimeCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isLoggedIn) user.fullName else "Гостевой режим (Демо)",
                            style = MaterialTheme.typography.titleMedium,
                            color = tokens.textPrimary
                        )
                        Text(
                            text = if (isLoggedIn) "ВКонтакте подключён • Без рекламы" else "Войдите для загрузки своей музыки",
                            style = MaterialTheme.typography.bodyMedium,
                            color = tokens.textSecondary
                        )
                    }
                    if (isLoggedIn) {
                        OutlinedButton(onClick = onLogoutVk) {
                            Icon(Icons.Rounded.Logout, null, modifier = Modifier.size(16.dp), tint = tokens.accent)
                            Spacer(Modifier.width(6.dp))
                            Text("Выйти", color = tokens.accent)
                        }
                    } else {
                        Button(
                            onClick = onOpenVkAuth,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accent,
                                contentColor = tokens.onAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Login, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Войти", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(icon = Icons.Rounded.Palette, title = "Визуальный движок и стиль")
            Spacer(Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DesignStyle.entries.forEach { style ->
                    val selected = settings.designStyle == style
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(tokens.cardCorner))
                            .clickable { onUpdateSettings { it.copy(designStyle = style) } },
                        shape = RoundedCornerShape(tokens.cardCorner),
                        color = if (selected) tokens.accent.copy(alpha = 0.16f) else tokens.surfaceCard,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.75.dp,
                            color = if (selected) tokens.accent else tokens.divider
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = style.title,
                                    color = if (selected) tokens.accent else tokens.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = style.subtitle,
                                    color = tokens.textSecondary,
                                    fontSize = 12.5.sp
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.Check, null, tint = tokens.accent)
                            }
                        }
                    }
                }
            }
        }

        item {
            PrimeCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Акцентная палитра", fontWeight = FontWeight.SemiBold, color = tokens.textPrimary)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(AccentPreset.entries) { preset ->
                            val isSel = settings.accentPreset == preset && !settings.dynamicColor
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.clickable {
                                    onUpdateSettings { it.copy(accentPreset = preset, dynamicColor = false) }
                                }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(preset.primaryHex))
                                        .then(
                                            if (isSel) Modifier.border(2.5.dp, Color.White, CircleShape)
                                            else Modifier
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSel) {
                                        Icon(Icons.Rounded.Check, null, tint = Color.Black, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(preset.title, fontSize = 11.sp, color = tokens.textSecondary)
                            }
                        }
                    }

                    HorizontalDivider(color = tokens.divider)

                    ToggleRow(
                        title = "Динамические цвета Monet (Android 12+)",
                        subtitle = "Подстраивает палитру под ваши обои рабочего стола",
                        checked = settings.dynamicColor,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(dynamicColor = v) } }
                    )

                    ToggleRow(
                        title = "AMOLED Чистый чёрный",
                        subtitle = "Максимальный контраст и экономия заряда",
                        checked = settings.amoledBlack,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(amoledBlack = v) } }
                    )

                    ToggleRow(
                        title = "Анимация масштаба обложки",
                        subtitle = "Обложка плавно сжимается при постановке на паузу",
                        checked = settings.animateCoverScale,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(animateCoverScale = v) } }
                    )

                    ToggleRow(
                        title = "Подписи в нижней навигации",
                        subtitle = "Отключите для ультра-чистой нижней панели",
                        checked = settings.showBottomBarLabels,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showBottomBarLabels = v) } }
                    )

                    ToggleRow(
                        title = "Длительность треков в списках",
                        subtitle = "Показывать время звучания справа от названия",
                        checked = settings.showTrackDuration,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(showTrackDuration = v) } }
                    )

                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Скругление обложек", color = tokens.textPrimary)
                            Text("${settings.coverCornerRadiusDp} dp", color = tokens.accent, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = settings.coverCornerRadiusDp.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(coverCornerRadiusDp = v.toInt()) } },
                            valueRange = 0f..28f,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )
                    }

                    Text("Стиль мини-плеера", fontWeight = FontWeight.Medium, color = tokens.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniPlayerStyle.entries.forEach { m ->
                            FilterChip(
                                selected = settings.miniPlayerStyle == m,
                                onClick = { onUpdateSettings { it.copy(miniPlayerStyle = m) } },
                                label = { Text(m.title.substringBefore(" "), fontSize = 12.sp) }
                            )
                        }
                    }

                    Text("Фон экрана плеера", fontWeight = FontWeight.Medium, color = tokens.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PlayerBackgroundStyle.entries.forEach { bg ->
                            FilterChip(
                                selected = settings.playerBgStyle == bg,
                                onClick = { onUpdateSettings { it.copy(playerBgStyle = bg) } },
                                label = { Text(bg.title.substringBefore(" "), fontSize = 12.sp) }
                            )
                        }
                    }

                    Text("Плотность списка треков", fontWeight = FontWeight.Medium, color = tokens.textPrimary)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ListDensity.entries.forEach { d ->
                            FilterChip(
                                selected = settings.listDensity == d,
                                onClick = { onUpdateSettings { it.copy(listDensity = d) } },
                                label = { Text(d.title.substringBefore(" "), fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(icon = Icons.Rounded.Tune, title = "Аудиодвижок Media3 (ExoPlayer)")
            Spacer(Modifier.height(8.dp))
            PrimeCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Кроссфейд между треками", color = tokens.textPrimary)
                            Text(
                                if (settings.crossfadeSeconds == 0) "Выкл" else "${settings.crossfadeSeconds} сек",
                                color = tokens.accent,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Slider(
                            value = settings.crossfadeSeconds.toFloat(),
                            onValueChange = { v -> onUpdateSettings { it.copy(crossfadeSeconds = v.toInt()) } },
                            valueRange = 0f..12f,
                            steps = 11,
                            colors = SliderDefaults.colors(thumbColor = tokens.accent, activeTrackColor = tokens.accent)
                        )
                    }

                    ToggleRow(
                        title = "Пропуск тишины",
                        subtitle = "Убирает длинные паузы в начале и конце композиций",
                        checked = settings.skipSilence,
                        onCheckedChange = { v -> onUpdateSettings { it.copy(skipSilence = v) } }
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onOpenEqualizer,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(tokens.buttonCorner),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accent,
                                contentColor = tokens.onAccent
                            )
                        ) {
                            Icon(Icons.Rounded.Equalizer, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Эквалайзер", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onClearCache,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(tokens.buttonCorner)
                        ) {
                            Icon(Icons.Rounded.Cached, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Очистить кэш", color = tokens.accent)
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(icon = Icons.Rounded.Send, title = "Telegram-канал и обновления")
            Spacer(Modifier.height(8.dp))
            PrimeCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = tgUrlDraft,
                        onValueChange = {
                            tgUrlDraft = it
                            onUpdateSettings { s -> s.copy(telegramChannelUrl = it.trim()) }
                        },
                        label = { Text("Ссылка на Telegram-канал обновлений") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenTelegram(settings.telegramChannelUrl) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(tokens.buttonCorner),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tokens.accent,
                                contentColor = tokens.onAccent
                            )
                        ) {
                            Icon(Icons.Rounded.OpenInNew, null, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Открыть ТГ", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onCheckUpdates,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(tokens.buttonCorner)
                        ) {
                            Icon(Icons.Rounded.SystemUpdate, null, tint = tokens.accent, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Обновления", color = tokens.accent)
                        }
                    }
                }
            }
        }

        item {
            SectionTitle(icon = Icons.Rounded.Info, title = "О приложении")
            Spacer(Modifier.height(8.dp))
            PrimeCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("VK Prime Music", fontWeight = FontWeight.Bold, color = tokens.textPrimary, fontSize = 16.sp)
                    Text(
                        "Версия: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        color = tokens.textSecondary,
                        fontSize = 13.sp
                    )
                    HorizontalDivider(color = tokens.divider, modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "Сборка движка: Media3 1.5.0 • Compose Material3",
                        color = tokens.textSecondary.copy(alpha = 0.78f),
                        fontSize = 12.5.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() }
                            ) {
                                val now = System.currentTimeMillis()
                                if (now - lastTapMs > 1800L) {
                                    secretTapCount = 1
                                } else {
                                    secretTapCount++
                                }
                                lastTapMs = now
                                if (secretTapCount >= 7) {
                                    secretTapCount = 0
                                    onSecretOwnerTriggered()
                                }
                            }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        item { Spacer(Modifier.height(120.dp)) }
    }
}

@Composable
private fun SectionTitle(icon: ImageVector, title: String) {
    val tokens = LocalPrimeDesign.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = tokens.accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = tokens.textPrimary
        )
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val tokens = LocalPrimeDesign.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = tokens.textPrimary, fontWeight = FontWeight.Medium, fontSize = 14.5.sp)
            Text(subtitle, color = tokens.textSecondary, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
