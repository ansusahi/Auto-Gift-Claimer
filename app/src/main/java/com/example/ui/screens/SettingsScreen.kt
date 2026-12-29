package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Animation
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DocumentScanner
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.LibraryAddCheck
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.ViewStream
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.preferences.AppPreferences
import com.example.ui.HubUiState
import com.example.ui.HubViewModel
import com.example.ui.components.SectionHeader
import com.example.ui.components.SettingToggleRow
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun SettingsScreen(
    state: HubUiState,
    viewModel: HubViewModel,
    modifier: Modifier = Modifier
) {
    val s = state.settings

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "settings_header") {
            Column {
                Text(
                    text = "Control Deck Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "All toggles persist locally across app restarts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Automation & Code Parsing
        item(key = "group_automation") {
            SectionHeader(title = "Automation & Code Tools")
            Spacer(modifier = Modifier.height(4.dp))
            SettingsGroupCard {
                SettingToggleRow(
                    title = "AUTO",
                    subtitle = "Automatically dispatch pasted codes to active target session(s)",
                    icon = Icons.Rounded.AutoAwesome,
                    checked = s.autoMode,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.AUTO_MODE, s.autoMode, "AUTO") },
                    testTag = "switch_auto"
                )
                DividerLine()
                SettingToggleRow(
                    title = "OMNI",
                    subtitle = "Broadcast code actions to all enabled profiles instead of just the active tab",
                    icon = Icons.Rounded.Hub,
                    checked = s.omniMode,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.OMNI_MODE, s.omniMode, "OMNI") },
                    testTag = "switch_omni"
                )
                DividerLine()
                SettingToggleRow(
                    title = "Filter",
                    subtitle = "Extract alphanumeric codes from noisy clipboard messages automatically",
                    icon = Icons.Rounded.FilterAlt,
                    checked = s.filterEnabled,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.FILTER_ENABLED, s.filterEnabled, "Filter") },
                    testTag = "switch_filter"
                )
                DividerLine()
                SettingToggleRow(
                    title = "Multi Code Selector",
                    subtitle = "Keep a selectable queue strip of captured codes on the Deck screen",
                    icon = Icons.Rounded.LibraryAddCheck,
                    checked = s.multiCodeSelectorEnabled,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.MULTI_CODE_SELECTOR, s.multiCodeSelectorEnabled, "Multi Code Selector")
                    },
                    testTag = "switch_multi_code"
                )
                DividerLine()
                SettingToggleRow(
                    title = "Popup X",
                    subtitle = "Block automatic popup windows inside session WebViews",
                    icon = Icons.Rounded.CloseFullscreen,
                    checked = s.popupXEnabled,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.POPUP_X_ENABLED, s.popupXEnabled, "Popup X") },
                    testTag = "switch_popup_x"
                )
                DividerLine()
                SettingToggleRow(
                    title = "Auto Captcha OCR",
                    subtitle = "Manual preference flag for OCR focus assistance indicator",
                    icon = Icons.Rounded.DocumentScanner,
                    checked = s.autoCaptchaOcrEnabled,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.AUTO_CAPTCHA_OCR, s.autoCaptchaOcrEnabled, "Auto Captcha OCR")
                    },
                    testTag = "switch_captcha_ocr"
                )
            }
        }

        // Input & Interaction
        item(key = "group_input") {
            SectionHeader(title = "Input & Interaction")
            Spacer(modifier = Modifier.height(4.dp))
            SettingsGroupCard {
                SettingToggleRow(
                    title = "MULTI TAP",
                    subtitle = "Highlight multi-pane tap dispatch mode when filling gift codes",
                    icon = Icons.Rounded.TouchApp,
                    checked = s.multiTapEnabled,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.MULTI_TAP, s.multiTapEnabled, "MULTI TAP") },
                    testTag = "switch_multi_tap"
                )
                DividerLine()
                SettingToggleRow(
                    title = "KEYBOARD FULL",
                    subtitle = "Use expanded input preference mode when typing codes and URLs",
                    icon = Icons.Rounded.Keyboard,
                    checked = s.keyboardFullEnabled,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.KEYBOARD_FULL, s.keyboardFullEnabled, "KEYBOARD FULL")
                    },
                    testTag = "switch_keyboard_full"
                )
                DividerLine()
                SettingToggleRow(
                    title = "FULL UI",
                    subtitle = "Show the full quick navigation strip (Login All, Gift Page, Wingo, Account)",
                    icon = Icons.Rounded.Fullscreen,
                    checked = s.fullUiEnabled,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.FULL_UI, s.fullUiEnabled, "FULL UI") },
                    testTag = "switch_full_ui"
                )
            }
        }

        // Layout & WebView Performance
        item(key = "group_viewport") {
            SectionHeader(title = "Viewport & WebView")
            Spacer(modifier = Modifier.height(4.dp))
            SettingsGroupCard {
                SettingToggleRow(
                    title = "VERTICAL SCROLL",
                    subtitle = "Stack enabled session panes vertically for easy full-width scrolling",
                    icon = Icons.Rounded.ViewStream,
                    checked = s.verticalScrollEnabled,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.VERTICAL_SCROLL, s.verticalScrollEnabled, "VERTICAL SCROLL")
                    },
                    testTag = "switch_vertical_scroll"
                )
                DividerLine()
                SettingToggleRow(
                    title = "GRID VIEW",
                    subtitle = "Arrange session panes side-by-side in a compact 2-column grid",
                    icon = Icons.Rounded.GridView,
                    checked = s.gridViewEnabled,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.GRID_VIEW, s.gridViewEnabled, "GRID VIEW") },
                    testTag = "switch_grid_view"
                )
                DividerLine()
                SettingToggleRow(
                    title = "Dark Mode",
                    subtitle = "Use Obsidian Dark app chrome and algorithmic WebView darkening",
                    icon = Icons.Rounded.DarkMode,
                    checked = s.darkModeEnabled,
                    onCheckedChange = { viewModel.toggleBoolean(AppPreferences.Keys.DARK_MODE, s.darkModeEnabled, "Dark Mode") },
                    testTag = "switch_dark_mode"
                )
                DividerLine()
                SettingToggleRow(
                    title = "WebView Animations",
                    subtitle = "Allow CSS transitions and animations inside loaded web pages",
                    icon = Icons.Rounded.Animation,
                    checked = s.webViewAnimationsEnabled,
                    accentColor = MaterialTheme.colorScheme.secondary,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.WEBVIEW_ANIMATIONS, s.webViewAnimationsEnabled, "WebView Animations")
                    },
                    testTag = "switch_webview_anim"
                )
                DividerLine()
                SettingToggleRow(
                    title = "BLOCK LOADING",
                    subtitle = "Disable automatic network images inside WebViews to save bandwidth",
                    icon = Icons.Rounded.Block,
                    checked = s.blockLoadingEnabled,
                    accentColor = MaterialTheme.colorScheme.error,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.BLOCK_LOADING, s.blockLoadingEnabled, "BLOCK LOADING")
                    },
                    testTag = "switch_block_loading"
                )
            }
        }

        // Cross Session & Amount Preset
        item(key = "group_amount") {
            SectionHeader(title = "Session Preset")
            Spacer(modifier = Modifier.height(4.dp))
            SettingsGroupCard {
                SettingToggleRow(
                    title = "AUTO CROSS BET",
                    subtitle = "Enable paired session reference tracker inside the IDs tab",
                    icon = Icons.Rounded.CompareArrows,
                    checked = s.autoCrossSessionEnabled,
                    accentColor = MaterialTheme.colorScheme.tertiary,
                    onCheckedChange = {
                        viewModel.toggleBoolean(AppPreferences.Keys.AUTO_CROSS_SESSION, s.autoCrossSessionEnabled, "AUTO CROSS BET")
                    },
                    testTag = "switch_cross_bet"
                )
                DividerLine()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.openAmountDialog() }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Payments,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Default Amount Preset",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap to update the quick reference amount",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.6f)
                    ) {
                        Text(
                            text = s.defaultAmount,
                            fontFamily = JetBrainsMonoFamily,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // Storage & Cache Controls
        item(key = "group_cache") {
            SectionHeader(
                title = "Storage & Cache",
                badge = HubViewModel.formatBytes(state.cacheSizeBytes)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Local WebView & App Cache",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Current disk usage: ${HubViewModel.formatBytes(state.cacheSizeBytes)}",
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.CleaningServices,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilledTonalButton(
                            onClick = { viewModel.clearCacheSafe(full = true) },
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("clear_cache_button")
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_clear_cache),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        FilledTonalButton(
                            onClick = { viewModel.clearCacheSafe(full = false) },
                            shape = RoundedCornerShape(11.dp),
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                                contentColor = MaterialTheme.colorScheme.tertiary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("clear_media_cache_button")
                        ) {
                            Icon(Icons.Rounded.LayersClear, contentDescription = null, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_clear_media_cache),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        item(key = "settings_bottom_spacer") { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

private fun HubViewModel.clearCacheSafe(full: Boolean) {
    if (full) clearFullCache() else clearImageCssCache()
}

@Composable
private fun SettingsGroupCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

@Composable
private fun DividerLine() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(horizontal = 14.dp)
    )
}
