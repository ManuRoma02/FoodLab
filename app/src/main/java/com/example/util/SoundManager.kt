package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.core.content.edit
import com.example.R

class SoundManager(context: Context) {
    private val appContext = context.applicationContext
    private val soundMap = java.util.concurrent.ConcurrentHashMap<String, Int>()
    private val loadedSoundIds = java.util.concurrent.ConcurrentHashMap.newKeySet<Int>()
    private val pendingOneShots = java.util.concurrent.ConcurrentHashMap.newKeySet<String>()
    private val activeStreams = java.util.concurrent.ConcurrentHashMap.newKeySet<Int>()
    private val prefs by lazy(LazyThreadSafetyMode.NONE) {
        appContext.getSharedPreferences("sound_prefs", Context.MODE_PRIVATE)
    }
    @Volatile
    private var soundPool: SoundPool? = null
    @Volatile
    private var cachedVolume: Float? = null
    private val poolLock = Any()

    var volume: Float
        get() = cachedVolume ?: prefs.getFloat("volume", 0.5f).coerceIn(0f, 1f).also { cachedVolume = it }
        set(value) {
            val clampedVolume = value.coerceIn(0f, 1f)
            cachedVolume = clampedVolume
            prefs.edit { putFloat("volume", clampedVolume) }
            val pool = soundPool ?: return
            activeStreams.forEach { streamId ->
                pool.setVolume(streamId, clampedVolume, clampedVolume)
            }
            if (clampedVolume <= 0f) {
                stopAllActiveStreams()
            }
        }

    private fun getOrCreateSoundPool(): SoundPool {
        soundPool?.let { return it }
        return synchronized(poolLock) {
            soundPool ?: SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .build()
                .also { pool ->
                    pool.setOnLoadCompleteListener { _, sampleId, status ->
                        if (status == 0) {
                            loadedSoundIds += sampleId
                            val name = soundMap.entries.firstOrNull { it.value == sampleId }?.key
                            if (name != null && pendingOneShots.remove(name)) playSound(name)
                        }
                    }
                    soundPool = pool
                }
        }
    }

    private fun loadSound(pool: SoundPool, name: String): Int? {
        return try {
            soundMap[name]?.let { return it }
            val resId = SOUND_RESOURCES[name] ?: return null
            pool.load(appContext, resId, 1).also { soundMap[name] = it }
        } catch (_: Exception) {
            null
        }
    }

    private var lastSelectIdx = 0
    private val prefManager by lazy(LazyThreadSafetyMode.PUBLICATION) {
        PreferencesManager.getInstance(appContext)
    }

    fun playSound(name: String): Int {
        if (!prefManager.soundEnabled.value) return 0
        val currentVolume = volume
        if (currentVolume <= 0f) return 0
        val pool = getOrCreateSoundPool()
        val soundId = loadSound(pool, name) ?: return 0
        if (soundId !in loadedSoundIds) {
            pendingOneShots += name
            return 0
        }
        return pool.play(soundId, currentVolume, currentVolume, 1, 0, 1f)
    }

    fun playRandomSelect() {
        lastSelectIdx = (lastSelectIdx + 1) % 3
        val name = "blip_select_${lastSelectIdx + 1}"
        playSound(name)
    }

    fun playLoop(name: String): Int {
        if (!prefManager.soundEnabled.value) return 0
        val currentVolume = volume
        if (currentVolume <= 0f) return 0
        val pool = getOrCreateSoundPool()
        val soundId = loadSound(pool, name) ?: return 0
        if (soundId !in loadedSoundIds) return 0
        return pool.play(soundId, currentVolume, currentVolume, 1, -1, 1f).also { streamId ->
            if (streamId != 0) {
                activeStreams.add(streamId)
            }
        }
    }

    fun stopSound(streamId: Int) {
        activeStreams.remove(streamId)
        soundPool?.stop(streamId)
    }

    private fun stopAllActiveStreams() {
        val pool = soundPool ?: run {
            activeStreams.clear()
            return
        }
        activeStreams.toList().forEach { streamId ->
            pool.stop(streamId)
        }
        activeStreams.clear()
    }

    fun release() {
        stopAllActiveStreams()
        synchronized(poolLock) {
            soundPool?.release()
            soundPool = null
            soundMap.clear()
            loadedSoundIds.clear()
            pendingOneShots.clear()
        }
    }

    private companion object {
        val SOUND_RESOURCES = mapOf(
            "blip_select_1" to R.raw.blip_select_1,
            "blip_select_2" to R.raw.blip_select_2,
            "blip_select_3" to R.raw.blip_select_3,
            "click" to R.raw.click,
            "coin" to R.raw.coin,
            "error" to R.raw.error,
            "power_up" to R.raw.power_up,
        )
    }
}

val LocalSoundManager = staticCompositionLocalOf<SoundManager> { 
    error("No SoundManager provided. Ensure your app is wrapped in CompositionLocalProvider(LocalSoundManager provides ...).") 
}
