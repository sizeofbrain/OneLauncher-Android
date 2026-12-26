package com.polyfrost.onelauncher.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.polyfrost.onelauncher.data.MinecraftAccount
import com.polyfrost.onelauncher.ui.theme.LocalOneColors
import com.polyfrost.onelauncher.ui.theme.oneShape

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountSwitcherSheet(
    accounts: List<MinecraftAccount>,
    onSelect: (String) -> Unit,
    onRemove: (String) -> Unit,
    onAddOffline: (String, Boolean) -> Unit,
    onStartMicrosoft: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = LocalOneColors.current
    var offlineName by remember { mutableStateOf("") }
    var checkMojang by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = c.pageElevated,
        contentColor = c.fgPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Accounts", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = c.fgPrimary)

            accounts.forEach { acc ->
                OneCard(
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSelect(acc.id) }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(if (acc.skinModel == "slim") R.drawable.ic_alex else R.drawable.ic_steve),
                            contentDescription = null,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(oneShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(acc.username, color = c.fgPrimary, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (acc.isMicrosoft) "Microsoft Account" else "Offline Account",
                                color = c.fgSecondary,
                                fontSize = 12.sp
                            )
                        }
                        if (acc.active) {
                            Icon(Icons.Rounded.Check, null, tint = c.brand)
                        }
                        if (accounts.size > 1) {
                            IconButton(onClick = { onRemove(acc.id) }) {
                                Icon(Icons.Rounded.Delete, null, tint = c.danger)
                            }
                        }
                    }
                }
            }

            OnePrimaryButton(
                text = "Sign in with Microsoft",
                icon = Icons.Rounded.Login,
                modifier = Modifier.fillMaxWidth(),
                onClick = onStartMicrosoft
            )

            OneSectionHeader("Add Offline Account")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = offlineName,
                    onValueChange = { offlineName = it },
                    label = { Text("Username") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OneSecondaryButton(
                    text = "Add",
                    icon = Icons.Rounded.Add,
                    onClick = {
                        onAddOffline(offlineName, checkMojang)
                        offlineName = ""
                    }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Check Mojang UUID", color = c.fgSecondary, fontSize = 12.sp)
                OneToggle(checked = checkMojang, onCheckedChange = { checkMojang = it })
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
