package com.polyfrost.onelauncher.ui.theme

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

@Serializable
data class ThemePaletteHex(
    val light: Boolean = false,
    val page: String = "#11171C",
    val page_elevated: String = "#151C22",
    val card: String = "#1A2229",
    val component: String = "#1A2229",
    val border: String = "#FFFFFF1A",
    val text: String = "#D5DBFF",
    val text_secondary: String = "#757883",
    val accent: String = "#2B4BFF"
)

@Serializable
data class OneThemeDefinition(
    val id: String = "dark",
    val name: String = "PolyGlass Dark",
    val radius_scale: Float = 1f,
    val font: String = "Poppins",
    val mono_font: String = "JetBrains Mono",
    val pixel_font_size: Float? = null,
    val pixel_icons: Boolean = false,
    val colors: ThemePaletteHex = ThemePaletteHex(),
    val builtin: Boolean = true
)

object OneColorMath {
    val ModrinthColor = Color(0xFF1BD96A)
    val CurseForgeColor = Color(0xFFF16436)
    val Danger = Color(0xFFFF4444)
    val DangerHover = Color(0xFFD63434)
    val DangerPressed = Color(0xFFFF5656)
    val DangerDisabled = Color(0xFFEB3030)
    val Success = Color(0xFF239A60)
    val ToastAction = Color(0xFF9BA1A6)

    private val OnLightBg = Color(22, 30, 54)
    private val OnDarkBg = Color(213, 219, 255)
    private const val MinLightTextContrast = 3.0f

    fun parseHex(raw: String, fallback: Color = Color(0xFF2B4BFF)): Color {
        val digits = raw.trim().removePrefix("#")
        return try {
            when (digits.length) {
                6 -> {
                    val rgb = digits.toLong(16)
                    Color(
                        red = ((rgb shr 16) and 0xFF).toInt(),
                        green = ((rgb shr 8) and 0xFF).toInt(),
                        blue = (rgb and 0xFF).toInt(),
                        alpha = 255
                    )
                }
                8 -> {
                    val rgba = digits.toLong(16)
                    Color(
                        red = ((rgba shr 24) and 0xFF).toInt(),
                        green = ((rgba shr 16) and 0xFF).toInt(),
                        blue = ((rgba shr 8) and 0xFF).toInt(),
                        alpha = (rgba and 0xFF).toInt()
                    )
                }
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }

    fun formatHex(color: Color): String {
        val r = (color.red * 255f).roundToInt().coerceIn(0, 255)
        val g = (color.green * 255f).roundToInt().coerceIn(0, 255)
        val b = (color.blue * 255f).roundToInt().coerceIn(0, 255)
        return String.format("#%02X%02X%02X", r, g, b)
    }

    fun mix(a: Color, b: Color, amount: Float): Color {
        val t = amount.coerceIn(0f, 1f)
        return Color(
            red = a.red + (b.red - a.red) * t,
            green = a.green + (b.green - a.green) * t,
            blue = a.blue + (b.blue - a.blue) * t,
            alpha = a.alpha + (b.alpha - a.alpha) * t
        )
    }

    private fun linearize(channel: Float): Float {
        return if (channel <= 0.03928f) {
            channel / 12.92f
        } else {
            ((channel + 0.055f) / 1.055f).pow(2.4f)
        }
    }

    fun luminance(c: Color): Float {
        return 0.2126f * linearize(c.red) + 0.7152f * linearize(c.green) + 0.0722f * linearize(c.blue)
    }

    fun contrast(a: Color, b: Color): Float {
        val la = luminance(a)
        val lb = luminance(b)
        return (max(la, lb) + 0.05f) / (min(la, lb) + 0.05f)
    }

    fun needsDarkText(background: Color, lightText: Color = OnDarkBg): Boolean {
        return contrast(lightText, background) < MinLightTextContrast
    }

    fun textOn(background: Color, lightText: Color = OnDarkBg, darkText: Color = OnLightBg): Color {
        return if (needsDarkText(background, lightText)) darkText else lightText
    }
}

data class ResolvedOneColors(
    val isLight: Boolean,
    val page: Color,
    val pageElevated: Color,
    val card: Color,
    val component: Color,
    val componentHover: Color,
    val componentPressed: Color,
    val componentDisabled: Color,
    val border: Color,
    val borderHover: Color,
    val borderPressed: Color,
    val fgPrimary: Color,
    val fgPrimaryHover: Color,
    val fgPrimaryPressed: Color,
    val fgPrimaryDisabled: Color,
    val fgSecondary: Color,
    val fgStrong: Color,
    val brand: Color,
    val brandHover: Color,
    val brandPressed: Color,
    val brandDisabled: Color,
    val onBrand: Color,
    val onBrandStrong: Color,
    val onMedia: Color,
    val onArt: Color,
    val onArtSecondary: Color,
    val ghostOverlay: Color,
    val ghostOverlayHover: Color,
    val ghostOverlayPressed: Color,
    val selectionBg: Color,
    val danger: Color,
    val success: Color,
    val modrinth: Color,
    val curseforge: Color,
    val codeInfo: Color,
    val codeWarn: Color,
    val codeError: Color,
    val codeDebug: Color,
    val codeChat: Color,
    val codeMuted: Color,
    val radiusScale: Float,
    val pixelIcons: Boolean
) {
    companion object {
        fun from(theme: OneThemeDefinition, accentOverrideHex: String?): ResolvedOneColors {
            val p = theme.colors
            val isLight = p.light
            val strong = if (isLight) Color.Black else Color.White
            val page = OneColorMath.parseHex(p.page, Color(0xFF11171C))
            val pageElevated = OneColorMath.parseHex(p.page_elevated, Color(0xFF151C22))
            val card = OneColorMath.parseHex(p.card, Color(0xFF1A2229))
            val component = OneColorMath.parseHex(p.component, Color(0xFF1A2229))
            val border = OneColorMath.parseHex(p.border, Color(0x1AFFFFFF))
            val text = OneColorMath.parseHex(p.text, Color(0xFFD5DBFF))
            val textSecondary = OneColorMath.parseHex(p.text_secondary, Color(0xFF757883))
            val accent = accentOverrideHex
                ?.takeIf { it.isNotBlank() }
                ?.let { OneColorMath.parseHex(it, OneColorMath.parseHex(p.accent)) }
                ?: OneColorMath.parseHex(p.accent, Color(0xFF2B4BFF))

            val lightText = if (!isLight) text else Color(213, 219, 255)
            val darkText = if (isLight) text else Color(22, 30, 54)
            val needsDarkOnBrand = OneColorMath.needsDarkText(accent, lightText)

            return ResolvedOneColors(
                isLight = isLight,
                page = page,
                pageElevated = pageElevated,
                card = card,
                component = component,
                componentHover = OneColorMath.mix(component, strong, 0.04f),
                componentPressed = OneColorMath.mix(component, strong, 0.09f),
                componentDisabled = OneColorMath.mix(component, page, 0.5f),
                border = border,
                borderHover = border.copy(alpha = (border.alpha * 1.6f).coerceAtMost(1f)),
                borderPressed = border.copy(alpha = (border.alpha * 2.2f).coerceAtMost(1f)),
                fgPrimary = text,
                fgPrimaryHover = OneColorMath.mix(text, strong, 0.12f),
                fgPrimaryPressed = OneColorMath.mix(text, strong, 0.25f),
                fgPrimaryDisabled = OneColorMath.mix(text, page, 0.3f),
                fgSecondary = textSecondary,
                fgStrong = strong,
                brand = accent,
                brandHover = OneColorMath.mix(accent, Color.Black, 0.13f),
                brandPressed = OneColorMath.mix(accent, Color.White, 0.06f),
                brandDisabled = OneColorMath.mix(accent, page, 0.5f),
                onBrand = OneColorMath.textOn(accent, lightText, darkText),
                onBrandStrong = if (needsDarkOnBrand) darkText else Color.White,
                onMedia = lightText,
                onArt = if (isLight) lightText else text,
                onArtSecondary = if (isLight) lightText.copy(alpha = 190f / 255f) else textSecondary,
                ghostOverlay = strong.copy(alpha = 12f / 255f),
                ghostOverlayHover = strong.copy(alpha = 26f / 255f),
                ghostOverlayPressed = strong.copy(alpha = 38f / 255f),
                selectionBg = accent.copy(alpha = 60f / 255f),
                danger = OneColorMath.Danger,
                success = OneColorMath.Success,
                modrinth = OneColorMath.ModrinthColor,
                curseforge = OneColorMath.CurseForgeColor,
                codeInfo = if (isLight) Color(30, 100, 200) else Color(97, 175, 239),
                codeWarn = if (isLight) Color(150, 95, 0) else Color(229, 192, 123),
                codeError = if (isLight) Color(200, 45, 55) else Color(224, 108, 117),
                codeDebug = if (isLight) Color(55, 125, 45) else Color(152, 195, 121),
                codeChat = if (isLight) Color(150, 50, 170) else Color(198, 120, 221),
                codeMuted = if (isLight) Color(95, 104, 118) else Color(120, 128, 140),
                radiusScale = theme.radius_scale.coerceIn(0f, 1.5f),
                pixelIcons = theme.pixel_icons
            )
        }
    }
}
