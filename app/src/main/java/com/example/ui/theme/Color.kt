package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.util.ThemeSkin

// --- Apple System Accents ---
val AppleBlue = Color(0xFF0A84FF)
val AppleGreen = Color(0xFF30D158)
val AppleOrange = Color(0xFFFF9F0A)
val AppleRed = Color(0xFFFF453A)
val ApplePurple = Color(0xFFBF5AF2)
val AppleYellow = Color(0xFFFFD60A)
val AppleTeal = Color(0xFF64D2FF)
val ApplePink = Color(0xFFFF375F)
val AppleGray = Color(0xFF8E8E93)
val AppleGray2 = Color(0xFF636366)
val AppleGray3 = Color(0xFF48484A)
val AppleGray4 = Color(0xFF3A3A3C)
val AppleGray5 = Color(0xFF2C2C2E)
val AppleGray6 = Color(0xFF1C1C1E)

// Specular highlight border gradient
val SpecularBorderGradient = Brush.verticalGradient(
    colors = listOf(
        Color.White.copy(alpha = 0.20f),
        Color.Transparent
    )
)

fun specularBorderGradient(alphaTop: Float = 0.20f, alphaBottom: Float = 0.0f): Brush {
    return Brush.verticalGradient(
        colors = listOf(
            Color.White.copy(alpha = alphaTop),
            Color.White.copy(alpha = alphaBottom)
        )
    )
}

// --- Cupertino Dark Palette ---
val Background = Color(0xFF000000) // Pure OLED Dark
val OnBackground = Color(0xFFFFFFFF)
val Surface = Color(0xFF000000)
val OnSurface = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFF141416)
val SurfaceContainer = Color(0xFF1C1C1E) // Inset Grouped Surface
val SurfaceContainerHigh = Color(0xFF2C2C2E)
val SurfaceContainerHighest = Color(0xFF3A3A3C)
val OnSurfaceVariant = Color(0xFF8E8E93)
val Outline = Color(0xFF545458)
val OutlineVariant = Color(0x59545458)

val Primary = AppleBlue
val OnPrimary = Color(0xFF000000) // 5.76:1 AA contrast on AppleBlue (#0A84FF)
val PrimaryContainer = Color(0xFF0040DD)
val OnPrimaryContainer = Color(0xFFD0E1FD)

val Secondary = AppleGreen
val OnSecondary = Color(0xFF000000)
val SecondaryContainer = Color(0xFF0F5B24)
val OnSecondaryContainer = Color(0xFFB4F3C6)

val Tertiary = AppleOrange
val OnTertiary = Color(0xFF000000)
val TertiaryContainer = Color(0xFF6B3E00)
val OnTertiaryContainer = Color(0xFFFFD8A8)

val Error = AppleRed
val OnError = Color(0xFFFFFFFF)
val ErrorContainer = Color(0xFF8C1D18)
val OnErrorContainer = Color(0xFFFFD4D1)

// Cupertino Dark Color Scheme
val CupertinoDarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    background = Background,
    onBackground = OnBackground,
    surface = SurfaceContainerLow,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = Background,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = Outline,
    outlineVariant = OutlineVariant
)

// Default scheme is Cupertino Dark
val RetroDarkColorScheme = CupertinoDarkColorScheme

// 1. ORIGINAL: Pure OLED Black with Orange (calories), Green (protein), Yellow (carbs), White (fat)
val OriginalColorScheme = darkColorScheme(
    primary = Color(0xFFFF9500),
    onPrimary = Color(0xFF000000),
    primaryContainer = Color(0xFF6B3E00),
    onPrimaryContainer = Color(0xFFFFD8A8),
    secondary = Color(0xFF30D158),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF0F5B24),
    onSecondaryContainer = Color(0xFFB4F3C6),
    tertiary = Color(0xFFFFD60A),
    onTertiary = Color(0xFF000000),
    tertiaryContainer = Color(0xFF5A4800),
    onTertiaryContainer = Color(0xFFFFF0A3),
    error = AppleRed,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFFFD4D1),
    background = Background,
    onBackground = OnBackground,
    surface = SurfaceContainerLow,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHighest,
    onSurfaceVariant = OnSurfaceVariant,
    surfaceContainerLowest = Background,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,
    outline = Outline,
    outlineVariant = OutlineVariant
)

// 3. NEO_BRUTALISM: Calibrated brutalist canvas with warm parchment stone, stark black borders and high-contrast accents
val NeoBrutalBackground = Color(0xFFF3EFE6) // Restful warm parchment stone (cuts optical glare)
val NeoBrutalSurface = Color(0xFFFFFDF9)    // Crisp warm card surface
val NeoBrutalSurfaceContainerHigh = Color(0xFFE5DEC9) // Muted warm stone for pills and secondary surfaces
val NeoBrutalSurfaceVariant = Color(0xFFECE6D8)
val NeoBrutalAmber = Color(0xFFFFC700)      // Rich warm brutalist amber gold (13:1 contrast with black)
val NeoBrutalCoral = Color(0xFFE11D48)      // Deep rich ruby/coral red (4.65:1 on white)
val NeoBrutalMint = Color(0xFF047857)       // Deep rich emerald mint (5.48:1 on white)
val NeoBrutalCyan = Color(0xFF0369A1)       // Deep cobalt/ocean cyan (5.9:1 on white)
val NeoBrutalBorder = Color(0xFF000000)     // Stark black outlines

val NeoBrutalismColorScheme = lightColorScheme(
    primary = NeoBrutalCoral,
    onPrimary = Color(0xFFFFFFFF), // Crisp White text/icon on ruby coral
    primaryContainer = NeoBrutalAmber,
    onPrimaryContainer = Color(0xFF000000),
    secondary = NeoBrutalMint,
    onSecondary = Color(0xFFFFFFFF), // Crisp White text/icon on emerald mint
    secondaryContainer = Color(0xFFA7F3D0),
    onSecondaryContainer = Color(0xFF000000),
    tertiary = NeoBrutalCyan,
    onTertiary = Color(0xFFFFFFFF), // Crisp White text/icon on cobalt cyan
    tertiaryContainer = Color(0xFFBAE6FD),
    onTertiaryContainer = Color(0xFF000000),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFECACA),
    onErrorContainer = Color(0xFF000000),
    background = NeoBrutalBackground,
    onBackground = Color(0xFF000000), // Solid pitch black
    surface = NeoBrutalSurface,
    onSurface = Color(0xFF000000), // Solid pitch black
    surfaceVariant = NeoBrutalSurfaceVariant,
    onSurfaceVariant = Color(0xFF262626),
    surfaceContainerLowest = NeoBrutalSurface,
    surfaceContainerLow = Color(0xFFF6F2E9),
    surfaceContainer = NeoBrutalSurfaceVariant,
    surfaceContainerHigh = NeoBrutalSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFDAD1B8),
    outline = NeoBrutalBorder,
    outlineVariant = NeoBrutalBorder
)

// 4. BENTO_CRAFT: Artisanal bakery & craft bento design system (Deep Cocoa, Berry Pink & Warm Oat Cream)
val BentoCocoa = Color(0xFF382218)           // Rich dark chocolate cocoa ink & borders
val BentoBerryPink = Color(0xFFBE185D)       // Vibrant handcrafted berry pink (6.3:1 WCAG AA with white)
val BentoBackground = Color(0xFFFAF4ED)      // Warm artisanal oat & vanilla cream canvas
val BentoSurface = Color(0xFFFFFDF9)         // Pure fresh bakery card surface
val BentoSurfaceContainer = Color(0xFFF6EDE2)// Biscuit oat container
val BentoSurfaceContainerHigh = Color(0xFFEFE2D3) // Muted warm almond stone for pills & chips
val BentoSurfaceVariant = Color(0xFFFCE7ED)  // Soft strawberry blush tint
val BentoTintCarb = Color(0xFFFFFBEB)        // Soft honey oat tint
val BentoTintProtein = Color(0xFFF0FDF4)     // Soft matcha tint
val BentoTintFat = Color(0xFFF0F9FF)         // Soft sky tint
val BentoTintBlush = Color(0xFFFFE4EC)       // Soft berry blush tint
val BentoBorder = Color(0xFF382218)          // Crisp cocoa border outlines

val BentoCraftColorScheme = lightColorScheme(
    primary = BentoBerryPink,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = BentoCocoa,
    onPrimaryContainer = Color(0xFFFFF8F0),
    secondary = BentoCocoa,
    onSecondary = Color(0xFFFFF8F0),
    secondaryContainer = BentoSurfaceContainerHigh,
    onSecondaryContainer = BentoCocoa,
    tertiary = Color(0xFFD97706),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = BentoCocoa,
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = BentoCocoa,
    background = BentoBackground,
    onBackground = BentoCocoa,
    surface = BentoSurface,
    onSurface = BentoCocoa,
    surfaceVariant = BentoSurfaceVariant,
    onSurfaceVariant = Color(0xFF5A3D31),
    surfaceContainerLowest = Color(0xFFFFFDF9),
    surfaceContainerLow = Color(0xFFFDF8F3),
    surfaceContainer = BentoSurfaceContainer,
    surfaceContainerHigh = BentoSurfaceContainerHigh,
    surfaceContainerHighest = Color(0xFFE4D3C0),
    outline = BentoBorder,
    outlineVariant = BentoBorder.copy(alpha = 0.25f)
)

// 5. NOTHING_OS: Industrial, monochromatic, typographically driven design system
val NothingBlack = Color(0xFF000000)             // Pure OLED True Black canvas
val NothingSurface = Color(0xFF111111)           // Low elevation card surface
val NothingSurfaceRaised = Color(0xFF1A1A1A)     // Secondary elevation for chips and interactive elements
val NothingBorder = Color(0xFF222222)            // Subtle dividers
val NothingBorderVisible = Color(0xFF333333)     // Crisp 1px wireframe outline
val NothingTextDisabled = Color(0xFF7D7D7D)      // Disabled / timestamps / hints (4.6:1 on #111)
val NothingTextSecondary = Color(0xFF999999)     // Labels, captions, metadata (6.6:1 on #111)
val NothingTextPrimary = Color(0xFFE8E8E8)       // Body text (90% contrast)
val NothingTextDisplay = Color(0xFFFFFFFF)       // Hero numbers, display headlines
val NothingRed = Color(0xFFEE383F)               // Iconic Nothing Red signal dot & alert (4.75:1 on #111)
val NothingRedSubtle = Color(0x26D71921)         // rgba(215, 25, 33, 0.15) subtle accent tint
val NothingSuccess = Color(0xFF4A9E5C)           // Status confirmed / target in range
val NothingWarning = Color(0xFFD4A843)           // Status pending / caution
val NothingInteractive = Color(0xFF5B9BF6)       // Tappable metadata / picker values
val NothingModalScrim = Color(0xCC000000)        // rgba(0, 0, 0, 0.80) modal backdrop

val NothingColorScheme = darkColorScheme(
    primary = NothingTextDisplay,
    onPrimary = NothingBlack,
    primaryContainer = NothingSurfaceRaised,
    onPrimaryContainer = NothingTextPrimary,
    secondary = NothingRed,
    onSecondary = NothingTextDisplay,
    secondaryContainer = NothingRedSubtle,
    onSecondaryContainer = NothingRed,
    tertiary = NothingTextSecondary,
    onTertiary = NothingBlack,
    tertiaryContainer = NothingSurface,
    onTertiaryContainer = NothingTextPrimary,
    error = NothingRed,
    onError = NothingTextDisplay,
    errorContainer = NothingRedSubtle,
    onErrorContainer = NothingRed,
    background = NothingBlack,
    onBackground = NothingTextPrimary,
    surface = NothingSurface,
    onSurface = NothingTextPrimary,
    surfaceVariant = NothingSurfaceRaised,
    onSurfaceVariant = NothingTextSecondary,
    surfaceContainerLowest = NothingBlack,
    surfaceContainerLow = Color(0xFF0D0D0D),
    surfaceContainer = NothingSurface,
    surfaceContainerHigh = NothingSurfaceRaised,
    surfaceContainerHighest = Color(0xFF242424),
    outline = NothingBorderVisible,
    outlineVariant = NothingBorder
)

fun themePreviewColor(skin: ThemeSkin): Color {
    return when (skin) {
        ThemeSkin.ORIGINAL -> Color(0xFFFF9500)
        ThemeSkin.RETRO_DARK -> AppleBlue
        ThemeSkin.NEO_BRUTALISM -> NeoBrutalAmber
        ThemeSkin.BENTO_CRAFT -> BentoBerryPink
        ThemeSkin.NOTHING_OS -> NothingRed
    }
}

fun colorSchemeForSkin(skin: ThemeSkin): ColorScheme {
    return when (skin) {
        ThemeSkin.ORIGINAL -> OriginalColorScheme
        ThemeSkin.RETRO_DARK -> RetroDarkColorScheme
        ThemeSkin.NEO_BRUTALISM -> NeoBrutalismColorScheme
        ThemeSkin.BENTO_CRAFT -> BentoCraftColorScheme
        ThemeSkin.NOTHING_OS -> NothingColorScheme
    }
}

data class MacroColors(
    val calories: Color,
    val carbs: Color,
    val protein: Color,
    val fat: Color
)

fun macroColorsForSkin(skin: ThemeSkin): MacroColors {
    return when (skin) {
        ThemeSkin.ORIGINAL -> MacroColors(
            calories = Color(0xFFFF9500),
            carbs = Color(0xFFF59E0B),
            protein = Color(0xFF22C55E),
            fat = Color(0xFF06B6D4)
        )
        ThemeSkin.RETRO_DARK -> MacroColors(
            calories = AppleOrange,
            carbs = Color(0xFFF59E0B),
            protein = Color(0xFF22C55E),
            fat = Color(0xFF06B6D4)
        )
        ThemeSkin.NEO_BRUTALISM -> MacroColors(
            calories = NeoBrutalCoral,
            carbs = Color(0xFFD97706),    // Rich amber ochre with high contrast on light canvas
            protein = NeoBrutalMint,
            fat = NeoBrutalCyan
        )
        ThemeSkin.BENTO_CRAFT -> MacroColors(
            calories = BentoBerryPink,
            carbs = Color(0xFFB45309),    // Golden honey biscuit (4.9:1 on #FFFDF9)
            protein = Color(0xFF15803D),  // Matcha green (5.1:1 on #FFFDF9)
            fat = Color(0xFF0369A1)       // Blueberry sky (5.8:1 on #FFFDF9)
        )
        ThemeSkin.NOTHING_OS -> MacroColors(
            calories = NothingTextDisplay,   // 100% Display White (21:1)
            carbs = Color(0xFFB3B3B3),       // ~70% Monochrome step (9.7:1 on #000)
            protein = NothingSuccess,        // Status Green (#4A9E5C) for primary protein target clarity
            fat = NothingTextSecondary       // ~60% Secondary Gray (#999999, 6.3:1 on #000)
        )
    }
}

val LocalMacroColors = staticCompositionLocalOf {
    macroColorsForSkin(ThemeSkin.ORIGINAL)
}

val MaterialTheme.macroColors: MacroColors
    @Composable
    get() = LocalMacroColors.current

