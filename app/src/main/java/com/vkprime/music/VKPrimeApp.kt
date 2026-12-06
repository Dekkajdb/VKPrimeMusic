package com.vkprime.music

import android.app.Application
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

class VKPrimeApp : Application() {

    companion object {
        @Volatile
        private var mediaCacheInstance: SimpleCache? = null

        @OptIn(UnstableApi::class)
        fun getMediaCache(app: Application, maxCacheMb: Long = 1024L): SimpleCache {
            return mediaCacheInstance ?: synchronized(this) {
                mediaCacheInstance ?: run {
                    val cacheDir = File(app.cacheDir, "vk_prime_audio_cache")
                    val evictor = LeastRecentlyUsedCacheEvictor(maxCacheMb * 1024L * 1024L)
                    val dbProvider = StandaloneDatabaseProvider(app)
                    SimpleCache(cacheDir, evictor, dbProvider).also {
                        mediaCacheInstance = it
                    }
                }
            }
        }

        @OptIn(UnstableApi::class)
        fun clearMediaCache(app: Application) {
            try {
                mediaCacheInstance?.release()
                mediaCacheInstance = null
            } catch (_: Exception) {
            }
            File(app.cacheDir, "vk_prime_audio_cache").deleteRecursively()
        }
    }
}
