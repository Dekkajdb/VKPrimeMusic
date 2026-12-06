# VK Prime Music

![VK Prime Music Icon](assets/vk_prime_icon_1024.png)

Современный Android-клиент для прослушивания музыки ВКонтакте без рекламы на движке **AndroidX Media3 (ExoPlayer 1.5.0)** и **Jetpack Compose (Material 3)**.

## Основные возможности
- **Движок AndroidX Media3 (ExoPlayer):** фоновое воспроизведение (`MediaSessionService`), кэширование треков (`SimpleCache`), аппаратный 5-полосный эквалайзер + Bass Boost, кроссфейд, пропуск тишины, изменение скорости и таймер сна.
- **3 визуальных стиля (переключение на лету):**
  - **Material Design 3** — тёплая тёмная палитра в стиле VK X 9.1 + динамические цвета Monet (Android 12+).
  - **Fluent Glass** — акриловое стекло, светящиеся границы и геометрия Windows 11.
  - **Минимализм** — чистый AMOLED-чёрный интерфейс.
- **Глубокий кастом:** 8 акцентных палитр, AMOLED-режим, скругление обложек, динамический градиент экрана плеера из обложки (Palette API), 3 стиля мини-плеера со свайпами, плотность списков.
- **Авторизация ВКонтакте:** встроенный OAuth WebView + вход по токену + демо-режим.
- **Обновления и Telegram-канал без платных серверов:** приложение читает `remote/config.json` напрямую из вашего GitHub-репозитория.

## Как собрать APK на GitHub (без Android Studio)
1. Создайте репозиторий на GitHub и загрузите туда содержимое архива.
2. Откройте `app/src/main/java/com/vkprime/music/AppConfig.kt` и укажите:
   - `DEFAULT_TELEGRAM_CHANNEL_URL` — ссылка на ваш Telegram-канал.
   - `DEFAULT_REMOTE_CONFIG_URL` — `https://raw.githubusercontent.com/<ВАШ_ЛОГИН>/<ВАШ_РЕПО>/main/remote/config.json`.
3. Перейдите во вкладку **Actions** на GitHub → запустите **Build VK Prime Music APK**.
4. Скачайте готовый APK из раздела **Artifacts** (`VKPrimeMusic-debug-apk`).
