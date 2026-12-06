@file:OptIn(ExperimentalMaterial3Api::class)

package com.vkprime.music.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Equalizer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.vkprime.music.AppConfig
import com.vkprime.music.BuildConfig
import com.vkprime.music.R
import com.vkprime.music.model.AnnouncementInfo
import com.vkprime.music.model.AppSettings
import com.vkprime.music.model.EqualizerState
import com.vkprime.music.model.UpdateInfo
import com.vkprime.music.ui.theme.LocalPrimeDesign

@Composable
fun WelcomeDialog(
    onLoginVk: () -> Unit,
    onContinueDemo: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    Dialog(
        onDismissRequest = onContinueDemo,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(28.dp),
            color = tokens.surfaceCard,
            border = BorderStroke(1.dp, tokens.accent.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(
                            1.5.dp,
                            Brush.linearGradient(listOf(tokens.accent, tokens.secondaryAccent)),
                            RoundedCornerShape(22.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_vk_prime_logo),
                        contentDescription = "VK Prime Logo",
                        modifier = Modifier.matchParentSize()
                    )
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = "Добро пожаловать!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = tokens.textPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Вы скачали VK Prime.",
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 17.sp),
                    color = tokens.accent,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Слушайте музыку ВКонтакте бесплатно, без рекламы и ограничений. " +
                        "Флагманский аудиодвижок AndroidX Media3 обеспечивает молниеносную скорость, " +
                        "офлайн-кэширование, 5-полосный эквалайзер, кроссфейд и глубокую кастомизацию: " +
                        "переключайте дизайн между Material Design 3, Fluent Glass и Минимализмом в один тап.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = onLoginVk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(tokens.buttonCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accent,
                        contentColor = tokens.onAccent
                    )
                ) {
                    Icon(Icons.Rounded.Login, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Войти через ВКонтакте", fontWeight = FontWeight.Bold)
                }

                Spacer(Modifier.height(10.dp))

                TextButton(
                    onClick = onContinueDemo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Продолжить без входа (Демо)", color = tokens.textSecondary)
                }
            }
        }
    }
}

@Composable
fun UpdateBottomSheet(
    updateInfo: UpdateInfo,
    onDismiss: () -> Unit,
    onUpdateClick: (String) -> Unit
) {
    val tokens = LocalPrimeDesign.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A1713),
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = Color(0xFFBDB6AC),
                width = 36.dp,
                height = 4.dp
            )
        },
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Найдено обновление",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color(0xFFF6F1E9),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Обновитесь для получения новых функций и исправлений ошибок.",
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 14.5.sp),
                color = Color(0xFFB3ABA0),
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF26221C)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.5.dp, Color(0xFFEAE3D9), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Description,
                                contentDescription = null,
                                tint = Color(0xFFEAE3D9),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) -> ${updateInfo.versionName} (${updateInfo.versionCode})",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp
                            ),
                            color = Color(0xFFF2ECE4)
                        )
                    }

                    HorizontalDivider(color = Color(0x1EFFFFFF), thickness = 1.dp)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 270.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        updateInfo.changelog.forEach { bullet ->
                            Text(
                                text = "• $bullet",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                ),
                                color = Color(0xFFD2C9BE)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Отказываясь обновляться, вы также отказываетесь от любой поддержки до момента обновления вами приложения.",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp, lineHeight = 19.sp),
                color = Color(0xFFB3ABA0),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "Позже",
                        color = tokens.accent,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp
                    )
                }

                Button(
                    onClick = { onUpdateClick(updateInfo.downloadUrl) },
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accent,
                        contentColor = Color(0xFF1A140C)
                    ),
                    modifier = Modifier.height(46.dp)
                ) {
                    Text(
                        text = "Обновить",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AnnouncementDialog(
    announcement: AnnouncementInfo,
    onOpenTelegram: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = tokens.surfaceCard,
            border = BorderStroke(1.dp, tokens.accent.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(tokens.accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = tokens.accent,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = "Объявление!",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                    color = tokens.accent,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = tokens.surfaceElevated
                ) {
                    Text(
                        text = "«${announcement.text}»",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.5.sp,
                            lineHeight = 22.sp
                        ),
                        color = tokens.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (announcement.telegramUrl.isNotBlank()) {
                        OutlinedButton(
                            onClick = { onOpenTelegram(announcement.telegramUrl) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(tokens.buttonCorner),
                            border = BorderStroke(1.dp, tokens.accent.copy(alpha = 0.5f))
                        ) {
                            Text("Telegram", color = tokens.accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(tokens.buttonCorner),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = tokens.accent,
                            contentColor = tokens.onAccent
                        )
                    ) {
                        Text("Понятно", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerPinDialog(
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    var pinInput by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.surfaceCard,
        icon = { Icon(Icons.Rounded.Lock, null, tint = tokens.accent) },
        title = { Text("Доступ ограничен", color = tokens.textPrimary) },
        text = {
            Column {
                Text(
                    text = "Введите ключ владельца для входа в закрытую панель управления.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = tokens.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        isError = false
                    },
                    singleLine = true,
                    label = { Text("Пароль") },
                    isError = isError,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                if (isError) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Неверный пароль",
                        color = Color(0xFFFF6B7A),
                        fontSize = 12.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput == AppConfig.OWNER_SECRET_PIN) {
                        onSuccess()
                    } else {
                        isError = true
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.accent,
                    contentColor = tokens.onAccent
                )
            ) {
                Text("Войти")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = tokens.textSecondary)
            }
        }
    )
}

@Composable
fun OwnerPanelSheet(
    settings: AppSettings,
    publishStatus: String?,
    isPublishing: Boolean,
    onDismiss: () -> Unit,
    onPreviewAnnouncement: (String) -> Unit,
    onPreviewUpdate: (Int, String, String) -> Unit,
    onPublishGlobal: (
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
    ) -> Unit
) {
    val tokens = LocalPrimeDesign.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var announcementText by remember { mutableStateOf("") }
    var announcementEnabled by remember { mutableStateOf(true) }

    var nextVersionCode by remember { mutableStateOf((BuildConfig.VERSION_CODE + 100).toString()) }
    var nextVersionName by remember { mutableStateOf("1.1.0_prime") }
    var changelogText by remember {
        mutableStateOf(
            "• Улучшена стабильность аудиодвижка Media3.\n" +
                "• Добавлены новые пресеты кастомизации и ускорена загрузка обложек.\n" +
                "• Прочие исправления и улучшения."
        )
    }
    var downloadUrl by remember { mutableStateOf(settings.telegramChannelUrl) }

    var githubRepo by remember { mutableStateOf(settings.ownerGithubRepo) }
    var githubToken by remember { mutableStateOf(settings.ownerGithubToken) }
    var tgBotToken by remember { mutableStateOf(settings.ownerTgBotToken) }
    var tgChannelId by remember { mutableStateOf(settings.ownerTgChannelId) }
    var crossPostTelegram by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.surfaceCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = tokens.accent,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        "Функции владельца",
                        style = MaterialTheme.typography.titleLarge,
                        color = tokens.textPrimary
                    )
                    Text(
                        "Объявления и обновления без платных серверов",
                        style = MaterialTheme.typography.bodyMedium,
                        color = tokens.textSecondary
                    )
                }
            }

            HorizontalDivider(color = tokens.divider)

            Text("1. Спец-сообщение для пользователей", fontWeight = FontWeight.Bold, color = tokens.accent)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Показывать объявление пользователям", color = tokens.textPrimary)
                Switch(checked = announcementEnabled, onCheckedChange = { announcementEnabled = it })
            }

            OutlinedTextField(
                value = announcementText,
                onValueChange = { announcementText = it },
                label = { Text("Текст объявления (Объявление! «...»)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = { onPreviewAnnouncement(announcementText.ifBlank { "Тестовое объявление от владельца VK Prime!" }) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.buttonCorner)
            ) {
                Icon(Icons.Rounded.Visibility, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Локальный предпросмотр «Объявление!»", color = tokens.accent)
            }

            HorizontalDivider(color = tokens.divider)

            Text("2. Всплывающее окно обновления", fontWeight = FontWeight.Bold, color = tokens.accent)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nextVersionName,
                    onValueChange = { nextVersionName = it },
                    label = { Text("Версия (напр. 1.1)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = nextVersionCode,
                    onValueChange = { nextVersionCode = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Код (>${BuildConfig.VERSION_CODE})") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = changelogText,
                onValueChange = { changelogText = it },
                label = { Text("Список изменений (каждый пункт с новой строки)") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = downloadUrl,
                onValueChange = { downloadUrl = it },
                label = { Text("Ссылка на Telegram-канал / APK") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = {
                    onPreviewUpdate(
                        nextVersionCode.toIntOrNull() ?: (BuildConfig.VERSION_CODE + 100),
                        nextVersionName,
                        changelogText
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(tokens.buttonCorner)
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, tint = tokens.accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Локальный предпросмотр «Найдено обновление»", color = tokens.accent)
            }

            HorizontalDivider(color = tokens.divider)

            Text("3. Публикация всем через GitHub (бесплатно)", fontWeight = FontWeight.Bold, color = tokens.accent)
            Text(
                "Приложение само обновляет remote/config.json в вашем GitHub-репозитории, и все пользователи получают всплывашку.",
                style = MaterialTheme.typography.bodyMedium,
                color = tokens.textSecondary
            )

            OutlinedTextField(
                value = githubRepo,
                onValueChange = { githubRepo = it },
                label = { Text("GitHub репозиторий (логин/VKPrimeMusic)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = githubToken,
                onValueChange = { githubToken = it },
                label = { Text("GitHub Personal Access Token (contents:write)") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Продублировать пост в Telegram-канал", color = tokens.textPrimary)
                Switch(checked = crossPostTelegram, onCheckedChange = { crossPostTelegram = it })
            }

            if (crossPostTelegram) {
                OutlinedTextField(
                    value = tgBotToken,
                    onValueChange = { tgBotToken = it },
                    label = { Text("Telegram Bot Token (от @BotFather)") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tgChannelId,
                    onValueChange = { tgChannelId = it },
                    label = { Text("Username или ID канала (@my_channel)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!publishStatus.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = tokens.surfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = publishStatus,
                        color = tokens.accent,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Button(
                onClick = {
                    onPublishGlobal(
                        announcementText,
                        announcementEnabled,
                        nextVersionCode.toIntOrNull() ?: BuildConfig.VERSION_CODE,
                        nextVersionName,
                        changelogText,
                        downloadUrl,
                        githubRepo,
                        githubToken,
                        tgBotToken,
                        tgChannelId,
                        crossPostTelegram
                    )
                },
                enabled = !isPublishing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(tokens.buttonCorner),
                colors = ButtonDefaults.buttonColors(
                    containerColor = tokens.accent,
                    contentColor = tokens.onAccent
                )
            ) {
                if (isPublishing) {
                    CircularProgressIndicator(
                        color = tokens.onAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Icon(Icons.Rounded.CloudUpload, null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Опубликовать для всех", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun EqualizerBottomSheet(
    eqState: EqualizerState,
    onUpdateEq: (EqualizerState) -> Unit,
    onDismiss: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    val bandLabels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
    val presets = mapOf(
        "Flat" to listOf(0, 0, 0, 0, 0),
        "Bass+" to listOf(700, 450, 0, 150, 300),
        "Phonk" to listOf(850, 500, -150, 400, 650),
        "Vocal" to listOf(-200, 100, 600, 450, 150),
        "Rock" to listOf(500, 200, -100, 350, 550)
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = tokens.surfaceCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Equalizer, null, tint = tokens.accent)
                    Spacer(Modifier.width(10.dp))
                    Text("Эквалайзер Media3", style = MaterialTheme.typography.titleLarge, color = tokens.textPrimary)
                }
                Switch(
                    checked = eqState.enabled,
                    onCheckedChange = { onUpdateEq(eqState.copy(enabled = it)) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                presets.forEach { (name, levels) ->
                    FilterChip(
                        selected = eqState.activePresetName == name,
                        onClick = {
                            onUpdateEq(
                                eqState.copy(
                                    enabled = true,
                                    bandLevels = levels,
                                    activePresetName = name
                                )
                            )
                        },
                        label = { Text(name, fontSize = 12.sp) }
                    )
                }
            }

            bandLabels.forEachIndexed { idx, freq ->
                val lvl = eqState.bandLevels.getOrElse(idx) { 0 }
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(freq, color = tokens.textSecondary, fontSize = 12.sp)
                        Text("${lvl / 100} dB", color = tokens.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Slider(
                        value = lvl.toFloat(),
                        onValueChange = { v ->
                            val newBands = eqState.bandLevels.toMutableList()
                            while (newBands.size <= idx) newBands.add(0)
                            newBands[idx] = v.toInt()
                            onUpdateEq(
                                eqState.copy(
                                    enabled = true,
                                    bandLevels = newBands,
                                    activePresetName = "Custom"
                                )
                            )
                        },
                        valueRange = -1000f..1000f,
                        colors = SliderDefaults.colors(
                            thumbColor = tokens.accent,
                            activeTrackColor = tokens.accent
                        )
                    )
                }
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Усиление баса (Bass Boost)", color = tokens.textPrimary, fontWeight = FontWeight.Medium)
                    Text("${eqState.bassBoostStrength / 10}%", color = tokens.accent, fontWeight = FontWeight.Bold)
                }
                Slider(
                    value = eqState.bassBoostStrength.toFloat(),
                    onValueChange = { v ->
                        onUpdateEq(eqState.copy(enabled = true, bassBoostStrength = v.toInt()))
                    },
                    valueRange = 0f..1000f,
                    colors = SliderDefaults.colors(
                        thumbColor = tokens.accent,
                        activeTrackColor = tokens.accent
                    )
                )
            }
        }
    }
}
