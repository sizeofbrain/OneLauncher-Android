package com.polyfrost.onelauncher.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.R
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.LoaderIconBadge
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSecondaryButton
import com.polyfrost.onelauncher.ui.components.OneSectionHeader
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.OneMotion
import com.polyfrost.onelauncher.ui.theme.oneShape

@Composable
fun HomeScreen(
    vm: LauncherViewModel,
    onOpenCluster: (Long) -> Unit,
    onOpenClusters: () -> Unit,
    onOpenBrowser: () -> Unit
) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val runningIds by vm.runningClusterIds.collectAsState()
    val active = vm.activeCluster()
    val isRunning = active.id in runningIds
    val heroElevation by animateDpAsState(
        targetValue = if (isRunning) 232.dp else 220.dp,
        animationSpec = OneMotion.homeSpring(),
        label = "hero_height"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(c.page),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(heroElevation)
                    .clip(oneShape(16.dp))
                    .border(1.dp, c.border, oneShape(16.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_caves_and_cliffs),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LoaderIconBadge(active.loader, size = 24.dp)
                            OneBadge("${active.mcVersion} • ${active.loader.displayName}", Color.Black.copy(alpha = 0.55f), c.onMedia)
                        }
                        OneBadge("${active.mods.count { it.enabled }} mods", c.brand.copy(alpha = 0.85f), c.onBrandStrong)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = active.name,
                            color = c.onMedia,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${active.renderer.displayName} • ${active.memoryMb} MB RAM • Java ${active.javaVersion}",
                            color = c.onMedia.copy(alpha = 0.78f),
                            fontSize = 12.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            OnePrimaryButton(
                                text = if (isRunning) "Stop" else "Play",
                                icon = if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                danger = isRunning,
                                modifier = Modifier.weight(1f),
                                onClick = { vm.launchCluster(active.id) }
                            )
                            OneSecondaryButton(
                                text = "Manage",
                                icon = Icons.Rounded.Settings,
                                onClick = { onOpenCluster(active.id) }
                            )
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OneSectionHeader("Recents & Instances")
                OneSecondaryButton(text = "All Instances", icon = Icons.Rounded.Layers, onClick = onOpenClusters)
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(state.clusters, key = { it.id }) { cluster ->
                    val selected = cluster.id == active.id
                    OneCard(
                        modifier = Modifier
                            .width(210.dp)
                            .then(if (selected) Modifier.border(2.dp, c.brand, oneShape(12.dp)) else Modifier),
                        onClick = { vm.selectActiveCluster(cluster.id) }
                    ) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LoaderIconBadge(cluster.loader, size = 20.dp)
                                OneBadge(cluster.mcVersion)
                            }
                            Text(
                                cluster.name,
                                color = c.fgPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "${cluster.mods.size} mods • ${cluster.playtimeMinutes / 60}h ${cluster.playtimeMinutes % 60}m",
                                color = c.fgSecondary,
                                fontSize = 12.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OnePrimaryButton(
                                    text = "Play",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        vm.selectActiveCluster(cluster.id)
                                        vm.launchCluster(cluster.id)
                                    }
                                )
                                OneSecondaryButton(
                                    text = "Open",
                                    onClick = { onOpenCluster(cluster.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            OneSectionHeader("Quick Actions")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OneCard(modifier = Modifier.weight(1f), onClick = onOpenBrowser) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Explore, null, tint = c.modrinth)
                        Text("Modrinth Browser", fontWeight = FontWeight.SemiBold, color = c.fgPrimary, fontSize = 14.sp)
                        Text("Install mods, shaders & packs", color = c.fgSecondary, fontSize = 11.sp)
                    }
                }
                OneCard(modifier = Modifier.weight(1f), onClick = { onOpenCluster(active.id) }) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Terminal, null, tint = c.brand)
                        Text("Logs & Bisect", fontWeight = FontWeight.SemiBold, color = c.fgPrimary, fontSize = 14.sp)
                        Text("Inspect console or isolate mods", color = c.fgSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
