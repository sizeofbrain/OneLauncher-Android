package com.polyfrost.onelauncher.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Api
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.data.AndroidRenderer
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSecondaryButton
import com.polyfrost.onelauncher.ui.components.OneSectionHeader
import com.polyfrost.onelauncher.ui.components.OneSettingsRow
import com.polyfrost.onelauncher.ui.components.OneToggle
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.OneColorMath
import com.polyfrost.onelauncher.ui.theme.OneThemeDefinition
import com.polyfrost.onelauncher.ui.theme.ThemePaletteHex
import com.polyfrost.onelauncher.ui.theme.oneShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    vm: LauncherViewModel,
    onReplayOnboarding: () -> Unit
) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val releases by vm.releases.collectAsState()
    val uriHandler = LocalUriHandler.current

    val sections = listOf(
        "Appearance",
        "Theme Editor",
        "Minecraft",
        "Accounts",
        "Launcher",
        "Java",
        "Storage",
        "APIs",
        "Language",
        "Developer",
        "Changelog"
    )
    var selectedSection by remember { mutableStateOf("Appearance") }

    Column(modifier = Modifier.fillMaxSize().background(c.page)) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.pageElevated)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(sections) { section ->
                FilterChip(
                    selected = selectedSection == section,
                    onClick = { selectedSection = section },
                    label = { Text(section, fontSize = 12.sp) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedSection) {
                "Appearance" -> {
                    item { OneSectionHeader("Themes") }
                    item {
                        OneSettingsRow(
                            icon = Icons.Rounded.Palette,
                            title = "Follow System Theme",
                            description = "Automatically switch PolyGlass Dark and Light with Android 13-16 system theme",
                            onClick = { vm.updateSettings { it.copy(themeId = "system:dark") } }
                        ) {
                            if (state.settings.themeId == "system:dark") OneBadge("Active", c.brand, c.onBrandStrong)
                        }
                    }
                    items(vm.allThemes()) { theme ->
                        OneSettingsRow(
                            icon = Icons.Rounded.Palette,
                            title = theme.name,
                            description = "${theme.font} • ${if (theme.colors.light) "Light" else "Dark"} • radius ${theme.radius_scale}x",
                            onClick = { vm.updateSettings { it.copy(themeId = theme.id) } }
                        ) {
                            if (state.settings.themeId == theme.id) OneBadge("Active", c.brand, c.onBrandStrong)
                        }
                    }
                    item {
                        OneSectionHeader("Accent Color")
                        val accents = listOf("#2B4BFF", "#1BD96A", "#F16436", "#E06C75", "#C678DD", "#E5C07B", "#00BCD4")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            accents.forEach { hex ->
                                val col = OneColorMath.parseHex(hex)
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(oneShape(18.dp))
                                        .background(col)
                                        .border(
                                            width = if (state.settings.accentHex == hex) 3.dp else 1.dp,
                                            color = if (state.settings.accentHex == hex) c.fgStrong else c.border,
                                            shape = oneShape(18.dp)
                                        )
                                        .clickable { vm.updateSettings { it.copy(accentHex = hex) } }
                                )
                            }
                            OneSecondaryButton(text = "Reset", onClick = { vm.updateSettings { it.copy(accentHex = null) } })
                        }
                    }
                    item {
                        OneSettingsRow(
                            icon = Icons.Rounded.RocketLaunch,
                            title = "Animations",
                            description = "Enable OneClient spring animations"
                        ) {
                            OneToggle(
                                checked = state.settings.animationsEnabled,
                                onCheckedChange = { v -> vm.updateSettings { it.copy(animationsEnabled = v) } }
                            )
                        }
                    }
                }

                "Theme Editor" -> {
                    item {
                        var name by remember { mutableStateOf("My Custom PolyGlass") }
                        var pageHex by remember { mutableStateOf("#11171C") }
                        var elevatedHex by remember { mutableStateOf("#151C22") }
                        var cardHex by remember { mutableStateOf("#1A2229") }
                        var textHex by remember { mutableStateOf("#D5DBFF") }
                        var accentHex by remember { mutableStateOf("#2B4BFF") }
                        var radiusScale by remember { mutableStateOf(1f) }
                        var isLight by remember { mutableStateOf(false) }

                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OneSectionHeader("Custom Theme Editor")
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Theme Name") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = pageHex, onValueChange = { pageHex = it }, label = { Text("Page Hex") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = elevatedHex, onValueChange = { elevatedHex = it }, label = { Text("Elevated Surface Hex") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = cardHex, onValueChange = { cardHex = it }, label = { Text("Card Hex") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = textHex, onValueChange = { textHex = it }, label = { Text("Primary Text Hex") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = accentHex, onValueChange = { accentHex = it }, label = { Text("Accent Hex") }, modifier = Modifier.fillMaxWidth())
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Light Theme", color = c.fgPrimary)
                                OneToggle(checked = isLight, onCheckedChange = { isLight = it })
                            }
                            Text("Corner Radius Scale: ${String.format("%.2f", radiusScale)}x", color = c.fgSecondary, fontSize = 12.sp)
                            Slider(value = radiusScale, onValueChange = { radiusScale = it }, valueRange = 0f..1.5f)
                            OnePrimaryButton(
                                text = "Save & Apply Custom Theme",
                                modifier = Modifier.fillMaxWidth(),
                                onClick = {
                                    vm.saveCustomTheme(
                                        OneThemeDefinition(
                                            id = name.lowercase().replace(Regex("[^a-z0-9]+"), "-"),
                                            name = name,
                                            radius_scale = radiusScale,
                                            colors = ThemePaletteHex(
                                                light = isLight,
                                                page = pageHex,
                                                page_elevated = elevatedHex,
                                                card = cardHex,
                                                component = cardHex,
                                                border = if (isLight) "#A3A3A34D" else "#FFFFFF1A",
                                                text = textHex,
                                                text_secondary = "#757883",
                                                accent = accentHex
                                            ),
                                            builtin = false
                                        )
                                    )
                                }
                            )
                        }
                    }
                }

                "Minecraft" -> {
                    item {
                        OneSectionHeader("Default Memory (${state.settings.defaultMemoryMb} MB)")
                        Slider(
                            value = state.settings.defaultMemoryMb.toFloat(),
                            onValueChange = { v -> vm.updateSettings { it.copy(defaultMemoryMb = v.toInt()) } },
                            valueRange = 1024f..8192f,
                            steps = 13
                        )
                        OneSectionHeader("Default Android GPU Renderer")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AndroidRenderer.entries.forEach { r ->
                                FilterChip(
                                    selected = state.settings.defaultRenderer == r,
                                    onClick = { vm.updateSettings { it.copy(defaultRenderer = r) } },
                                    label = { Text(r.displayName, fontSize = 12.sp) }
                                )
                            }
                        }
                        OneSettingsRow(
                            icon = Icons.Rounded.VideogameAsset,
                            title = "Fullscreen & Cutout Mode",
                            description = "Use edge-to-edge display on Android 13-16"
                        ) {
                            OneToggle(
                                checked = state.settings.fullscreenMode,
                                onCheckedChange = { v -> vm.updateSettings { it.copy(fullscreenMode = v) } }
                            )
                        }
                    }
                }

                "Accounts" -> {
                    item {
                        OnePrimaryButton(
                            text = "Sign in with Microsoft",
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { vm.startMicrosoftLogin() }
                        )
                    }
                    items(state.accounts, key = { it.id }) { acc ->
                        OneSettingsRow(
                            icon = Icons.Rounded.Person,
                            title = acc.username,
                            description = "${if (acc.isMicrosoft) "Microsoft" else "Offline"} • ${acc.uuid.take(12)}...",
                            onClick = { vm.switchAccount(acc.id) }
                        ) {
                            if (acc.active) OneBadge("Active", c.brand, c.onBrandStrong)
                        }
                    }
                }

                "Launcher" -> {
                    item {
                        OneSettingsRow(
                            icon = Icons.Rounded.Refresh,
                            title = "Automatic Update Checks",
                            description = "Check Polyfrost/OneLauncher GitHub Releases on startup"
                        ) {
                            OneToggle(
                                checked = state.settings.autoCheckUpdates,
                                onCheckedChange = { v -> vm.updateSettings { it.copy(autoCheckUpdates = v) } }
                            )
                        }
                        OneSettingsRow(
                            icon = Icons.Rounded.RocketLaunch,
                            title = "Confirm External Links",
                            description = "Prompt before opening external browser links"
                        ) {
                            OneToggle(
                                checked = state.settings.confirmExternalLinks,
                                onCheckedChange = { v -> vm.updateSettings { it.copy(confirmExternalLinks = v) } }
                            )
                        }
                        OneSettingsRow(
                            icon = Icons.Rounded.History,
                            title = "Replay Onboarding Wizard",
                            description = "Walk through the 10-step OneClient setup again",
                            onClick = onReplayOnboarding
                        ) {
                            OneSecondaryButton(text = "Replay", onClick = onReplayOnboarding)
                        }
                    }
                }

                "Java" -> {
                    item { OneSectionHeader("Android JRE Runtimes (aarch64)") }
                    items(state.javaRuntimes, key = { it.id }) { rt ->
                        OneSettingsRow(
                            icon = Icons.Rounded.Memory,
                            title = rt.name,
                            description = "Java ${rt.majorVersion} • ${rt.path}",
                            onClick = { vm.toggleRuntimeInstalled(rt.id) }
                        ) {
                            OneBadge(
                                text = if (rt.installed) "Installed" else "Install",
                                color = if (rt.installed) c.success.copy(alpha = 0.2f) else c.brand,
                                textColor = if (rt.installed) c.success else c.onBrandStrong
                            )
                        }
                    }
                }

                "Storage" -> {
                    item {
                        val instKb = vm.storage.calculateFolderSizeBytes(vm.storage.instancesDir) / 1024
                        val rtKb = vm.storage.calculateFolderSizeBytes(vm.storage.runtimesDir) / 1024
                        val cacheKb = vm.storage.calculateFolderSizeBytes(vm.storage.cacheDir) / 1024
                        OneSettingsRow(
                            icon = Icons.Rounded.Storage,
                            title = "Instances Storage",
                            description = vm.storage.instancesDir.absolutePath
                        ) { OneBadge("$instKb KB") }
                        OneSettingsRow(
                            icon = Icons.Rounded.Memory,
                            title = "Java Runtimes",
                            description = vm.storage.runtimesDir.absolutePath
                        ) { OneBadge("$rtKb KB") }
                        OneSettingsRow(
                            icon = Icons.Rounded.DeleteSweep,
                            title = "Clear Launcher Cache",
                            description = "Currently using $cacheKb KB",
                            danger = true,
                            onClick = { vm.clearLauncherCache() }
                        ) {
                            OnePrimaryButton(text = "Clear", danger = true, onClick = { vm.clearLauncherCache() })
                        }
                    }
                }

                "APIs" -> {
                    item {
                        OneSettingsRow(
                            icon = Icons.Rounded.Api,
                            title = "Modrinth API v2",
                            description = state.settings.modrinthApiUrl
                        ) { OneBadge("Connected", c.modrinth.copy(alpha = 0.2f), c.modrinth) }
                        OutlinedTextField(
                            value = state.settings.curseForgeApiKey,
                            onValueChange = { k -> vm.updateSettings { it.copy(curseForgeApiKey = k) } },
                            label = { Text("CurseForge API Key (Optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                "Language" -> {
                    val langs = listOf("en" to "English", "fi" to "Suomi", "de" to "Deutsch", "es" to "Español", "fr" to "Français", "ja" to "日本語", "ko" to "한국어", "zh-CN" to "简体中文")
                    items(langs) { (code, name) ->
                        OneSettingsRow(
                            icon = Icons.Rounded.Language,
                            title = name,
                            description = "Android 13+ per-app locale: $code",
                            onClick = { vm.updateSettings { it.copy(languageTag = code) } }
                        ) {
                            if (state.settings.languageTag == code) OneBadge("Active", c.brand, c.onBrandStrong)
                        }
                    }
                }

                "Developer" -> {
                    item {
                        OneSettingsRow(
                            icon = Icons.Rounded.Code,
                            title = "Developer Mode",
                            description = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • ${Build.SUPPORTED_ABIS.joinToString()}"
                        ) {
                            OneToggle(
                                checked = state.settings.developerMode,
                                onCheckedChange = { v -> vm.updateSettings { it.copy(developerMode = v) } }
                            )
                        }
                        OneSettingsRow(
                            icon = Icons.Rounded.Code,
                            title = "Detected Launch Bridge",
                            description = vm.gameLauncher.detectExternalBridge() ?: "Embedded JRE mode (no external bridge installed)"
                        ) { OneBadge("API ${Build.VERSION.SDK_INT}") }
                    }
                }

                "Changelog" -> {
                    item { OneSectionHeader("Polyfrost/OneLauncher Releases") }
                    if (releases.isEmpty()) {
                        item { Text("Loading GitHub releases...", color = c.fgSecondary) }
                    } else {
                        items(releases) { rel ->
                            OneCard(modifier = Modifier.fillMaxWidth(), onClick = { uriHandler.openUri(rel.htmlUrl) }) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(rel.name, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                                        OneBadge(rel.tagName, c.brand.copy(alpha = 0.2f), c.brand)
                                    }
                                    Text(rel.publishedAt, color = c.fgSecondary, fontSize = 11.sp)
                                    Text(rel.body.take(280), color = c.fgSecondary, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
