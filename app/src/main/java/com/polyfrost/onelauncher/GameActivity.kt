package com.polyfrost.onelauncher

import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.polyfrost.onelauncher.data.AndroidGameLauncher
import com.polyfrost.onelauncher.data.ClusterInstance
import com.polyfrost.onelauncher.data.MinecraftInstaller
import com.polyfrost.onelauncher.data.ModrinthClient
import com.polyfrost.onelauncher.data.PreparedLaunchArtifacts
import com.polyfrost.onelauncher.data.StorageRepository
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OneLogLine
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSecondaryButton
import com.polyfrost.onelauncher.ui.components.OneToggle
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.LocalOneMonoFont
import com.polyfrost.onelauncher.ui.theme.OneClientTheme
import com.polyfrost.onelauncher.ui.theme.OneMotion
import com.polyfrost.onelauncher.ui.theme.OneThemes
import com.polyfrost.onelauncher.ui.theme.oneShape
import kotlinx.coroutines.delay
import java.io.File
import kotlin.math.roundToInt

class GameActivity : ComponentActivity() {
    private val rightShiftState = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())

        val storage = StorageRepository(this)
        val persisted = storage.load()
        val clusterId = intent.getLongExtra("cluster_id", persisted.activeClusterId)
        val cluster = persisted.clusters.find { it.id == clusterId } ?: persisted.clusters.first()
        val modrinth = ModrinthClient()
        val installer = MinecraftInstaller(storage, modrinth)
        val launcher = AndroidGameLauncher(this, storage)
        val builtinThemes = OneThemes.loadFromAssets(this)

        setContent {
            val systemDark = isSystemInDarkTheme()
            val theme = OneThemes.resolve(persisted.settings.themeId, systemDark, builtinThemes + persisted.customThemes)
            OneClientTheme(
                theme = theme,
                accentOverrideHex = persisted.settings.accentHex,
                animationsEnabled = persisted.settings.animationsEnabled
            ) {
                InGameSurfaceScreen(
                    initialCluster = cluster,
                    storage = storage,
                    installer = installer,
                    launcher = launcher,
                    oneConfigOpen = rightShiftState.value,
                    onToggleOneConfig = { rightShiftState.value = it },
                    onExitGame = { finish() }
                )
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_SHIFT_RIGHT) {
            rightShiftState.value = !rightShiftState.value
            return true
        }
        return super.onKeyDown(keyCode, event)
    }
}

@Composable
private fun InGameSurfaceScreen(
    initialCluster: ClusterInstance,
    storage: StorageRepository,
    installer: MinecraftInstaller,
    launcher: AndroidGameLauncher,
    oneConfigOpen: Boolean,
    onToggleOneConfig: (Boolean) -> Unit,
    onExitGame: () -> Unit
) {
    val c = LocalOneColors.current
    val mono = LocalOneMonoFont.current
    var cluster by remember { mutableStateOf(initialCluster) }
    var preparing by remember { mutableStateOf(true) }
    var progress by remember { mutableFloatStateOf(0.05f) }
    var statusText by remember { mutableStateOf("Booting OneClient Android Runtime...") }
    val logs = remember { mutableStateListOf<String>() }
    var artifacts by remember { mutableStateOf<PreparedLaunchArtifacts?>(null) }

    var showF3 by remember { mutableStateOf(true) }
    var showKeystrokes by remember { mutableStateOf(true) }
    var showFpsHud by remember { mutableStateOf(true) }
    var showCoordsHud by remember { mutableStateOf(true) }
    var activeHotbarSlot by remember { mutableIntStateOf(0) }
    var yaw by remember { mutableFloatStateOf(0f) }
    var pitch by remember { mutableFloatStateOf(0f) }
    var posX by remember { mutableFloatStateOf(128.5f) }
    var posY by remember { mutableFloatStateOf(64.0f) }
    var posZ by remember { mutableFloatStateOf(-42.2f) }
    var fpsCounter by remember { mutableIntStateOf(120) }
    var cpsCounter by remember { mutableIntStateOf(0) }
    var hudScale by remember { mutableFloatStateOf(1.0f) }
    var fovSlider by remember { mutableFloatStateOf(90f) }

    LaunchedEffect(Unit) {
        logs.add("[OneClient] Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) | ${cluster.renderer.displayName}")
        val prepared = installer.prepareClusterFiles(
            cluster = cluster,
            onStep = { p, msg ->
                progress = p
                statusText = msg
            },
            onLog = { line -> logs.add(line) }
        )
        artifacts = prepared
        val logFile = File(storage.instanceDir(cluster.id), "logs/latest.log")
        logFile.writeText(logs.joinToString("\n"))
        delay(350)
        preparing = false
    }

    LaunchedEffect(preparing) {
        if (!preparing) {
            while (true) {
                delay(700)
                fpsCounter = (114..120).random()
                if (cpsCounter > 0) cpsCounter = (cpsCounter - 2).coerceAtLeast(0)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0F14))
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    yaw = (yaw + dragAmount.x * 0.25f) % 360f
                    pitch = (pitch + dragAmount.y * 0.25f).coerceIn(-90f, 90f)
                }
            }
    ) {
        Image(
            painter = painterResource(R.drawable.bg_caves_and_cliffs),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset((-yaw * 0.4f).roundToInt(), (-pitch * 0.3f).roundToInt()) }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.45f))))
        )

        if (!preparing) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - 14f, cy), Offset(cx + 14f, cy), strokeWidth = 3f)
                drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, cy - 14f), Offset(cx, cy + 14f), strokeWidth = 3f)
            }
        }

        if (preparing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(c.page.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                OneCard(modifier = Modifier.width(460.dp)) {
                    Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Image(painterResource(R.drawable.ic_oneclient_logo), null, modifier = Modifier.size(34.dp))
                            Column {
                                Text("Launching ${cluster.name}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                                Text("Minecraft ${cluster.mcVersion} • ${cluster.loader.displayName} • ${cluster.renderer.displayName}", fontSize = 12.sp, color = c.fgSecondary)
                            }
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().clip(oneShape(6.dp)),
                            color = c.brand,
                            trackColor = c.component
                        )
                        Text(statusText, color = c.fgPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        logs.takeLast(3).forEach { line -> OneLogLine(line) }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (showFpsHud) {
                    HudPill("OneClient ${cluster.mcVersion} | $fpsCounter FPS | $cpsCounter CPS")
                }
                if (showCoordsHud) {
                    HudPill("XYZ: ${posX.roundToInt()} / ${posY.roundToInt()} / ${posZ.roundToInt()} | Yaw ${yaw.roundToInt()}°")
                }
                if (showF3) {
                    val jarState = if (artifacts?.clientJar != null) "client.jar OK" else "offline mode"
                    val modCount = artifacts?.downloadedModJars?.size ?: 0
                    HudPill("API ${Build.VERSION.SDK_INT} • ${cluster.renderer.name} • $jarState • $modCount real JARs")
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HudControlButton("F3", active = showF3) { showF3 = !showF3 }
                HudControlButton("RSHIFT", active = oneConfigOpen, accent = true) { onToggleOneConfig(!oneConfigOpen) }
                HudControlButton("EXIT") { onExitGame() }
            }

            if (showKeystrokes) {
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 18.dp, bottom = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TouchPadKey("W") { posZ -= 1.2f }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TouchPadKey("A") { posX -= 1.2f }
                        TouchPadKey("S") { posZ += 1.2f }
                        TouchPadKey("D") { posX += 1.2f }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .clip(oneShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), oneShape(8.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                (1..9).forEach { slot ->
                    val selected = activeHotbarSlot == slot - 1
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(oneShape(6.dp))
                            .background(if (selected) c.brand.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.1f))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) Color.White else Color.White.copy(alpha = 0.2f),
                                shape = oneShape(6.dp)
                            )
                            .clickable { activeHotbarSlot = slot - 1 },
                        contentAlignment = Alignment.Center
                    ) {
                        Text("$slot", color = Color.White, fontFamily = mono, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TouchPadKey("ATK") { cpsCounter = (cpsCounter + 2).coerceAtMost(20) }
                    TouchPadKey("USE") { cpsCounter = (cpsCounter + 1).coerceAtMost(20) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TouchPadKey("SHFT") { posY = (posY - 0.5f).coerceAtLeast(60f) }
                    TouchPadKey("JUMP") { posY += 1.25f }
                }
            }
        }

        AnimatedVisibility(
            visible = oneConfigOpen && !preparing,
            enter = fadeIn(OneMotion.homeSpring()) + scaleIn(OneMotion.homeSpring(), initialScale = 0.92f),
            exit = fadeOut(OneMotion.homeSpring()) + scaleOut(OneMotion.homeSpring(), targetScale = 0.94f),
            modifier = Modifier.fillMaxSize()
        ) {
            OneConfigRightShiftGui(
                cluster = cluster,
                artifacts = artifacts,
                logs = logs,
                showFpsHud = showFpsHud,
                showCoordsHud = showCoordsHud,
                showKeystrokes = showKeystrokes,
                hudScale = hudScale,
                fov = fovSlider,
                onToggleFps = { showFpsHud = it },
                onToggleCoords = { showCoordsHud = it },
                onToggleKeystrokes = { showKeystrokes = it },
                onHudScaleChange = { hudScale = it },
                onFovChange = { fovSlider = it },
                onToggleMod = { modId ->
                    cluster = cluster.copy(mods = cluster.mods.map { if (it.id == modId) it.copy(enabled = !it.enabled) else it })
                },
                onLaunchExternalGlBridge = { launcher.launchExternalBridge(cluster) },
                hasExternalBridge = launcher.detectExternalBridge() != null,
                onClose = { onToggleOneConfig(false) }
            )
        }
    }
}

@Composable
private fun OneConfigRightShiftGui(
    cluster: ClusterInstance,
    artifacts: PreparedLaunchArtifacts?,
    logs: List<String>,
    showFpsHud: Boolean,
    showCoordsHud: Boolean,
    showKeystrokes: Boolean,
    hudScale: Float,
    fov: Float,
    onToggleFps: (Boolean) -> Unit,
    onToggleCoords: (Boolean) -> Unit,
    onToggleKeystrokes: (Boolean) -> Unit,
    onHudScaleChange: (Float) -> Unit,
    onFovChange: (Float) -> Unit,
    onToggleMod: (String) -> Unit,
    onLaunchExternalGlBridge: () -> Unit,
    hasExternalBridge: Boolean,
    onClose: () -> Unit
) {
    val c = LocalOneColors.current
    var tab by remember { mutableStateOf("Mods") }
    val tabs = listOf("Mods", "HUD", "Performance", "JARs & Runtime", "Console")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .clip(oneShape(16.dp))
                .background(c.page.copy(alpha = 0.96f))
                .border(1.dp, c.brand.copy(alpha = 0.55f), oneShape(16.dp))
        ) {
            Column(
                modifier = Modifier
                    .width(180.dp)
                    .fillMaxHeight()
                    .background(c.pageElevated)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Tune, null, tint = c.brand)
                    Text("OneConfig", fontWeight = FontWeight.Bold, color = c.fgPrimary, fontSize = 16.sp)
                }
                OneBadge("Right Shift GUI", c.brand.copy(alpha = 0.2f), c.brand)
                Spacer(Modifier.height(6.dp))
                tabs.forEach { t ->
                    val active = tab == t
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(oneShape(8.dp))
                            .background(if (active) c.brand else Color.Transparent)
                            .clickable { tab = t }
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Text(
                            t,
                            color = if (active) c.onBrandStrong else c.fgSecondary,
                            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (hasExternalBridge) {
                    OneSecondaryButton(
                        text = "3D GL Bridge",
                        icon = Icons.Rounded.OpenInNew,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onLaunchExternalGlBridge
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("$tab • ${cluster.name}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = c.fgPrimary)
                    IconButton(onClick = onClose) {
                        Icon(Icons.Rounded.Close, null, tint = c.fgPrimary)
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    when (tab) {
                        "Mods" -> {
                            items(cluster.mods, key = { it.id }) { mod ->
                                OneCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(mod.name, fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                            Text("${mod.version} • ${mod.fileName}", color = c.fgSecondary, fontSize = 11.sp)
                                        }
                                        OneToggle(checked = mod.enabled, onCheckedChange = { onToggleMod(mod.id) })
                                    }
                                }
                            }
                        }
                        "HUD" -> {
                            item {
                                OneCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("FPS & CPS Counter", color = c.fgPrimary)
                                            OneToggle(checked = showFpsHud, onCheckedChange = onToggleFps)
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Coordinates HUD", color = c.fgPrimary)
                                            OneToggle(checked = showCoordsHud, onCheckedChange = onToggleCoords)
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("Touch Keystrokes", color = c.fgPrimary)
                                            OneToggle(checked = showKeystrokes, onCheckedChange = onToggleKeystrokes)
                                        }
                                        Text("HUD Scale: ${String.format("%.2f", hudScale)}x", color = c.fgSecondary, fontSize = 12.sp)
                                        Slider(value = hudScale, onValueChange = onHudScaleChange, valueRange = 0.6f..1.5f)
                                    }
                                }
                            }
                        }
                        "Performance" -> {
                            item {
                                OneCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Text("Renderer: ${cluster.renderer.displayName}", color = c.fgPrimary, fontWeight = FontWeight.SemiBold)
                                        Text("Memory: ${cluster.memoryMb} MB | Java ${cluster.javaVersion}", color = c.fgSecondary, fontSize = 12.sp)
                                        Text("FOV: ${fov.roundToInt()}°", color = c.fgPrimary, fontSize = 13.sp)
                                        Slider(value = fov, onValueChange = onFovChange, valueRange = 60f..110f)
                                    }
                                }
                            }
                        }
                        "JARs & Runtime" -> {
                            item {
                                OneCard(modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Downloaded Client JAR", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                        Text(
                                            artifacts?.clientJar?.let { "${it.name} (${it.length() / 1024} KB)" } ?: "Not downloaded yet (check internet)",
                                            color = c.fgSecondary,
                                            fontSize = 12.sp
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text("Downloaded Mod JARs (${artifacts?.downloadedModJars?.size ?: 0})", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                        artifacts?.downloadedModJars?.forEach { jar ->
                                            Text("• ${jar.name} (${jar.length() / 1024} KB)", color = c.success, fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                        "Console" -> {
                            items(logs) { line -> OneLogLine(line) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudPill(text: String) {
    val mono = LocalOneMonoFont.current
    Box(
        modifier = Modifier
            .clip(oneShape(6.dp))
            .background(Color.Black.copy(alpha = 0.58f))
            .border(1.dp, Color.White.copy(alpha = 0.16f), oneShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, color = Color.White, fontFamily = mono, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun HudControlButton(label: String, active: Boolean = false, accent: Boolean = false, onClick: () -> Unit) {
    val c = LocalOneColors.current
    val bg = when {
        active -> c.brand
        accent -> c.brand.copy(alpha = 0.78f)
        else -> Color.Black.copy(alpha = 0.62f)
    }
    Box(
        modifier = Modifier
            .clip(oneShape(8.dp))
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.25f), oneShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TouchPadKey(label: String, onClick: () -> Unit) {
    val scale by animateFloatAsState(1f, animationSpec = OneMotion.homeSpring(), label = "key")
    Box(
        modifier = Modifier
            .size((46 * scale).dp)
            .clip(oneShape(10.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), oneShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}
