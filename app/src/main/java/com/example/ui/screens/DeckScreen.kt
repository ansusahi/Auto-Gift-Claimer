package com.example.ui.screens

import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.ProfileRoute
import com.example.data.preferences.AppPreferences
import com.example.ui.HubUiState
import com.example.ui.HubViewModel
import com.example.ui.components.DeckToggleChip
import com.example.ui.components.QuickActionPill
import com.example.ui.components.SessionWebViewPane
import com.example.ui.components.profileAccentColor
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun DeckScreen(
    state: HubUiState,
    viewModel: HubViewModel,
    onOpenManageIds: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val settings = state.settings
    val enabledProfiles = state.enabledProfiles

    if (state.expandedProfileId != null) {
        BackHandler { viewModel.clearExpandedProfile() }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Brand Header
        item(key = "brand_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_app_emblem),
                    contentDescription = stringResource(R.string.cd_app_emblem),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.brand_title),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.brand_version),
                                fontFamily = JetBrainsMonoFamily,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${enabledProfiles.size} active session(s) • ${if (settings.autoCrossSessionEnabled) "Cross Pair ON" else "Standard Deck"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Editable 15.00 live amount chip
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("amount_badge")
                        .clickable { viewModel.openAmountDialog() },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = settings.defaultAmount,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                    )
                }

                // HIDE / SHOW DECK button
                Surface(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("deck_hide_toggle")
                        .clickable {
                            viewModel.toggleBoolean(AppPreferences.Keys.DECK_HIDDEN, settings.deckHidden)
                        },
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (settings.deckHidden) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                            contentDescription = if (settings.deckHidden) stringResource(R.string.action_show_deck) else stringResource(R.string.action_hide),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (settings.deckHidden) "SHOW" else stringResource(R.string.action_hide),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Collapsible Control Deck
        item(key = "control_deck") {
            AnimatedVisibility(
                visible = !settings.deckHidden,
                enter = expandVertically(tween(if (settings.webViewAnimationsEnabled) 240 else 80)) + fadeIn(),
                exit = shrinkVertically(tween(if (settings.webViewAnimationsEnabled) 200 else 80)) + fadeOut()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Primary Toggle Chips Row (Horizontal Scroll)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DeckToggleChip(
                            label = "AUTO",
                            isOn = settings.autoMode,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.AUTO_MODE, settings.autoMode, "AUTO") },
                            testTag = "toggle_auto"
                        )
                        DeckToggleChip(
                            label = "OMNI",
                            isOn = settings.omniMode,
                            activeColor = MaterialTheme.colorScheme.secondary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.OMNI_MODE, settings.omniMode, "OMNI") },
                            testTag = "toggle_omni"
                        )
                        DeckToggleChip(
                            label = "Filter",
                            isOn = settings.filterEnabled,
                            activeColor = MaterialTheme.colorScheme.tertiary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.FILTER_ENABLED, settings.filterEnabled, "Filter") },
                            testTag = "toggle_filter"
                        )
                        DeckToggleChip(
                            label = "Popup X",
                            isOn = settings.popupXEnabled,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.POPUP_X_ENABLED, settings.popupXEnabled, "Popup X") },
                            testTag = "toggle_popup_x"
                        )
                        DeckToggleChip(
                            label = "GRID VIEW",
                            isOn = settings.gridViewEnabled,
                            activeColor = MaterialTheme.colorScheme.secondary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.GRID_VIEW, settings.gridViewEnabled, "GRID VIEW") },
                            testTag = "toggle_grid_view"
                        )
                        DeckToggleChip(
                            label = "VERTICAL SCROLL",
                            isOn = settings.verticalScrollEnabled,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.VERTICAL_SCROLL, settings.verticalScrollEnabled, "VERTICAL SCROLL") },
                            testTag = "toggle_vertical_scroll"
                        )
                        DeckToggleChip(
                            label = "FULL UI",
                            isOn = settings.fullUiEnabled,
                            activeColor = MaterialTheme.colorScheme.primary,
                            onClick = { viewModel.toggleBoolean(AppPreferences.Keys.FULL_UI, settings.fullUiEnabled, "FULL UI") },
                            testTag = "toggle_full_ui"
                        )
                    }

                    // Gift Code Command Card
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        tonalElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.06f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = settings.activeCode,
                                    onValueChange = { viewModel.updateActiveCode(it) },
                                    placeholder = {
                                        Text(
                                            text = "Enter or paste gift code...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    ),
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(
                                        onDone = {
                                            focusManager.clearFocus()
                                            viewModel.addManualCodeToQueue(settings.activeCode)
                                        }
                                    ),
                                    trailingIcon = if (settings.activeCode.isNotEmpty()) {
                                        {
                                            IconButton(
                                                onClick = { viewModel.updateActiveCode("") },
                                                modifier = Modifier.testTag("clear_code_button")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = stringResource(R.string.cd_close),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    } else null,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("gift_code_input")
                                )

                                Button(
                                    onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                        val clipText = clipboard?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString()
                                        viewModel.onPasteClipboard(clipText)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = MaterialTheme.colorScheme.onPrimary
                                    ),
                                    modifier = Modifier.testTag("paste_code_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.action_paste),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // Queued Codes Row (visible when Multi Code Selector ON or multiple codes exist)
                            AnimatedVisibility(visible = settings.multiCodeSelectorEnabled || settings.queuedCodes.isNotEmpty()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (settings.queuedCodes.isEmpty()) {
                                        Text(
                                            text = "Paste multiple codes to queue them here.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        settings.queuedCodes.forEach { code ->
                                            val selected = code == settings.activeCode
                                            Surface(
                                                shape = RoundedCornerShape(9.dp),
                                                color = if (selected) MaterialTheme.colorScheme.primaryContainer
                                                else MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(
                                                    1.dp,
                                                    if (selected) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.outlineVariant
                                                ),
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .clickable { viewModel.selectQueuedCode(code) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = code,
                                                        fontFamily = JetBrainsMonoFamily,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (selected) MaterialTheme.colorScheme.primary
                                                        else MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .clickable { viewModel.removeQueuedCode(code) },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Close,
                                                            contentDescription = stringResource(R.string.cd_delete),
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Primary Action Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { viewModel.redeemAgain() },
                                    shape = RoundedCornerShape(11.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                                        contentColor = MaterialTheme.colorScheme.tertiary
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("redeem_again_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Replay,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.action_redeem_again),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                FilledTonalButton(
                                    onClick = onOpenManageIds,
                                    shape = RoundedCornerShape(11.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("manage_ids_shortcut")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ManageAccounts,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Manage IDs",
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // Quick Navigation Strip
                    if (settings.fullUiEnabled) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            QuickActionPill(
                                label = stringResource(R.string.action_login_all),
                                icon = Icons.Rounded.Key,
                                tint = MaterialTheme.colorScheme.primary,
                                onClick = { viewModel.navigateAll(ProfileRoute.LOGIN) },
                                testTag = "nav_login_all"
                            )
                            QuickActionPill(
                                label = stringResource(R.string.action_refresh_all),
                                icon = Icons.Rounded.Sync,
                                tint = MaterialTheme.colorScheme.secondary,
                                onClick = { viewModel.refreshAll() },
                                testTag = "nav_refresh_all"
                            )
                            QuickActionPill(
                                label = stringResource(R.string.action_gift_page),
                                icon = Icons.Rounded.CardGiftcard,
                                tint = MaterialTheme.colorScheme.tertiary,
                                onClick = { viewModel.navigateAll(ProfileRoute.GIFT) },
                                testTag = "nav_gift_page"
                            )
                            QuickActionPill(
                                label = stringResource(R.string.action_account),
                                icon = Icons.Rounded.AccountCircle,
                                onClick = { viewModel.navigateAll(ProfileRoute.ACCOUNT) },
                                testTag = "nav_account"
                            )
                            QuickActionPill(
                                label = stringResource(R.string.action_wingo),
                                icon = Icons.Rounded.SportsEsports,
                                tint = MaterialTheme.colorScheme.secondary,
                                onClick = { viewModel.navigateAll(ProfileRoute.WINGO) },
                                testTag = "nav_wingo"
                            )
                            QuickActionPill(
                                label = stringResource(R.string.action_home),
                                icon = Icons.Rounded.Home,
                                onClick = { viewModel.navigateAll(ProfileRoute.HOME) },
                                testTag = "nav_home"
                            )
                            QuickActionPill(
                                label = stringResource(R.string.action_refresh),
                                icon = Icons.Rounded.Refresh,
                                onClick = {
                                    state.activeProfileId?.let { viewModel.refreshProfile(it) } ?: viewModel.refreshAll()
                                },
                                testTag = "nav_refresh"
                            )
                        }
                    }
                }
            }
        }

        // Profile Switcher Pills
        if (enabledProfiles.isNotEmpty() && state.expandedProfileId == null) {
            item(key = "profile_switcher") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    enabledProfiles.forEach { profile ->
                        val active = profile.id == state.activeProfileId
                        val accent = profileAccentColor(profile.accentIndex)
                        Surface(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("profile_tab_${profile.id}")
                                .clickable { viewModel.selectActiveProfile(profile.id) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (active) accent.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (active) accent else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) accent else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("add_profile_chip")
                            .clickable { viewModel.openNewProfileSheet() },
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.cd_add),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Add ID",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        // Empty State if no profiles enabled
        if (enabledProfiles.isEmpty()) {
            item(key = "empty_sessions") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ManageAccounts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "No Active Session Slots",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Enable a profile in Manage IDs or create a new slot to start your multi-session workspace.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = { viewModel.openNewProfileSheet() }) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_manage_ids))
                        }
                    }
                }
            }
        } else if (state.expandedProfileId != null) {
            val expanded = enabledProfiles.firstOrNull { it.id == state.expandedProfileId }
            if (expanded != null) {
                item(key = "expanded_${expanded.id}") {
                    SessionWebViewPane(
                        profile = expanded,
                        route = state.currentRouteByProfile[expanded.id] ?: ProfileRoute.HOME,
                        settings = settings,
                        isActive = true,
                        isExpanded = true,
                        paneHeight = 560.dp,
                        compact = false,
                        commands = viewModel.webViewCommands,
                        onSelectActive = { viewModel.selectActiveProfile(expanded.id) },
                        onNavigateRoute = { viewModel.navigateProfile(expanded.id, it) },
                        onRefresh = { viewModel.refreshProfile(expanded.id) },
                        onToggleExpand = { viewModel.clearExpandedProfile() },
                        onEditProfile = { viewModel.openEditProfileSheet(expanded) },
                        onRedeemHere = { viewModel.redeemAgain(expanded.id) }
                    )
                }
            }
        } else if (settings.gridViewEnabled) {
            val chunked = enabledProfiles.chunked(2)
            items(items = chunked, key = { row -> "grid_${row.joinToString("_") { it.id.toString() }}" }) { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { profile ->
                        SessionWebViewPane(
                            profile = profile,
                            route = state.currentRouteByProfile[profile.id] ?: ProfileRoute.HOME,
                            settings = settings,
                            isActive = profile.id == state.activeProfileId,
                            isExpanded = false,
                            paneHeight = 250.dp,
                            compact = true,
                            commands = viewModel.webViewCommands,
                            onSelectActive = { viewModel.selectActiveProfile(profile.id) },
                            onNavigateRoute = { viewModel.navigateProfile(profile.id, it) },
                            onRefresh = { viewModel.refreshProfile(profile.id) },
                            onToggleExpand = { viewModel.toggleExpandProfile(profile.id) },
                            onEditProfile = { viewModel.openEditProfileSheet(profile) },
                            onRedeemHere = { viewModel.redeemAgain(profile.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (pair.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else if (settings.verticalScrollEnabled) {
            items(items = enabledProfiles, key = { it.id }) { profile ->
                SessionWebViewPane(
                    profile = profile,
                    route = state.currentRouteByProfile[profile.id] ?: ProfileRoute.HOME,
                    settings = settings,
                    isActive = profile.id == state.activeProfileId,
                    isExpanded = false,
                    paneHeight = if (settings.deckHidden) 420.dp else 300.dp,
                    compact = false,
                    commands = viewModel.webViewCommands,
                    onSelectActive = { viewModel.selectActiveProfile(profile.id) },
                    onNavigateRoute = { viewModel.navigateProfile(profile.id, it) },
                    onRefresh = { viewModel.refreshProfile(profile.id) },
                    onToggleExpand = { viewModel.toggleExpandProfile(profile.id) },
                    onEditProfile = { viewModel.openEditProfileSheet(profile) },
                    onRedeemHere = { viewModel.redeemAgain(profile.id) }
                )
            }
        } else {
            val single = enabledProfiles.firstOrNull { it.id == state.activeProfileId } ?: enabledProfiles.first()
            item(key = "single_${single.id}") {
                SessionWebViewPane(
                    profile = single,
                    route = state.currentRouteByProfile[single.id] ?: ProfileRoute.HOME,
                    settings = settings,
                    isActive = true,
                    isExpanded = false,
                    paneHeight = if (settings.deckHidden) 540.dp else 400.dp,
                    compact = false,
                    commands = viewModel.webViewCommands,
                    onSelectActive = { viewModel.selectActiveProfile(single.id) },
                    onNavigateRoute = { viewModel.navigateProfile(single.id, it) },
                    onRefresh = { viewModel.refreshProfile(single.id) },
                    onToggleExpand = { viewModel.toggleExpandProfile(single.id) },
                    onEditProfile = { viewModel.openEditProfileSheet(single) },
                    onRedeemHere = { viewModel.redeemAgain(single.id) }
                )
            }
        }

        item(key = "deck_bottom_spacer") { Spacer(modifier = Modifier.height(8.dp)) }
    }
}
