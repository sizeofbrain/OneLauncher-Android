package com.polyfrost.onelauncher.ui.screens

import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.R
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSecondaryButton
import com.polyfrost.onelauncher.ui.components.OneSettingsRow
import com.polyfrost.onelauncher.ui.components.OneToggle
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.oneShape

@Composable
fun OnboardingScreen(
    vm: LauncherViewModel,
    onComplete: () -> Unit
) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    var step by remember { mutableIntStateOf(0) }
    val stepTitles = listOf(
        "Welcome",
        "Location",
        "Terms",
        "Migration",
        "Language",
        "Account",
        "Preferences",
        "Bundles",
        "Optional Mods",
        "Summary"
    )
    var acceptedTerms by remember { mutableStateOf(true) }
    var selectedBundle by remember { mutableStateOf("OneClient 1.21.11 (Fabric)") }
    val selectedOptionalMods = remember { mutableStateListOf("Sodium", "Lithium", "EvergreenHUD", "Chatting", "CrashPatch") }
    var offlineUser by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize().background(c.page)) {
        Image(
            painter = painterResource(R.drawable.bg_caves_and_cliffs),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.22f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(c.page.copy(alpha = 0.55f), c.page)))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(painterResource(R.drawable.ic_oneclient_logo), null, modifier = Modifier.size(30.dp))
                        Text("OneClient Setup", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                    }
                    OneBadge("${step + 1} / ${stepTitles.size} • ${stepTitles[step]}")
                }
                LinearProgressIndicator(
                    progress = { (step + 1).toFloat() / stepTitles.size.toFloat() },
                    modifier = Modifier.fillMaxWidth().clip(oneShape(4.dp)),
                    color = c.brand,
                    trackColor = c.component
                )
            }

            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp),
                label = "onboarding_step"
            ) { currentStep ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (currentStep) {
                        0 -> {
                            Text("The one client you'll ever need.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            Text(
                                "Native Android port of Polyfrost OneLauncher built for Android 13, 14, 15, and 16 (API ${Build.VERSION.SDK_INT} detected). Manage Fabric, Forge, NeoForge, and Ornithe instances with OneConfig and Modrinth in one tap.",
                                color = c.fgSecondary,
                                fontSize = 14.sp
                            )
                            OneCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("Included in this Android port:", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                    Text("• Exact PolyGlass & Minecraft themes with live Theme Editor", color = c.fgSecondary, fontSize = 13.sp)
                                    Text("• Live Modrinth browser & direct package installer", color = c.fgSecondary, fontSize = 13.sp)
                                    Text("• Problem Mod Bisector, mclo.gs uploader, Wardrobe & Stats", color = c.fgSecondary, fontSize = 13.sp)
                                    Text("• Android GPU Renderer & JRE 8/17/21/25 runtime bridge", color = c.fgSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                        1 -> {
                            Text("Storage Location", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            Text("Android 13-16 Scoped Storage keeps instances isolated and fast without requiring legacy storage permissions.", color = c.fgSecondary, fontSize = 13.sp)
                            OneSettingsRow(
                                icon = Icons.Rounded.Folder,
                                title = "App External Data Directory",
                                description = vm.storage.rootDir.absolutePath
                            ) {
                                OneBadge("Active", c.success.copy(alpha = 0.2f), c.success)
                            }
                        }
                        2 -> {
                            Text("Terms & Open-Source License", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            OneCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("GPL-3.0-only Open Source", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                    Text("OneLauncher Android is open-source software ported from Polyfrost/OneLauncher. Crash reporting and telemetry remain off unless you opt in.", color = c.fgSecondary, fontSize = 13.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = acceptedTerms, onCheckedChange = { acceptedTerms = it })
                                        Text("I accept the GPL-3.0 terms & privacy policy", color = c.fgPrimary, fontSize = 13.sp)
                                    }
                                }
                            }
                        }
                        3 -> {
                            Text("Import Existing Launchers", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            val detected = vm.gameLauncher.detectExternalBridge()
                            OneCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        if (detected != null) "Detected Android MC Runtime: $detected" else "No external launcher detected on device",
                                        fontWeight = FontWeight.SemiBold,
                                        color = c.fgPrimary
                                    )
                                    Text("You can import .mrpack modpacks or link PojavLauncher, MojoLauncher, FoldCraft, or Zalith at any time from Instances.", color = c.fgSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                        4 -> {
                            Text("Language", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            val langs = listOf("en" to "English", "fi" to "Suomi", "de" to "Deutsch", "es" to "Español", "fr" to "Français", "ja" to "日本語")
                            langs.forEach { (code, label) ->
                                OneSettingsRow(
                                    icon = Icons.Rounded.Language,
                                    title = label,
                                    description = "Locale: $code",
                                    onClick = { vm.updateSettings { it.copy(languageTag = code) } }
                                ) {
                                    if (state.settings.languageTag == code) OneBadge("Selected", c.brand, c.onBrandStrong)
                                }
                            }
                        }
                        5 -> {
                            Text("Minecraft Account", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            OnePrimaryButton(
                                text = "Sign in with Microsoft",
                                icon = Icons.Rounded.Login,
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { vm.startMicrosoftLogin() }
                            )
                            Text("Or continue with an Offline Profile:", color = c.fgSecondary, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = offlineUser,
                                    onValueChange = { offlineUser = it },
                                    label = { Text("Username") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OneSecondaryButton(text = "Save", onClick = {
                                    vm.addOfflineAccount(offlineUser, false)
                                    offlineUser = ""
                                })
                            }
                            Text("Active: ${vm.activeAccount()?.username ?: "OnePlayer"}", color = c.fgSecondary, fontSize = 12.sp)
                        }
                        6 -> {
                            Text("Preferences & Theme", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            vm.allThemes().forEach { t ->
                                OneSettingsRow(
                                    icon = Icons.Rounded.Palette,
                                    title = t.name,
                                    description = "${t.font} • radius ${t.radius_scale}x",
                                    onClick = { vm.updateSettings { it.copy(themeId = t.id) } }
                                ) {
                                    if (state.settings.themeId == t.id) OneBadge("Active", c.brand, c.onBrandStrong)
                                }
                            }
                            OneSettingsRow(
                                icon = Icons.Rounded.RocketLaunch,
                                title = "Spring Animations",
                                description = "Enable OneLauncher spring transitions"
                            ) {
                                OneToggle(
                                    checked = state.settings.animationsEnabled,
                                    onCheckedChange = { enabled -> vm.updateSettings { it.copy(animationsEnabled = enabled) } }
                                )
                            }
                        }
                        7 -> {
                            Text("Choose OneClient Bundle", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            val bundles = listOf(
                                "OneClient 1.21.11 (Fabric)" to "Modern performance + OneConfig + Sodium + Lithium",
                                "OneClient 1.8.9 (Ornithe)" to "Classic PvP bundle with Patcher & EvergreenHUD",
                                "OneClient 26.1 (Fabric)" to "Bleeding-edge snapshot & next-gen Fabric mods"
                            )
                            bundles.forEach { (title, desc) ->
                                OneCard(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .then(if (selectedBundle == title) Modifier.border(2.dp, c.brand, oneShape(12.dp)) else Modifier),
                                    onClick = { selectedBundle = title }
                                ) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(title, fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                        Text(desc, color = c.fgSecondary, fontSize = 12.sp)
                                    }
                                }
                            }
                        }
                        8 -> {
                            Text("Optional Bundle Mods", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            val options = listOf("Sodium", "Lithium", "Iris Shaders", "EvergreenHUD", "Chatting", "CrashPatch", "Entity Culling")
                            options.forEach { modName ->
                                val checked = modName in selectedOptionalMods
                                OneCard(modifier = Modifier.fillMaxWidth(), onClick = {
                                    if (checked) selectedOptionalMods.remove(modName) else selectedOptionalMods.add(modName)
                                }) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(modName, color = c.fgPrimary, fontWeight = FontWeight.Medium)
                                        Checkbox(checked = checked, onCheckedChange = {
                                            if (it) selectedOptionalMods.add(modName) else selectedOptionalMods.remove(modName)
                                        })
                                    }
                                }
                            }
                        }
                        9 -> {
                            Text("Ready to Launch", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                            OneCard(modifier = Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        androidx.compose.material3.Icon(Icons.Rounded.CheckCircle, null, tint = c.success)
                                        Text("Setup Complete", fontWeight = FontWeight.Bold, color = c.fgPrimary)
                                    }
                                    Text("Account: ${vm.activeAccount()?.username ?: "OnePlayer"}", color = c.fgSecondary, fontSize = 13.sp)
                                    Text("Bundle: $selectedBundle", color = c.fgSecondary, fontSize = 13.sp)
                                    Text("Optional Mods: ${selectedOptionalMods.joinToString()}", color = c.fgSecondary, fontSize = 13.sp)
                                    Text("Theme: ${state.settings.themeId}", color = c.fgSecondary, fontSize = 13.sp)
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OneSecondaryButton(
                        text = "Back",
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        onClick = { step -= 1 }
                    )
                } else {
                    OneSecondaryButton(text = "Skip Setup", onClick = onComplete)
                }

                if (step < stepTitles.lastIndex) {
                    OnePrimaryButton(
                        text = "Next",
                        icon = Icons.AutoMirrored.Rounded.ArrowForward,
                        enabled = step != 2 || acceptedTerms,
                        onClick = { step += 1 }
                    )
                } else {
                    OnePrimaryButton(
                        text = "Finish & Enter",
                        icon = Icons.Rounded.RocketLaunch,
                        onClick = onComplete
                    )
                }
            }
        }
    }
}
