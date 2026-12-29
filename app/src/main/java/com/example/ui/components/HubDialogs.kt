package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AccountProfileEntity
import com.example.data.local.TgMonitorEntity
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun ProfileEditorDialog(
    initial: AccountProfileEntity?,
    onDismiss: () -> Unit,
    onSave: (AccountProfileEntity) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var tag by remember(initial) { mutableStateOf(initial?.accountTag.orEmpty()) }
    var baseUrl by remember(initial) { mutableStateOf(initial?.baseUrl.orEmpty()) }
    var homePath by remember(initial) { mutableStateOf(initial?.homePath ?: "/") }
    var loginPath by remember(initial) { mutableStateOf(initial?.loginPath ?: "/#/login") }
    var giftPath by remember(initial) { mutableStateOf(initial?.giftPath ?: "/#/main/RedeemGift") }
    var accountPath by remember(initial) { mutableStateOf(initial?.accountPath ?: "/#/main") }
    var gamePath by remember(initial) { mutableStateOf(initial?.gamePath ?: "/#/home/AllLotteryGames/WinGo?id=1") }
    var accentIndex by remember(initial) { mutableIntStateOf(initial?.accentIndex ?: 0) }
    var showRoutes by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "Add Session Profile" else "Edit ${initial.name}",
                style = MaterialTheme.typography.titleLarge
            )
        },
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
                    label = { Text("Profile Name (e.g., Jalwa)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_profile_name")
                )
                OutlinedTextField(
                    value = tag,
                    onValueChange = { tag = it },
                    label = { Text("Account Tag / ID Note") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = baseUrl,
                    onValueChange = { baseUrl = it },
                    label = { Text("Base URL (https://...)") },
                    placeholder = { Text("https://example.com") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_profile_url")
                )

                Text(
                    text = "Accent Color",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (i in 0..4) {
                        val color = profileAccentColor(i)
                        val selected = accentIndex == i
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color.copy(alpha = if (selected) 1f else 0.55f))
                                .then(
                                    if (selected) Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                    else Modifier
                                )
                                .clickable { accentIndex = i }
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showRoutes = !showRoutes }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Custom Route Paths",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = if (showRoutes) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                if (showRoutes) {
                    OutlinedTextField(
                        value = homePath,
                        onValueChange = { homePath = it },
                        label = { Text("Home Path") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = loginPath,
                        onValueChange = { loginPath = it },
                        label = { Text("Login Path") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = giftPath,
                        onValueChange = { giftPath = it },
                        label = { Text("Gift Page Path") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = accountPath,
                        onValueChange = { accountPath = it },
                        label = { Text("Account Path") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = gamePath,
                        onValueChange = { gamePath = it },
                        label = { Text("Wingo / Game Path") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (initial ?: AccountProfileEntity(name = name)).copy(
                        name = name,
                        accountTag = tag,
                        baseUrl = baseUrl,
                        homePath = homePath,
                        loginPath = loginPath,
                        giftPath = giftPath,
                        accountPath = accountPath,
                        gamePath = gamePath,
                        accentIndex = accentIndex
                    )
                    onSave(entity)
                },
                modifier = Modifier.testTag("dialog_profile_save")
            ) {
                Text("Save")
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AmountEditorDialog(
    currentAmount: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var value by remember(currentAmount) { mutableStateOf(currentAmount) }
    val presets = listOf("5.00", "10.00", "15.00", "25.00", "50.00", "100.00")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Reference Amount", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    label = { Text("Amount (e.g., 15.00)") },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_amount_input")
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        val selected = value == preset
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.tertiaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.clickable { value = preset }
                        ) {
                            Text(
                                text = preset,
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) MaterialTheme.colorScheme.tertiary
                                else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        confirmButton = {
            Button(
                onClick = { onSave(value) },
                modifier = Modifier.testTag("dialog_amount_save")
            ) { Text("Apply") }
        }
    )
}

@Composable
fun TgApiConfigDialog(
    initialApiId: String,
    initialChannel: String,
    initialEnabled: Boolean,
    onDismiss: () -> Unit,
    onSave: (apiId: String, channel: String, enabled: Boolean) -> Unit
) {
    var apiId by remember(initialApiId) { mutableStateOf(initialApiId) }
    var channel by remember(initialChannel) { mutableStateOf(initialChannel) }
    var enabled by remember(initialEnabled) { mutableStateOf(initialEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Official TG API Setup", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Store your Telegram API ID and default channel handle locally on this device. No secrets leave your phone.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = apiId,
                    onValueChange = { apiId = it },
                    label = { Text("Telegram API ID") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = channel,
                    onValueChange = { channel = it },
                    label = { Text("Default Channel (@handle)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Mark API Profile Active",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Switch(checked = enabled, onCheckedChange = { enabled = it })
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(onClick = { onSave(apiId, channel, enabled) }) { Text("Save") }
        }
    )
}

@Composable
fun MonitorEditorDialog(
    initial: TgMonitorEntity?,
    onDismiss: () -> Unit,
    onSave: (TgMonitorEntity) -> Unit
) {
    var label by remember(initial) { mutableStateOf(initial?.label.orEmpty()) }
    var handle by remember(initial) { mutableStateOf(initial?.channelHandle.orEmpty()) }
    var gameTag by remember(initial) { mutableStateOf(initial?.gameTag ?: "Jalwa") }
    var note by remember(initial) { mutableStateOf(initial?.note.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = if (initial == null) "Add TG Monitor" else "Edit TG Monitor",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text("Monitor Label") },
                    placeholder = { Text("e.g., Official Drop Feed") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_monitor_label")
                )
                OutlinedTextField(
                    value = handle,
                    onValueChange = { handle = it },
                    label = { Text("Channel @handle or https://t.me/...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dialog_monitor_handle")
                )
                OutlinedTextField(
                    value = gameTag,
                    onValueChange = { gameTag = it },
                    label = { Text("Game Tag (Jalwa, Peldo, Wingo...)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    maxLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        confirmButton = {
            Button(
                onClick = {
                    val entity = (initial ?: TgMonitorEntity(label = label, channelHandle = handle, gameTag = gameTag)).copy(
                        label = label,
                        channelHandle = handle,
                        gameTag = gameTag,
                        note = note
                    )
                    onSave(entity)
                },
                modifier = Modifier.testTag("dialog_monitor_save")
            ) { Text("Save") }
        }
    )
}
