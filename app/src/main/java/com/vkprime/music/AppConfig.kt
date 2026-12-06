package com.vkprime.music

object AppConfig {
    const val APP_DISPLAY_NAME = "VK Prime"
    const val APP_FULL_NAME = "VK Prime Music"

    // Укажите ссылку на ваш Telegram-канал с обновлениями
    const val DEFAULT_TELEGRAM_CHANNEL_URL = "https://t.me/vk_prime_music"

    // Бесплатный удалённый конфиг обновлений и объявлений на GitHub
    // Замените Dekkajdb и VKPrimeMusic на ваш логин и репозиторий на GitHub
    const val DEFAULT_REMOTE_CONFIG_URL =
        "https://raw.githubusercontent.com/Dekkajdb/VKPrimeMusic/main/remote/config.json"

    // Пароль доступа к скрытой панели «Функции владельца»
    const val OWNER_SECRET_PIN = "7924381"

    // Параметры VK API (совместимый аудио-клиент)
    const val VK_API_BASE = "https://api.vk.com/method/"
    const val VK_API_VERSION = "5.131"
    const val VK_CLIENT_ID = "2685278"
    const val VK_OAUTH_SCOPE = "audio,offline,friends,status"
    const val VK_USER_AGENT =
        "KateMobileAndroid/102.1 lite-540 (Android 14; SDK 34; arm64-v8a; Google Pixel 7 Pro; ru)"

    fun buildVkOAuthUrl(): String {
        return "https://oauth.vk.com/authorize" +
            "?client_id=$VK_CLIENT_ID" +
            "&display=mobile" +
            "&redirect_uri=https://oauth.vk.com/blank.html" +
            "&scope=$VK_OAUTH_SCOPE" +
            "&response_type=token" +
            "&v=$VK_API_VERSION" +
            "&revoke=1"
    }
}
