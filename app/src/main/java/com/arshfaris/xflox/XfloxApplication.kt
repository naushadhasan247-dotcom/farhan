package com.arshfaris.xflox

import android.app.Application
import android.content.ComponentCallbacks2
import coil.Coil
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.arshfaris.xflox.config.AppConfig
import com.arshfaris.xflox.media.DevicePerformanceOptimizer
import com.arshfaris.xflox.notifications.NotificationHelper
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase

class XfloxApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        initializeSdksSafely()
    }

    private fun initializeSdksSafely() {
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                FirebaseApp.initializeApp(this)
            }
        } catch (_: Throwable) {
        }

        try {
            FirebaseDatabase.getInstance(AppConfig.realtimeDatabaseUrl(this))
                .setPersistenceEnabled(true)
        } catch (_: Throwable) {
            // Already initialized or unsupported in unit test environment
        }

        try {
            NotificationHelper.ensureChannels(this)
        } catch (_: Throwable) {
        }
    }

    override fun newImageLoader(): ImageLoader {
        return try {
            val deviceProfile = DevicePerformanceOptimizer.profile(this)
            val memPercent = DevicePerformanceOptimizer.coilMemoryCachePercent(deviceProfile.tier)
            val diskBytes = DevicePerformanceOptimizer.coilDiskCacheBytes(deviceProfile.tier)
            ImageLoader.Builder(this)
                .memoryCache {
                    MemoryCache.Builder(this)
                        .maxSizePercent(memPercent)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(cacheDir.resolve("xflox_image_cache"))
                        .maxSizeBytes(diskBytes)
                        .build()
                }
                .respectCacheHeaders(false)
                .crossfade(true)
                .allowRgb565(deviceProfile.isLowRamDevice)
                .build()
        } catch (_: Throwable) {
            ImageLoader(this)
        }
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        runCatching { com.arshfaris.xflox.media.ReelsPlayerPool.onTrimMemory(level) }
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW ||
            level >= ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN
        ) {
            runCatching { Coil.imageLoader(this).memoryCache?.clear() }
        }
    }

    override fun onLowMemory() {
        super.onLowMemory()
        runCatching { com.arshfaris.xflox.media.ReelsPlayerPool.releaseAll() }
        runCatching { Coil.imageLoader(this).memoryCache?.clear() }
    }
}
