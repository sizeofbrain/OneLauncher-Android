package com.polyfrost.onelauncher.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.data.AndroidRenderer
import com.polyfrost.onelauncher.data.ModLoader
import com.polyfrost.onelauncher.ui.theme.LocalOneColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreateInstanceDialog(
    versions: List<String>,
    defaultMemoryMb: Int,
    defaultRenderer: AndroidRenderer,
    onCreate: (String, String, ModLoader, Int, AndroidRenderer) -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalOneColors.current
    var name by remember { mutableStateOf("") }
    var selectedVersion by remember { mutableStateOf(versions.firstOrNull() ?: "1.21.11") }
    var selectedLoader by remember { mutableStateOf(ModLoader.FABRIC) }
    var memorySlider by remember { mutableFloatStateOf(defaultMemoryMb.toFloat()) }
    var selectedRenderer by remember { mutableStateOf(defaultRenderer) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.pageElevated,
        titleContentColor = c.fgPrimary,
        textContentColor = c.fgPrimary,
        title = { Text("Create Instance", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Instance Name") },
                    placeholder = { Text("OneClient $selectedVersion") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Minecraft Version", fontSize = 12.sp, color = c.fgSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    versions.take(10).forEach { ver ->
                        FilterChip(
                            selected = selectedVersion == ver,
                            onClick = { selectedVersion = ver },
                            label = { Text(ver, fontSize = 12.sp) }
                        )
                    }
                }

                Text("Mod Loader", fontSize = 12.sp, color = c.fgSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ModLoader.entries.forEach { loader ->
                        FilterChip(
                            selected = selectedLoader == loader,
                            onClick = { selectedLoader = loader },
                            label = { Text(loader.displayName, fontSize = 12.sp) }
                        )
                    }
                }

                Text("Android GPU Renderer", fontSize = 12.sp, color = c.fgSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AndroidRenderer.entries.forEach { r ->
                        FilterChip(
                            selected = selectedRenderer == r,
                            onClick = { selectedRenderer = r },
                            label = { Text(r.name.replace("_", " "), fontSize = 11.sp) }
                        )
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Memory Allocation", fontSize = 12.sp, color = c.fgSecondary)
                    Text("${memorySlider.toInt()} MB", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = c.fgPrimary)
                }
                Slider(
                    value = memorySlider,
                    onValueChange = { memorySlider = it },
                    valueRange = 1024f..8192f,
                    steps = 13
                )
            }
        },
        confirmButton = {
            OnePrimaryButton(
                text = "Create",
                onClick = {
                    onCreate(name, selectedVersion, selectedLoader, memorySlider.toInt(), selectedRenderer)
                    onDismiss()
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = c.fgSecondary)
            }
        }
    )
}
