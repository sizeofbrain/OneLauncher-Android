package com.polyfrost.onelauncher.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OneSectionHeader
import com.polyfrost.onelauncher.ui.theme.LocalOneColors

@Composable
fun StatsScreen(vm: LauncherViewModel) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val totalMinutes = state.clusters.sumOf { it.playtimeMinutes }
    val totalMods = state.clusters.sumOf { it.mods.size }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(c.page),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Analytics & Playtime", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
            Text("Session history, servers, and instance activity", color = c.fgSecondary, fontSize = 12.sp)
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatTile("Total Playtime", "${totalMinutes / 60}h ${totalMinutes % 60}m", Modifier.weight(1f))
                StatTile("Instances", state.clusters.size.toString(), Modifier.weight(1f))
                StatTile("Installed Mods", totalMods.toString(), Modifier.weight(1f))
            }
        }

        item {
            OneSectionHeader("Playtime by Instance")
            OneCard(modifier = Modifier.fillMaxWidth()) {
                val maxMin = (state.clusters.maxOfOrNull { it.playtimeMinutes } ?: 1L).coerceAtLeast(1L)
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                        val barCount = state.clusters.size.coerceAtLeast(1)
                        val gap = 24f
                        val barWidth = (size.width - gap * (barCount - 1)) / barCount
                        state.clusters.forEachIndexed { index, cluster ->
                            val ratio = cluster.playtimeMinutes.toFloat() / maxMin.toFloat()
                            val barHeight = (size.height * ratio).coerceAtLeast(12f)
                            drawRoundRect(
                                color = c.brand,
                                topLeft = Offset(index * (barWidth + gap), size.height - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(12f * c.radiusScale, 12f * c.radiusScale)
                            )
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        state.clusters.forEach { cluster ->
                            Text(cluster.mcVersion, color = c.fgSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        item { OneSectionHeader("Recent Sessions") }
        items(state.sessions) { session ->
            OneCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(session.clusterName, fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                        Text(session.serverAddress ?: "Singleplayer", color = c.fgSecondary, fontSize = 12.sp)
                    }
                    OneBadge("${session.durationMinutes} min")
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    val c = LocalOneColors.current
    OneCard(modifier = modifier) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = c.fgSecondary, fontSize = 11.sp)
            Text(value, color = c.fgPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}
