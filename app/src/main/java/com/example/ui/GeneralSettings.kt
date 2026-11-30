package com.example.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.BrowserViewModel

/** General browser settings: user agent, restore tabs, save history. */
@Composable
fun GeneralSettingsSection(
    viewModel: BrowserViewModel,
    cardBg: Color,
    textPrimary: Color,
    textSecondary: Color
) {
    val restoreTabs by viewModel.restoreTabs.collectAsState()
    val saveHistory by viewModel.saveHistory.collectAsState()
    val userAgent by viewModel.userAgentMode.collectAsState()
    var showUaPicker by remember { mutableStateOf(false) }

    Text(
        "GENERAL",
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        color = textSecondary,
        modifier = Modifier.padding(start = 8.dp)
    )

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showUaPicker = true }
                    .padding(16.dp)
                    .testTag("user_agent_setting_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Computer,
                        contentDescription = null,
                        tint = Color(0xFF007AFF),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("User agent", color = textPrimary, fontWeight = FontWeight.Medium)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(userAgent, color = textSecondary, fontSize = 15.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Filled.KeyboardArrowRight, contentDescription = null, tint = textSecondary)
                }
            }

            HorizontalDivider(
                color = textSecondary.copy(alpha = 0.2f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            SettingSwitchRow(
                icon = Icons.Filled.Tab,
                title = "Restore tabs",
                subtitle = "Reopen your tabs when Surfora starts.",
                checked = restoreTabs,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                tag = "restore_tabs_switch",
                onChange = { viewModel.setRestoreTabs(it) }
            )

            HorizontalDivider(
                color = textSecondary.copy(alpha = 0.2f),
                thickness = 0.5.dp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            SettingSwitchRow(
                icon = Icons.Filled.History,
                title = "Save history",
                subtitle = "Keep a local record of the pages you visit.",
                checked = saveHistory,
                textPrimary = textPrimary,
                textSecondary = textSecondary,
                tag = "save_history_switch",
                onChange = { viewModel.setSaveHistory(it) }
            )
        }
    }

    if (showUaPicker) {
        AlertDialog(
            onDismissRequest = { showUaPicker = false },
            title = { Text("User agent") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("Mobile", "Desktop").forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.setUserAgentMode(mode)
                                    showUaPicker = false
                                }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(mode, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = textPrimary)
                            if (userAgent == mode) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = Color(0xFF007AFF))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showUaPicker = false }) {
                    Text("Cancel", color = Color(0xFF007AFF))
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    textPrimary: Color,
    textSecondary: Color,
    tag: String,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF007AFF),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, color = textPrimary, fontWeight = FontWeight.Medium)
                Text(subtitle, color = textSecondary, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFF007AFF)
            ),
            modifier = Modifier.testTag(tag)
        )
    }
}
