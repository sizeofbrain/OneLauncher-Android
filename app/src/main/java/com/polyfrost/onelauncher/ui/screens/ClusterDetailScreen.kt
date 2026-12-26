package com.polyfrost.onelauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.data.AndroidRenderer
import com.polyfrost.onelauncher.data.InstalledPackage
import com.polyfrost.onelauncher.data.PackageType
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.LoaderIconBadge
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OneLogLine
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSecondaryButton
import com.polyfrost.onelauncher.ui.components.OneSectionHeader
import com.polyfrost.onelauncher.ui.components.OneToggle
import com.polyfrost.onelauncher.ui.theme.LocalOneColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ClusterDetailScreen(
    vm: LauncherViewModel,
    clusterId: Long,
    onBack: () -> Unit,
    onOpenBrowser: () -> Unit
) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val runningIds by vm.runningClusterIds.collectAsState()
    val processLogs by vm.processLogs.collectAsState()
    val bisect by vm.bisect.collectAsState()
    val uriHandler = LocalUriHandler.current

    val cluster = state.clusters.find { it.id == clusterId }
    if (cluster == null) {
        Column(Modifier.fillMaxSize().background(c.page).padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Instance not found", color = c.fgSecondary)
            OneSecondaryButton(text = "Back", onClick = onBack)
        }
        return
    }

    val tabs = listOf("Overview", "Mods", "Shaders", "Textures", "Worlds", "Data Packs", "Litematica", "Screenshots", "Logs", "Console", "Settings")
    var selectedTab by remember { mutableStateOf("Overview") }
    var uploadedLogUrl by remember { mutableStateOf<String?>(null) }
    val isRunning = cluster.id in runningIds

    Column(modifier = Modifier.fillMaxSize().background(c.page)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(c.pageElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = c.fgPrimary)
                }
                LoaderIconBadge(cluster.loader, size = 24.dp)
                Column {
                    Text(cluster.name, fontWeight = FontWeight.Bold, color = c.fgPrimary, fontSize = 16.sp)
                    Text("${cluster.mcVersion} • ${cluster.loader.displayName}", color = c.fgSecondary, fontSize = 12.sp)
                }
            }
            OnePrimaryButton(
                text = if (isRunning) "Stop" else "Play",
                icon = if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                danger = isRunning,
                onClick = { vm.launchCluster(cluster.id) }
            )
        }

        LazyRow(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(tabs) { tab ->
                FilterChip(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    label = { Text(tab, fontSize = 12.sp) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                "Overview" -> {
                    item {
                        OneCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Instance Summary", fontWeight = FontWeight.Bold, color = c.fgPrimary)
                                Text("Minecraft: ${cluster.mcVersion} (${cluster.loader.displayName} ${cluster.loaderVersion})", color = c.fgSecondary, fontSize = 13.sp)
                                Text("Renderer: ${cluster.renderer.displayName}", color = c.fgSecondary, fontSize = 13.sp)
                                Text("Memory: ${cluster.memoryMb} MB | Java ${cluster.javaVersion}", color = c.fgSecondary, fontSize = 13.sp)
                                Text("Playtime: ${cluster.playtimeMinutes / 60}h ${cluster.playtimeMinutes % 60}m", color = c.fgSecondary, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OnePrimaryButton(text = "Add Content", icon = Icons.Rounded.Add, onClick = onOpenBrowser)
                                    OneSecondaryButton(text = "Find Problem Mod", icon = Icons.Rounded.BugReport, onClick = {
                                        selectedTab = "Mods"
                                        vm.startBisect(cluster.id)
                                    })
                                }
                            }
                        }
                    }
                }
                "Mods" -> {
                    if (bisect.active && bisect.clusterId == cluster.id) {
                        item {
                            OneCard(modifier = Modifier.fillMaxWidth(), elevated = true) {
                                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Mod Bisect • Step ${bisect.step}", fontWeight = FontWeight.Bold, color = c.brand)
                                    Text("Testing ${bisect.activeBatchIds.size} of ${bisect.remainingModIds.size} mods. Launch and report whether the issue still happens:", color = c.fgSecondary, fontSize = 12.sp)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OnePrimaryButton(text = "Still Happens", danger = true, onClick = { vm.answerBisect(true) })
                                        OneSecondaryButton(text = "Fixed", onClick = { vm.answerBisect(false) })
                                        OneSecondaryButton(text = "Cancel", onClick = { vm.cancelBisect() })
                                    }
                                }
                            }
                        }
                    } else if (bisect.culpritModName != null && bisect.clusterId == cluster.id) {
                        item {
                            OneCard(modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Isolated culprit: ${bisect.culpritModName}", color = c.danger, fontWeight = FontWeight.Bold)
                                    OneSecondaryButton(text = "Reset", onClick = { vm.cancelBisect() })
                                }
                            }
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("${cluster.mods.size} Mods", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OneSecondaryButton(text = "Bisect", icon = Icons.Rounded.BugReport, onClick = { vm.startBisect(cluster.id) })
                                OnePrimaryButton(text = "Browse", icon = Icons.Rounded.Add, onClick = onOpenBrowser)
                            }
                        }
                    }
                    items(cluster.mods, key = { it.id }) { mod ->
                        PackageItemCard(
                            pkg = mod,
                            onToggle = { vm.togglePackageEnabled(cluster.id, PackageType.MOD, mod.id) },
                            onDelete = { vm.removePackage(cluster.id, PackageType.MOD, mod.id) }
                        )
                    }
                }
                "Shaders" -> {
                    item { OnePrimaryButton(text = "Browse Shaders", icon = Icons.Rounded.Add, onClick = onOpenBrowser) }
                    items(cluster.shaders, key = { it.id }) { pkg ->
                        PackageItemCard(
                            pkg = pkg,
                            onToggle = { vm.togglePackageEnabled(cluster.id, PackageType.SHADER, pkg.id) },
                            onDelete = { vm.removePackage(cluster.id, PackageType.SHADER, pkg.id) }
                        )
                    }
                }
                "Textures" -> {
                    item { OnePrimaryButton(text = "Browse Resource Packs", icon = Icons.Rounded.Add, onClick = onOpenBrowser) }
                    items(cluster.resourcePacks, key = { it.id }) { pkg ->
                        PackageItemCard(
                            pkg = pkg,
                            onToggle = { vm.togglePackageEnabled(cluster.id, PackageType.RESOURCE_PACK, pkg.id) },
                            onDelete = { vm.removePackage(cluster.id, PackageType.RESOURCE_PACK, pkg.id) }
                        )
                    }
                }
                "Data Packs" -> {
                    item { OnePrimaryButton(text = "Browse Data Packs", icon = Icons.Rounded.Add, onClick = onOpenBrowser) }
                    items(cluster.dataPacks, key = { it.id }) { pkg ->
                        PackageItemCard(
                            pkg = pkg,
                            onToggle = { vm.togglePackageEnabled(cluster.id, PackageType.DATA_PACK, pkg.id) },
                            onDelete = { vm.removePackage(cluster.id, PackageType.DATA_PACK, pkg.id) }
                        )
                    }
                }
                "Worlds" -> {
                    items(cluster.worlds) { world ->
                        OneCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(world, fontWeight = FontWeight.Medium, color = c.fgPrimary)
                                OneBadge("World")
                            }
                        }
                    }
                }
                "Litematica" -> {
                    items(cluster.schematics) { schem ->
                        OneCard(modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(schem, fontWeight = FontWeight.Medium, color = c.fgPrimary)
                                OneBadge(".litematic")
                            }
                        }
                    }
                }
                "Screenshots" -> {
                    item {
                        OneCard(modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Screenshots Directory", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                Text("${vm.storage.instanceDir(cluster.id).absolutePath}/screenshots", color = c.fgSecondary, fontSize = 12.sp)
                            }
                        }
                    }
                }
                "Logs" -> {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("latest.log", fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                            OnePrimaryButton(
                                text = "Upload to mclo.gs",
                                icon = Icons.Rounded.CloudUpload,
                                onClick = { vm.uploadLatestLog(cluster.id) { uploadedLogUrl = it } }
                            )
                        }
                    }
                    uploadedLogUrl?.let { url ->
                        item {
                            OneCard(modifier = Modifier.fillMaxWidth(), onClick = { uriHandler.openUri(url) }) {
                                Text("mclo.gs link: $url", color = c.brand, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                            }
                        }
                    }
                    val lines = vm.storage.readLatestLog(cluster.id).lines()
                    items(lines) { line ->
                        OneLogLine(line)
                    }
                }
                "Console" -> {
                    val liveLines = processLogs[cluster.id].orEmpty()
                    if (liveLines.isEmpty()) {
                        item { Text("Launch the instance to stream live Android JVM & runtime output here.", color = c.fgSecondary, fontSize = 13.sp) }
                    } else {
                        items(liveLines) { line -> OneLogLine(line) }
                    }
                }
                "Settings" -> {
                    item {
                        OneSectionHeader("Memory Allocation (${cluster.memoryMb} MB)")
                        Slider(
                            value = cluster.memoryMb.toFloat(),
                            onValueChange = { v -> vm.updateCluster(cluster.id) { it.copy(memoryMb = v.toInt()) } },
                            valueRange = 1024f..8192f,
                            steps = 13
                        )
                        OneSectionHeader("Android GPU Renderer")
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AndroidRenderer.entries.forEach { r ->
                                FilterChip(
                                    selected = cluster.renderer == r,
                                    onClick = { vm.updateCluster(cluster.id) { it.copy(renderer = r) } },
                                    label = { Text(r.displayName, fontSize = 12.sp) }
                                )
                            }
                        }
                        OneSectionHeader("JVM Arguments")
                        OutlinedTextField(
                            value = cluster.jvmArgs,
                            onValueChange = { args -> vm.updateCluster(cluster.id) { it.copy(jvmArgs = args) } },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PackageItemCard(
    pkg: InstalledPackage,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val c = LocalOneColors.current
    OneCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(pkg.name, fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                    if (pkg.bundled) OneBadge("Bundle", c.brand.copy(alpha = 0.2f), c.brand)
                }
                Text("${pkg.version} • ${pkg.provider} • ${pkg.fileName}", color = c.fgSecondary, fontSize = 11.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                OneToggle(checked = pkg.enabled, onCheckedChange = { onToggle() })
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.Delete, null, tint = c.danger)
                }
            }
        }
    }
}
