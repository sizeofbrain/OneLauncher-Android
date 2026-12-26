package com.polyfrost.onelauncher.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.data.ModLoader
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.CreateInstanceDialog
import com.polyfrost.onelauncher.ui.components.LoaderIconBadge
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSecondaryButton
import com.polyfrost.onelauncher.ui.theme.LocalOneColors

@Composable
fun ClustersScreen(
    vm: LauncherViewModel,
    onOpenCluster: (Long) -> Unit
) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val runningIds by vm.runningClusterIds.collectAsState()
    val mcVersions by vm.mcVersions.collectAsState()

    var query by remember { mutableStateOf("") }
    var filterLoader by remember { mutableStateOf<ModLoader?>(null) }
    var showCreate by remember { mutableStateOf(false) }

    val filtered = state.clusters.filter { cluster ->
        (query.isBlank() || cluster.name.contains(query, true) || cluster.mcVersion.contains(query, true)) &&
            (filterLoader == null || cluster.loader == filterLoader)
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
                    Text("Instances", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
                    Text("${state.clusters.size} configured clusters", color = c.fgSecondary, fontSize = 12.sp)
                }
                OnePrimaryButton(text = "New Instance", icon = Icons.Rounded.Add, onClick = { showCreate = true })
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search instances or versions...") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filterLoader == null,
                        onClick = { filterLoader = null },
                        label = { Text("All") }
                    )
                }
                items(ModLoader.entries) { loader ->
                    FilterChip(
                        selected = filterLoader == loader,
                        onClick = { filterLoader = if (filterLoader == loader) null else loader },
                        label = { Text(loader.displayName) }
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { cluster ->
            val running = cluster.id in runningIds
            OneCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenCluster(cluster.id) }) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            LoaderIconBadge(cluster.loader, size = 28.dp)
                            Column {
                                Text(cluster.name, fontWeight = FontWeight.SemiBold, color = c.fgPrimary, fontSize = 16.sp)
                                Text(
                                    "${cluster.mcVersion} • ${cluster.loader.displayName} • ${cluster.renderer.name.replace("_", " ")}",
                                    color = c.fgSecondary,
                                    fontSize = 12.sp
                                )
                            }
                        }
                        OneBadge("${cluster.mods.count { it.enabled }} mods")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OnePrimaryButton(
                            text = if (running) "Stop" else "Launch",
                            icon = if (running) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                            danger = running,
                            modifier = Modifier.weight(1f),
                            onClick = { vm.launchCluster(cluster.id) }
                        )
                        OneSecondaryButton(text = "Open", onClick = { onOpenCluster(cluster.id) })
                        IconButton(onClick = { vm.duplicateCluster(cluster.id) }) {
                            Icon(Icons.Rounded.ContentCopy, null, tint = c.fgSecondary)
                        }
                        IconButton(onClick = { vm.deleteCluster(cluster.id) }) {
                            Icon(Icons.Rounded.Delete, null, tint = c.danger)
                        }
                    }
                }
            }
        }
    }

    if (showCreate) {
        CreateInstanceDialog(
            versions = mcVersions,
            defaultMemoryMb = state.settings.defaultMemoryMb,
            defaultRenderer = state.settings.defaultRenderer,
            onCreate = { name, ver, loader, mem, renderer ->
                vm.createCluster(name, ver, loader, mem, renderer)
            },
            onDismiss = { showCreate = false }
        )
    }
}
