package com.polyfrost.onelauncher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.data.ClusterInstance
import com.polyfrost.onelauncher.data.DownloadTaskItem
import com.polyfrost.onelauncher.ui.theme.LocalOneColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlCenterSheet(
    downloads: List<DownloadTaskItem>,
    runningClusters: List<ClusterInstance>,
    onStopCluster: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalOneColors.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.pageElevated,
        contentColor = c.fgPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Control Center", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)

            OneSectionHeader("Running Instances (${runningClusters.size})")
            if (runningClusters.isEmpty()) {
                Text("No active game processes", color = c.fgSecondary, fontSize = 13.sp)
            } else {
                runningClusters.forEach { cluster ->
                    OneCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = c.success)
                                Column {
                                    Text(cluster.name, color = c.fgPrimary, fontWeight = FontWeight.SemiBold)
                                    Text("${cluster.mcVersion} • ${cluster.renderer.displayName}", color = c.fgSecondary, fontSize = 12.sp)
                                }
                            }
                            OnePrimaryButton(text = "Stop", icon = Icons.Rounded.Stop, danger = true, onClick = { onStopCluster(cluster.id) })
                        }
                    }
                }
            }

            OneSectionHeader("Downloads & Tasks (${downloads.size})")
            if (downloads.isEmpty()) {
                Text("No recent downloads", color = c.fgSecondary, fontSize = 13.sp)
            } else {
                downloads.take(6).forEach { task ->
                    OneCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        if (task.active) Icons.Rounded.Download else Icons.Rounded.CheckCircle,
                                        null,
                                        tint = if (task.active) c.brand else c.success
                                    )
                                    Text(task.title, color = c.fgPrimary, fontWeight = FontWeight.Medium)
                                }
                                Text(task.status, color = c.fgSecondary, fontSize = 12.sp)
                            }
                            LinearProgressIndicator(
                                progress = { task.progress },
                                modifier = Modifier.fillMaxWidth(),
                                color = c.brand,
                                trackColor = c.component
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
