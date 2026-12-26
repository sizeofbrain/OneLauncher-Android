package com.polyfrost.onelauncher.ui.theme

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.polyfrost.onelauncher.R

object OneFonts {
    val Poppins = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_semibold, FontWeight.SemiBold),
        Font(R.font.poppins_bold, FontWeight.Bold)
    )

    val JetBrainsMono = FontFamily(
        Font(R.font.jetbrains_mono, FontWeight.Normal),
        Font(R.font.jetbrains_mono, FontWeight.Medium),
        Font(R.font.jetbrains_mono, FontWeight.Bold)
    )

    val Minecraft = FontFamily(
        Font(R.font.minecraft_regular, FontWeight.Normal),
        Font(R.font.minecraft_regular, FontWeight.Medium),
        Font(R.font.minecraft_bold, FontWeight.SemiBold),
        Font(R.font.minecraft_bold, FontWeight.Bold)
    )

    fun resolveUiFont(name: String): FontFamily = when {
        name.equals("Minecraft", ignoreCase = true) -> Minecraft
        name.equals("JetBrains Mono", ignoreCase = true) -> JetBrainsMono
        else -> Poppins
    }

    fun resolveMonoFont(name: String): FontFamily = when {
        name.equals("Minecraft", ignoreCase = true) -> Minecraft
        else -> JetBrainsMono
    }
}
