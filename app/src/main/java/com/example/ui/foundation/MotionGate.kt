package com.example.ui.foundation

import android.content.ContentResolver
import android.content.Context
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.ui.platform.LocalContext
import java.lang.ref.WeakReference

internal object MotionGateCache {
    private val scaleState = mutableFloatStateOf(1f)
    private var registeredResolverRef: WeakReference<ContentResolver>? = null
    private var registeredObserver: ContentObserver? = null

    fun currentScale(context: Context): Float {
        val resolver = (context.applicationContext ?: context).contentResolver
        if (registeredResolverRef?.get() !== resolver) {
            synchronized(this) {
                if (registeredResolverRef?.get() !== resolver) {
                    registeredObserver?.let { prevObserver ->
                        try {
                            registeredResolverRef?.get()?.unregisterContentObserver(prevObserver)
                        } catch (_: Throwable) {}
                    }
                    scaleState.floatValue = readScaleSafe(resolver)
                    val observer = try {
                        val mainHandler = Handler(Looper.getMainLooper())
                        object : ContentObserver(mainHandler) {
                            override fun onChange(selfChange: Boolean) {
                                scaleState.floatValue = readScaleSafe(resolver)
                            }
                        }.also { obs ->
                            val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
                            if (uri != null) {
                                resolver.registerContentObserver(uri, false, obs)
                            }
                        }
                    } catch (_: Throwable) {
                        null
                    }
                    registeredObserver = observer
                    registeredResolverRef = WeakReference(resolver)
                }
            }
        }
        return scaleState.floatValue
    }

    private fun readScaleSafe(resolver: ContentResolver): Float {
        return try {
            Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        } catch (_: Throwable) {
            1f
        }
    }
}

@Composable
fun animatorDurationScale(): Float {
    return MotionGateCache.currentScale(LocalContext.current)
}
