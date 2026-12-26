package com.polyfrost.onelauncher.ui.theme

import android.content.Context
import kotlinx.serialization.json.Json

object OneThemes {
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    val BuiltinDark = OneThemeDefinition(
        id = "dark",
        name = "PolyGlass Dark",
        radius_scale = 1f,
        font = "Poppins",
        mono_font = "JetBrains Mono",
        colors = ThemePaletteHex(
            light = false,
            page = "#11171C",
            page_elevated = "#151C22",
            card = "#1A2229",
            component = "#1A2229",
            border = "#FFFFFF1A",
            text = "#D5DBFF",
            text_secondary = "#757883",
            accent = "#2B4BFF"
        ),
        builtin = true
    )

    val BuiltinLight = OneThemeDefinition(
        id = "light",
        name = "PolyGlass Light",
        radius_scale = 1f,
        font = "Poppins",
        mono_font = "JetBrains Mono",
        colors = ThemePaletteHex(
            light = true,
            page = "#D0D7F3",
            page_elevated = "#D9E0F7",
            card = "#E3EAFB",
            component = "#EBF2FF",
            border = "#A3A3A34D",
            text = "#000000",
            text_secondary = "#4E5661",
            accent = "#2B4BFF"
        ),
        builtin = true
    )

    val BuiltinMinecraftDark = OneThemeDefinition(
        id = "minecraft-dark",
        name = "Minecraft Dark",
        radius_scale = 0f,
        font = "Minecraft",
        mono_font = "Minecraft",
        pixel_font_size = 10f,
        pixel_icons = true,
        colors = ThemePaletteHex(
            light = false,
            page = "#11171C",
            page_elevated = "#171F24",
            card = "#1A2229",
            component = "#1E262B",
            border = "#FFFFFF1A",
            text = "#D5DBFF",
            text_secondary = "#757883",
            accent = "#2B4BFF"
        ),
        builtin = true
    )

    val BuiltinMinecraftLight = OneThemeDefinition(
        id = "minecraft-light",
        name = "Minecraft Light",
        radius_scale = 0f,
        font = "Minecraft",
        mono_font = "Minecraft",
        pixel_font_size = 10f,
        pixel_icons = true,
        colors = ThemePaletteHex(
            light = true,
            page = "#E8EDFF",
            page_elevated = "#DCE2F9",
            card = "#F5F8FF",
            component = "#D0D7F3",
            border = "#A3A3A34D",
            text = "#000000",
            text_secondary = "#4E5661",
            accent = "#2B4BFF"
        ),
        builtin = true
    )

    val Defaults: List<OneThemeDefinition> = listOf(
        BuiltinDark,
        BuiltinLight,
        BuiltinMinecraftDark,
        BuiltinMinecraftLight
    )

    fun loadFromAssets(context: Context): List<OneThemeDefinition> {
        val ids = listOf("dark", "light", "minecraft-dark", "minecraft-light")
        return ids.mapNotNull { id ->
            runCatching {
                val raw = context.assets.open("themes/$id.json").bufferedReader().use { it.readText() }
                json.decodeFromString<OneThemeDefinition>(raw).copy(id = id, builtin = true)
            }.getOrNull()
        }.ifEmpty { Defaults }
    }

    fun resolve(id: String, systemDark: Boolean, allThemes: List<OneThemeDefinition>): OneThemeDefinition {
        val effectiveId = when (id) {
            "system", "system:dark" -> if (systemDark) "dark" else "light"
            "system:minecraft-dark" -> if (systemDark) "minecraft-dark" else "minecraft-light"
            "amoled", "grey" -> "dark"
            "white" -> "light"
            else -> id
        }
        return allThemes.find { it.id == effectiveId } ?: allThemes.firstOrNull() ?: BuiltinDark
    }
}
