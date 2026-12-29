package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.ManageAccounts
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HubTab
import com.example.ui.HubViewModel
import com.example.ui.components.AmountEditorDialog
import com.example.ui.components.MonitorEditorDialog
import com.example.ui.components.ProfileEditorDialog
import com.example.ui.components.TgApiConfigDialog
import com.example.ui.screens.DeckScreen
import com.example.ui.screens.IdsScreen
import com.example.ui.screens.MonitorsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.GiftClaimerHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: HubViewModel = viewModel()
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            GiftClaimerHubTheme(darkTheme = state.settings.darkModeEnabled) {
                GiftClaimerHubApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavItem(
    val tab: HubTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val navItems = listOf(
    NavItem(HubTab.DECK, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_tab_deck"),
    NavItem(HubTab.IDS, Icons.Rounded.ManageAccounts, Icons.Outlined.ManageAccounts, "nav_tab_ids"),
    NavItem(HubTab.MONITORS, Icons.Rounded.NotificationsActive, Icons.Outlined.NotificationsActive, "nav_tab_monitors"),
    NavItem(HubTab.SETTINGS, Icons.Rounded.Tune, Icons.Outlined.Tune, "nav_tab_settings")
)

@Composable
fun GiftClaimerHubApp(viewModel: HubViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.snackbarMessage) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    if (state.selectedTab != HubTab.DECK && state.expandedProfileId == null) {
        BackHandler { viewModel.selectTab(HubTab.DECK) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState) { data ->
                    Snackbar(
                        snackbarData = data,
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 3.dp
                    ) {
                        navItems.forEach { item ->
                            val selected = state.selectedTab == item.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.tab.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0.dp))
                    ) {
                        navItems.forEach { item ->
                            val selected = state.selectedTab == item.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(item.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = item.tab.title
                                    )
                                },
                                label = {
                                    Text(
                                        text = item.tab.title,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 900.dp)
                    when (state.selectedTab) {
                        HubTab.DECK -> DeckScreen(
                            state = state,
                            viewModel = viewModel,
                            onOpenManageIds = { viewModel.selectTab(HubTab.IDS) },
                            modifier = contentModifier
                        )
                        HubTab.IDS -> IdsScreen(
                            state = state,
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                        HubTab.MONITORS -> MonitorsScreen(
                            state = state,
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                        HubTab.SETTINGS -> SettingsScreen(
                            state = state,
                            viewModel = viewModel,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }

    // Modal Dialogs
    if (state.showProfileSheet) {
        ProfileEditorDialog(
            initial = state.editingProfile,
            onDismiss = { viewModel.dismissProfileSheet() },
            onSave = { viewModel.saveProfile(it) }
        )
    }
    if (state.showAmountDialog) {
        AmountEditorDialog(
            currentAmount = state.settings.defaultAmount,
            onDismiss = { viewModel.dismissAmountDialog() },
            onSave = { viewModel.saveDefaultAmount(it) }
        )
    }
    if (state.showTgApiDialog) {
        TgApiConfigDialog(
            initialApiId = state.settings.tgApiId,
            initialChannel = state.settings.tgChannelDefault,
            initialEnabled = state.settings.tgApiEnabled,
            onDismiss = { viewModel.dismissTgApiDialog() },
            onSave = { apiId, channel, enabled -> viewModel.saveTgApiConfig(apiId, channel, enabled) }
        )
    }
    if (state.showMonitorSheet) {
        MonitorEditorDialog(
            initial = state.editingMonitor,
            onDismiss = { viewModel.dismissMonitorSheet() },
            onSave = { viewModel.saveMonitor(it) }
        )
    }
}
