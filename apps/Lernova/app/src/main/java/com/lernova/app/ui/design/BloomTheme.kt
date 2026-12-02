package com.lernova.app.ui.design

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lernova.app.R

internal val LocalBloomDark = staticCompositionLocalOf { false }

@OptIn(ExperimentalTextApi::class)
private val jakarta = FontFamily(
    Font(R.font.plus_jakarta_sans, weight = FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
    Font(R.font.plus_jakarta_sans, weight = FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
    Font(R.font.plus_jakarta_sans, weight = FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
    Font(R.font.plus_jakarta_sans, weight = FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700)))
)
private fun style(size: Int, line: Int, weight: FontWeight) = TextStyle(
    fontFamily = jakarta, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp
)
private val bloomTypography = Typography(
    displayLarge = style(40,48,FontWeight.Bold),
    displayMedium = style(40,48,FontWeight.Bold),
    displaySmall = style(40,48,FontWeight.Bold),
    headlineLarge = style(28,36,FontWeight.Bold),
    headlineMedium = style(28,36,FontWeight.Bold),
    headlineSmall = style(24,32,FontWeight.SemiBold),
    titleLarge = style(20,28,FontWeight.SemiBold),
    titleMedium = style(16,24,FontWeight.SemiBold),
    titleSmall = style(14,20,FontWeight.SemiBold),
    bodyLarge = style(16,24,FontWeight.Normal),
    bodyMedium = style(14,20,FontWeight.Normal),
    bodySmall = style(12,18,FontWeight.Normal),
    labelLarge = style(14,20,FontWeight.SemiBold),
    labelMedium = style(12,16,FontWeight.Medium),
    labelSmall = style(12,18,FontWeight.Normal)
)
private val bloomShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(BloomTokens.controlRadius.dp),
    medium = RoundedCornerShape(BloomTokens.cardRadius.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)
@Composable
internal fun BloomTheme(dark: Boolean, content: @Composable () -> Unit) {
    val t = BloomTokens.colors(dark)
    val scheme = remember(dark) {
        val standard = if (dark) darkColorScheme() else lightColorScheme()
        standard.copy(
            primary = Color(t.primary), onPrimary = Color(t.onPrimary),
            primaryContainer = Color(t.selected), onPrimaryContainer = Color(t.onSelected),
            secondary = Color(t.primary), onSecondary = Color(t.onPrimary),
            secondaryContainer = Color(t.selected), onSecondaryContainer = Color(t.onSelected),
            tertiary = Color(t.success), onTertiary = Color(if (dark) BloomTokens.dark.background else 0xFFFFFFFFL),
            tertiaryContainer = Color(t.surfaceRaised), onTertiaryContainer = Color(t.success),
            background = Color(t.background), onBackground = Color(t.text),
            surface = Color(t.surface), onSurface = Color(t.text),
            surfaceVariant = Color(t.track), onSurfaceVariant = Color(t.muted),
            surfaceTint = Color(t.primary), outline = Color(t.outline), outlineVariant = Color(t.track),
            inverseSurface = Color(if (dark) BloomTokens.light.surface else BloomTokens.dark.surface),
            inverseOnSurface = Color(if (dark) BloomTokens.light.text else BloomTokens.dark.text),
            inversePrimary = Color(if (dark) BloomTokens.light.primary else BloomTokens.dark.primary),
            surfaceDim = Color(t.surfaceSubtle), surfaceBright = Color(t.surfaceRaised),
            surfaceContainerLowest = Color(t.background), surfaceContainerLow = Color(t.surface),
            surfaceContainer = Color(t.surface), surfaceContainerHigh = Color(t.surfaceRaised),
            surfaceContainerHighest = Color(t.surface),
            error = Color(t.error), onError = Color(t.onError),
            errorContainer = Color(t.surfaceRaised), onErrorContainer = Color(t.error)
        )
    }
    CompositionLocalProvider(LocalBloomDark provides dark) {
        MaterialTheme(colorScheme = scheme, typography = bloomTypography, shapes = bloomShapes, content = content)
    }
}
