package com.polyfrost.onelauncher.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.polyfrost.onelauncher.R
import com.polyfrost.onelauncher.state.LauncherViewModel
import com.polyfrost.onelauncher.ui.components.OneBadge
import com.polyfrost.onelauncher.ui.components.OneCard
import com.polyfrost.onelauncher.ui.components.OnePrimaryButton
import com.polyfrost.onelauncher.ui.components.OneSectionHeader
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.oneShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WardrobeScreen(vm: LauncherViewModel) {
    val c = LocalOneColors.current
    val state by vm.state.collectAsState()
    val account = state.accounts.find { it.active } ?: state.accounts.firstOrNull()

    var skinModel by remember(account) { mutableStateOf(account?.skinModel ?: "classic") }
    var selectedCape by remember(account) { mutableStateOf(account?.capeName ?: "Polyfrost Cape") }
    val capes = listOf("None", "Polyfrost Cape", "OneClient Founder", "Migrator", "Vanilla", "Cherry Blossom")

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(c.page),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Wardrobe & Cosmetics", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)
            Text("Customize your skin model and PolyPlus cosmetics", color = c.fgSecondary, fontSize = 12.sp)
        }

        item {
            OneCard(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(c.pageElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Image(
                            painter = painterResource(if (skinModel == "slim") R.drawable.ic_alex else R.drawable.ic_steve),
                            contentDescription = "Player Preview",
                            modifier = Modifier
                                .size(110.dp)
                                .clip(oneShape(16.dp))
                                .border(2.dp, c.brand, oneShape(16.dp))
                        )
                        Text(account?.username ?: "OnePlayer", fontWeight = FontWeight.Bold, color = c.fgPrimary, fontSize = 16.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OneBadge(if (skinModel == "slim") "Slim (Alex)" else "Classic (Steve)")
                            OneBadge(selectedCape, c.brand.copy(alpha = 0.2f), c.brand)
                        }
                    }
                }
            }
        }

        item {
            OneSectionHeader("Skin Model")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = skinModel == "classic",
                    onClick = { skinModel = "classic" },
                    label = { Text("Classic (Steve)") }
                )
                FilterChip(
                    selected = skinModel == "slim",
                    onClick = { skinModel = "slim" },
                    label = { Text("Slim (Alex)") }
                )
            }
        }

        item {
            OneSectionHeader("Capes & PolyPlus")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                capes.forEach { cape ->
                    FilterChip(
                        selected = selectedCape == cape,
                        onClick = { selectedCape = cape },
                        label = { Text(cape) }
                    )
                }
            }
        }

        item {
            OnePrimaryButton(
                text = "Apply Wardrobe Changes",
                modifier = Modifier.fillMaxWidth(),
                onClick = { vm.updateActiveAccountSkin(skinModel, selectedCape) }
            )
        }
    }
}
