package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.sp
import com.example.R

private val opticalPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val opticalLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both
)

val TextStyle.tabular: TextStyle
    get() = this.copy(fontFeatureSettings = "tnum")

private fun Typography.withOpticalMetrics(): Typography = copy(
    displayLarge = displayLarge.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    displayMedium = displayMedium.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    displaySmall = displaySmall.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    headlineLarge = headlineLarge.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    headlineMedium = headlineMedium.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    headlineSmall = headlineSmall.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    titleLarge = titleLarge.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    titleMedium = titleMedium.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    titleSmall = titleSmall.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Heading),
    bodyLarge = bodyLarge.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Paragraph),
    bodyMedium = bodyMedium.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Paragraph),
    bodySmall = bodySmall.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle, lineBreak = LineBreak.Paragraph),
    labelLarge = labelLarge.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle),
    labelMedium = labelMedium.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle),
    labelSmall = labelSmall.copy(platformStyle = opticalPlatformStyle, lineHeightStyle = opticalLineHeightStyle)
)

// Apple HIG System Typography using FontFamily.Default
val AppleFontFamily: FontFamily = FontFamily.Default

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 41.sp,
        letterSpacing = (-0.4).sp
    ),
    displayMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp
    ),
    displaySmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.15).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.15).sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.25.sp
    )
).withOpticalMetrics()

// Neo-Brutalism Punchy Typography: heavy weights, crisp tracking, maximum contrast
val NeoBrutalTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.3).sp
    ),
    displaySmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.15).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.3.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.2).sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = (-0.1).sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Black,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.5.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
).withOpticalMetrics()

// Bento Craft Typography: warm, organic, bold artisanal personality
val BentoCraftTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp
    ),
    displayMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    displaySmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.15).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp
    ),
    titleLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.3.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppleFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp
    )
).withOpticalMetrics()

// Nothing OS Typography Stack:
// - Display (36sp+ hero moments): Doto variable dot-matrix (closest to NDot 57)
// - Body / UI: Space Grotesk (Colophon Foundry)
// - Data / Labels: Space Mono (Colophon Foundry), ALL CAPS instrument-panel styling
@OptIn(ExperimentalTextApi::class)
val NothingDisplayFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.doto,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(400),
            FontVariation.Setting("ROND", 100f)
        )
    ),
    Font(
        resId = R.font.doto,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(500),
            FontVariation.Setting("ROND", 100f)
        )
    ),
    Font(
        resId = R.font.doto,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(
            FontVariation.weight(700),
            FontVariation.Setting("ROND", 100f)
        )
    )
)

@OptIn(ExperimentalTextApi::class)
val NothingBodyFontFamily: FontFamily = FontFamily(
    Font(
        resId = R.font.space_grotesk,
        weight = FontWeight.Light,
        variationSettings = FontVariation.Settings(FontVariation.weight(300))
    ),
    Font(
        resId = R.font.space_grotesk,
        weight = FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400))
    ),
    Font(
        resId = R.font.space_grotesk,
        weight = FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500))
    ),
    Font(
        resId = R.font.space_grotesk,
        weight = FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600))
    ),
    Font(
        resId = R.font.space_grotesk,
        weight = FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700))
    )
)

val NothingMonoFontFamily: FontFamily = FontFamily(
    Font(resId = R.font.space_mono_regular, weight = FontWeight.Normal),
    Font(resId = R.font.space_mono_bold, weight = FontWeight.Bold)
)

// Backwards-compatible alias for Space Mono
val NothingFontFamily: FontFamily = NothingMonoFontFamily

// Exact Nothing Design System type tokens (tokens.md) for hero & instrument-panel moments
object NothingTypeScale {
    val DisplayXl = TextStyle(
        fontFamily = NothingDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 72.sp,
        lineHeight = 72.sp,
        letterSpacing = (-2.1).sp,
        fontFeatureSettings = "tnum",
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Heading
    )
    val DisplayLg = TextStyle(
        fontFamily = NothingDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 48.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = "tnum",
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Heading
    )
    val DisplayMd = TextStyle(
        fontFamily = NothingDisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.7).sp,
        fontFeatureSettings = "tnum",
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Heading
    )
    val Heading = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 29.sp,
        letterSpacing = (-0.25).sp,
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Heading
    )
    val Subheading = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp,
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Heading
    )
    val Body = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp,
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Paragraph
    )
    val BodySm = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp,
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle,
        lineBreak = LineBreak.Paragraph
    )
    val Caption = TextStyle(
        fontFamily = NothingMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.5.sp,
        fontFeatureSettings = "tnum",
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle
    )
    val Label = TextStyle(
        fontFamily = NothingMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.9.sp,
        fontFeatureSettings = "tnum",
        platformStyle = opticalPlatformStyle,
        lineHeightStyle = opticalLineHeightStyle
    )
}

val NothingTypography = Typography(
    displayLarge = NothingTypeScale.DisplayLg,
    displayMedium = NothingTypeScale.DisplayMd,
    displaySmall = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = NothingTypeScale.Heading,
    headlineMedium = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.15).sp
    ),
    headlineSmall = NothingTypeScale.Subheading,
    titleLarge = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.1).sp
    ),
    titleMedium = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.sp
    ),
    titleSmall = TextStyle(
        fontFamily = NothingBodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp
    ),
    bodyLarge = NothingTypeScale.Body,
    bodyMedium = NothingTypeScale.BodySm,
    bodySmall = NothingTypeScale.Caption.copy(
        fontFamily = NothingBodyFontFamily,
        letterSpacing = 0.15.sp
    ),
    labelLarge = TextStyle(
        fontFamily = NothingMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp
    ),
    labelMedium = NothingTypeScale.Label,
    labelSmall = TextStyle(
        fontFamily = NothingMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.9.sp
    )
).withOpticalMetrics()
