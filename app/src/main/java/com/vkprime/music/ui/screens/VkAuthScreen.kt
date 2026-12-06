package com.vkprime.music.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.vkprime.music.AppConfig
import com.vkprime.music.ui.theme.LocalPrimeDesign

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun VkAuthScreen(
    onTokenCaptured: (String) -> Unit,
    onClose: () -> Unit
) {
    val tokens = LocalPrimeDesign.current
    var authTab by remember { mutableIntStateOf(0) }
    var manualToken by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(tokens.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Назад", tint = tokens.textPrimary)
            }
            Text(
                text = "Авторизация ВКонтакте",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.textPrimary
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FilterChip(
                selected = authTab == 0,
                onClick = { authTab = 0 },
                label = { Text("Вход через VK (WebView)") }
            )
            FilterChip(
                selected = authTab == 1,
                onClick = { authTab = 1 },
                label = { Text("Вход по токену") }
            )
        }

        if (authTab == 0) {
            AndroidView(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                factory = { ctx ->
                    WebView(ctx).apply {
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.userAgentString = AppConfig.VK_USER_AGENT
                        webViewClient = object : WebViewClient() {
                            private fun inspectUrl(url: String?): Boolean {
                                if (url != null && url.contains("access_token=")) {
                                    val regex = Regex("access_token=([^&]+)")
                                    val token = regex.find(url)?.groupValues?.getOrNull(1)
                                    if (!token.isNullOrBlank()) {
                                        onTokenCaptured(token)
                                        return true
                                    }
                                }
                                return false
                            }

                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                return inspectUrl(request?.url?.toString())
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                super.onPageFinished(view, url)
                                inspectUrl(url)
                            }
                        }
                        loadUrl(AppConfig.buildVkOAuthUrl())
                    }
                }
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Если у вас уже есть токен Kate Mobile / VK Audio (vk1.a....), вставьте его ниже — это мгновенно откроет доступ ко всей вашей музыке без рекламы.",
                    color = tokens.textSecondary
                )
                OutlinedTextField(
                    value = manualToken,
                    onValueChange = { manualToken = it },
                    label = { Text("VK access_token") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = {
                        val cleaned = if (manualToken.contains("access_token=")) {
                            Regex("access_token=([^&\\s]+)").find(manualToken)?.groupValues?.getOrNull(1)
                                ?: manualToken
                        } else manualToken
                        if (cleaned.isNotBlank()) onTokenCaptured(cleaned.trim())
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(tokens.buttonCorner),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tokens.accent,
                        contentColor = tokens.onAccent
                    )
                ) {
                    Text("Войти по токену", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
