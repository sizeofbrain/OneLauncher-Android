package com.polyfrost.onelauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.polyfrost.onelauncher.data.ModrinthHit
import com.polyfrost.onelauncher.data.PackageType
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.oneShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(vm: LauncherViewModel) {
    val c = LocalOneColors.current
    val hits by vm.browserHits.collectAsState()
    val loading by vm.browserLoading.collectAsState()
    val versions by vm.selectedPackageVersions.collectAsState()
    val activeCluster = vm.activeCluster()

    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(PackageType.MOD) }
    var selectedSort by remember { mutableStateOf("relevance") }
    var filterByCluster by remember { mutableStateOf(true) }
    var selectedHit by remember { mutableStateOf<ModrinthHit?>(null) }

    fun triggerSearch() {
        vm.searchBrowser(
            query = query,
            packageType = selectedType,
            cluster = if (filterByCluster) activeCluster else null,
            sortIndex = selectedSort
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(c.page),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Content Browser", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                    Text("Target: ${activeCluster.name} (${activeCluster.mcVersion})", color = c.fgSecondary, fontSize = 12.sp)
                }
                OneBadge("Modrinth", c.modrinth.copy(alpha = 0.2f), c.modrinth)
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search mods, shaders, packs...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OnePrimaryButton(text = "Search", onClick = { triggerSearch() })
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(PackageType.entries) { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = {
                            selectedType = type
                            triggerSearch()
                        },
                        label = { Text(type.label, fontSize = 12.sp) }
                    )
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(
                        selected = filterByCluster,
                        onClick = {
                            filterByCluster = !filterByCluster
                            triggerSearch()
                        },
                        label = { Text("Match ${activeCluster.mcVersion}", fontSize = 11.sp) }
                    )
                }
                val sorts = listOf("relevance" to "Relevance", "downloads" to "Downloads", "follows" to "Popular", "newest" to "Newest")
                items(sorts) { (key, label) ->
                    FilterChip(
                        selected = selectedSort == key,
                        onClick = {
                            selectedSort = key
                            triggerSearch()
                        },
                        label = { Text(label, fontSize = 11.sp) }
                    )
                }
            }
        }

        if (loading) {
            item {
                Row(modifier = Modifier.fillMaxWidth().padding(24.dp), horizontalArrangement = Arrangement.Center) {
                    CircularProgressIndicator(color = c.brand)
                }
            }
        }

        items(hits, key = { it.projectId }) { hit ->
            OneCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    selectedHit = hit
                    vm.loadPackageVersions(hit.projectId, activeCluster)
                }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = hit.iconUrl,
                        contentDescription = hit.title,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(oneShape(10.dp))
                            .background(c.component)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(hit.title, fontWeight = FontWeight.SemiBold, color = c.fgPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(hit.description, color = c.fgSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            OneBadge("${formatDownloads(hit.downloads)} dl")
                            Text("by ${hit.author}", color = c.fgSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }

    selectedHit?.let { hit ->
        ModalBottomSheet(
            onDismissRequest = { selectedHit = null },
            containerColor = c.pageElevated,
            contentColor = c.fgPrimary
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(hit.title, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                Text("by ${hit.author} • ${formatDownloads(hit.downloads)} downloads", color = c.fgSecondary, fontSize = 12.sp)
                Text(hit.description, color = c.fgPrimary, fontSize = 13.sp)
                Text("Install to ${activeCluster.name}:", fontWeight = FontWeight.SemiBold, color = c.fgPrimary, fontSize = 14.sp)

                if (versions.isEmpty()) {
                    CircularProgressIndicator(color = c.brand, modifier = Modifier.size(28.dp))
                } else {
                    versions.take(5).forEach { ver ->
                        OneCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ver.versionNumber, fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                                    Text(
                                        "${ver.gameVersions.take(3).joinToString()} • ${ver.sizeBytes / 1024} KB",
                                        color = c.fgSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                                OnePrimaryButton(
                                    text = "Install",
                                    icon = Icons.Rounded.Download,
                                    onClick = {
                                        vm.installModrinthPackage(activeCluster.id, hit, ver, selectedType)
                                        selectedHit = null
                                    }
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

private fun formatDownloads(count: Long): String = when {
    count >= 1_000_000L -> String.format("%.1fM", count / 1_000_000.0)
    count >= 1_000L -> String.format("%.1fK", count / 1_000.0)
    else -> count.toString()
}
