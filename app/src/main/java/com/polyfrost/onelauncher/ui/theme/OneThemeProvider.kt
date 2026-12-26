package com.polyfrost.onelauncher.ui.theme

import androidx.compose.animation.core.SpringSpec
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LocalOneColors = staticCompositionLocalOf { ResolvedOneColors.from(OneThemes.BuiltinDark, null) }
val LocalOneUiFont = staticCompositionLocalOf<FontFamily> { OneFonts.Poppins }
val LocalOneMonoFont = staticCompositionLocalOf<FontFamily> { OneFonts.JetBrainsMono }
val LocalOneAnimations = staticCompositionLocalOf { true }

object OneMotion {
    const val SpringOmega = 19f
    const val SpringStiffness = SpringOmega * SpringOmega
    const val SpringDamping = 1.0f
    const val SwitchThreshold = 0.15f

    fun <T> homeSpring(): SpringSpec<T> = SpringSpec(
        dampingRatio = SpringDamping,
        stiffness = SpringStiffness
    )
}

@Composable
fun oneShape(baseDp: Dp): RoundedCornerShape {
    val scale = LocalOneColors.current.radiusScale
    return RoundedCornerShape((baseDp.value * scale).dp)
}

@Composable
fun OneClientTheme(
    theme: OneThemeDefinition,
    accentOverrideHex: String?,
    animationsEnabled: Boolean,
    content: @Composable () -> Unit
) {
    val resolved = ResolvedOneColors.from(theme, accentOverrideHex)
    val uiFont = OneFonts.resolveUiFont(theme.font)
    val monoFont = OneFonts.resolveMonoFont(theme.mono_font)

    val colorScheme = if (resolved.isLight) {
        lightColorScheme(
            primary = resolved.brand,
            onPrimary = resolved.onBrandStrong,
            background = resolved.page,
            onBackground = resolved.fgPrimary,
            surface = resolved.card,
            onSurface = resolved.fgPrimary,
            surfaceVariant = resolved.pageElevated,
            onSurfaceVariant = resolved.fgSecondary,
            outline = resolved.border,
            error = resolved.danger
        )
    } else {
        darkColorScheme(
            primary = resolved.brand,
            onPrimary = resolved.onBrandStrong,
            background = resolved.page,
            onBackground = resolved.fgPrimary,
            surface = resolved.card,
            onSurface = resolved.fgPrimary,
            surfaceVariant = resolved.pageElevated,
            onSurfaceVariant = resolved.fgSecondary,
            outline = resolved.border,
            error = resolved.danger
        )
    }

    val typography = Typography(
        headlineLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Bold, fontSize = 26.sp, lineHeight = 32.sp),
        headlineMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 26.sp),
        titleLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 24.sp),
        titleMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 20.sp),
        bodyLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
        bodyMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
        labelLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 16.sp),
        labelMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 14.sp),
        labelSmall = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 10.sp, lineHeight = 12.sp)
    )

    CompositionLocalProvider(
        LocalOneColors provides resolved,
        LocalOneUiFont provides uiFont,
        LocalOneMonoFont provides monoFont,
        LocalOneAnimations provides animationsEnabled
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
