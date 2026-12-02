package com.example

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import okhttp3.OkHttpClient
import org.osmdroid.config.Configuration
import java.io.File
import java.util.concurrent.TimeUnit

class GeoShtormApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        
        // Initialize OSMDroid configuration for map tile caching
        val sharedPrefs = getSharedPreferences("osmdroid_prefs", Context.MODE_PRIVATE)
        Configuration.getInstance().load(this, sharedPrefs)
        Configuration.getInstance().userAgentValue = packageName

        // Create Notification Channels for Storm/Wave Alerts
        createNotificationChannels()
        
        // Activate periodic background check for waves and weather
        try {
            com.example.service.WorkScheduler.schedulePeriodicWaveCheck(this)
        } catch (e: Throwable) {}
    }

    override fun newImageLoader(): ImageLoader {
        val okHttpClient = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36 GeoShtorm/1.0 (contact: petr.saakyan111@gmail.com)")
                    .header("Accept", "image/avif,image/webp,image/apng,image/svg+xml,image/*,*/*;q=0.8")
                    .build()
                chain.proceed(request)
            }
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, "image_cache"))
                    .maxSizeBytes(100L * 1024 * 1024) // 100MB disk cache
                    .build()
            }
            .crossfade(true)
            .build()
    }

    private fun createNotificationChannels() {
        com.example.service.NotificationHelper.ensureCriticalWaveChannelCreated(this)
        com.example.service.NotificationHelper.ensureWaveChannelCreated(this)
        com.example.service.NotificationHelper.ensureRainChannelCreated(this)
    }
}
