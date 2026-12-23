package com.example.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.util.ThemeSkin

val LocalThemeSkin = staticCompositionLocalOf { ThemeSkin.RETRO_DARK }

val MaterialTheme.isNeoBrutalist: Boolean
    @Composable
    get() = false

val MaterialTheme.isBentoCraft: Boolean
    @Composable
    get() = false

val MaterialTheme.isNothingOs: Boolean
    @Composable
    get() = false

val MaterialTheme.themeSkin: ThemeSkin
    @Composable
    get() = ThemeSkin.RETRO_DARK

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    themeSkin: ThemeSkin = ThemeSkin.RETRO_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = RetroDarkColorScheme
    val macroColors = macroColorsForSkin(ThemeSkin.RETRO_DARK)
    val shapes = Shapes
    val typography = Typography

    val view = LocalView.current
    if (!view.isInEditMode) {
        val isLight = colorScheme.background.luminance() > 0.5f
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = isLight
                insetsController.isAppearanceLightNavigationBars = isLight
            }
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(
        LocalMacroColors provides macroColors,
        LocalThemeSkin provides themeSkin
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content
        )
    }
}
