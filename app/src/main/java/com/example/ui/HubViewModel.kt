package com.example.ui

import android.app.Application
import android.webkit.CookieManager
import android.webkit.WebStorage
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccountProfileEntity
import com.example.data.local.AppDatabase
import com.example.data.local.CodeHistoryEntity
import com.example.data.local.ProfileRoute
import com.example.data.local.TgMonitorEntity
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.DeckSettings
import com.example.data.repository.HubRepository
import com.example.domain.CodeExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

enum class HubTab(val title: String) {
    DECK("Deck"),
    IDS("IDs"),
    MONITORS("Monitors"),
    SETTINGS("Settings")
}

sealed interface WebViewCommand {
    data class NavigateRoute(val profileId: Long?, val route: ProfileRoute) : WebViewCommand
    data class Reload(val profileId: Long?) : WebViewCommand
    data class FillCode(val profileId: Long?, val code: String, val autoTap: Boolean) : WebViewCommand
    data class ClearCache(val includeMediaOnly: Boolean) : WebViewCommand
    data class LoadCustomUrl(val profileId: Long, val url: String) : WebViewCommand
}

data class HubUiState(
    val selectedTab: HubTab = HubTab.DECK,
    val profiles: List<AccountProfileEntity> = emptyList(),
    val monitors: List<TgMonitorEntity> = emptyList(),
    val history: List<CodeHistoryEntity> = emptyList(),
    val settings: DeckSettings = DeckSettings(),
    val activeProfileId: Long? = null,
    val expandedProfileId: Long? = null,
    val currentRouteByProfile: Map<Long, ProfileRoute> = emptyMap(),
    val cacheSizeBytes: Long = 0L,
    val editingProfile: AccountProfileEntity? = null,
    val showProfileSheet: Boolean = false,
    val showAmountDialog: Boolean = false,
    val showTgApiDialog: Boolean = false,
    val showMonitorSheet: Boolean = false,
    val editingMonitor: TgMonitorEntity? = null
) {
    val enabledProfiles: List<AccountProfileEntity>
        get() = profiles.filter { it.isEnabled }
}

private data class LocalUiSlice(
    val selectedTab: HubTab = HubTab.DECK,
    val activeProfileId: Long? = null,
    val expandedProfileId: Long? = null,
    val currentRouteByProfile: Map<Long, ProfileRoute> = emptyMap(),
    val cacheSizeBytes: Long = 0L,
    val editingProfile: AccountProfileEntity? = null,
    val showProfileSheet: Boolean = false,
    val showAmountDialog: Boolean = false,
    val showTgApiDialog: Boolean = false,
    val showMonitorSheet: Boolean = false,
    val editingMonitor: TgMonitorEntity? = null
)

class HubViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HubRepository(
        dao = AppDatabase.getInstance(application).appDao(),
        prefs = AppPreferences(application)
    )

    private val localState = MutableStateFlow(LocalUiSlice())
    private val _webViewCommands = MutableSharedFlow<WebViewCommand>(extraBufferCapacity = 24)
    val webViewCommands: SharedFlow<WebViewCommand> = _webViewCommands.asSharedFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val uiState: StateFlow<HubUiState> = combine(
        repository.profiles,
        repository.monitors,
        repository.history,
        repository.settings,
        localState
    ) { profiles, monitors, history, settings, local ->
        val validActiveId = local.activeProfileId?.takeIf { id -> profiles.any { it.id == id && it.isEnabled } }
            ?: profiles.firstOrNull { it.isEnabled }?.id
        val validExpandedId = local.expandedProfileId?.takeIf { id -> profiles.any { it.id == id && it.isEnabled } }
        HubUiState(
            selectedTab = local.selectedTab,
            profiles = profiles,
            monitors = monitors,
            history = history,
            settings = settings,
            activeProfileId = validActiveId,
            expandedProfileId = validExpandedId,
            currentRouteByProfile = local.currentRouteByProfile,
            cacheSizeBytes = local.cacheSizeBytes,
            editingProfile = local.editingProfile,
            showProfileSheet = local.showProfileSheet,
            showAmountDialog = local.showAmountDialog,
            showTgApiDialog = local.showTgApiDialog,
            showMonitorSheet = local.showMonitorSheet,
            editingMonitor = local.editingMonitor
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HubUiState()
    )

    init {
        viewModelScope.launch {
            repository.seedStarterProfilesIfEmpty()
            refreshCacheSize()
        }
    }

    fun selectTab(tab: HubTab) {
        localState.update { it.copy(selectedTab = tab) }
        if (tab == HubTab.SETTINGS) {
            refreshCacheSize()
        }
    }

    fun selectActiveProfile(profileId: Long) {
        localState.update { it.copy(activeProfileId = profileId) }
    }

    fun toggleExpandProfile(profileId: Long) {
        localState.update {
            it.copy(expandedProfileId = if (it.expandedProfileId == profileId) null else profileId)
        }
    }

    fun clearExpandedProfile() {
        localState.update { it.copy(expandedProfileId = null) }
    }

    fun toggleBoolean(key: Preferences.Key<Boolean>, current: Boolean, label: String? = null) {
        val next = !current
        viewModelScope.launch {
            repository.setToggle(key, next)
            // Keep Grid View and Vertical Scroll logically intuitive
            if (key == AppPreferences.Keys.GRID_VIEW && next) {
                repository.setToggle(AppPreferences.Keys.VERTICAL_SCROLL, false)
            } else if (key == AppPreferences.Keys.VERTICAL_SCROLL && next) {
                repository.setToggle(AppPreferences.Keys.GRID_VIEW, false)
            }
            if (label != null) {
                _snackbarMessage.emit("$label: ${if (next) "ON" else "OFF"}")
            }
        }
    }

    fun navigateAll(route: ProfileRoute) {
        val enabled = uiState.value.enabledProfiles
        val map = localState.value.currentRouteByProfile.toMutableMap()
        enabled.forEach { map[it.id] = route }
        localState.update { it.copy(currentRouteByProfile = map) }
        _webViewCommands.tryEmit(WebViewCommand.NavigateRoute(profileId = null, route = route))
        val configuredCount = enabled.count { it.baseUrl.isNotBlank() }
        if (configuredCount == 0) {
            emitToast("${route.label} ready — add a URL in IDs to load live pages")
        } else {
            emitToast("Navigating $configuredCount pane(s) to ${route.label}")
        }
    }

    fun navigateProfile(profileId: Long, route: ProfileRoute) {
        val map = localState.value.currentRouteByProfile.toMutableMap()
        map[profileId] = route
        localState.update { it.copy(currentRouteByProfile = map, activeProfileId = profileId) }
        _webViewCommands.tryEmit(WebViewCommand.NavigateRoute(profileId = profileId, route = route))
    }

    fun refreshAll() {
        _webViewCommands.tryEmit(WebViewCommand.Reload(profileId = null))
        emitToast("Refreshed active session panes")
    }

    fun refreshProfile(profileId: Long) {
        _webViewCommands.tryEmit(WebViewCommand.Reload(profileId = profileId))
    }

    fun onPasteClipboard(rawText: String?) {
        if (rawText.isNullOrBlank()) {
            emitToast("Clipboard is empty")
            return
        }
        val settings = uiState.value.settings
        val extracted = CodeExtractor.extract(rawText, settings.filterEnabled)
        if (extracted.isEmpty()) {
            emitToast("No valid code detected")
            return
        }
        val primary = extracted.first()
        val mergedQueue = (extracted + settings.queuedCodes).distinct().take(12)
        viewModelScope.launch {
            repository.updateCodes(primary, mergedQueue)
            val scopeLabel = if (settings.omniMode) "OMNI (All)" else "Active Slot"
            repository.logCodeAction(primary, scopeLabel, "Pasted")
            _snackbarMessage.emit(
                if (extracted.size > 1) "Captured ${extracted.size} codes • Active: $primary"
                else "Code loaded: $primary"
            )
            if (settings.autoMode) {
                dispatchRedeem(primary, profileId = if (settings.omniMode) null else uiState.value.activeProfileId)
            }
        }
    }

    fun updateActiveCode(code: String) {
        val settings = uiState.value.settings
        viewModelScope.launch {
            repository.updateCodes(code, settings.queuedCodes)
        }
    }

    fun selectQueuedCode(code: String) {
        val settings = uiState.value.settings
        viewModelScope.launch {
            repository.updateCodes(code, settings.queuedCodes)
            emitToast("Selected code: $code")
        }
    }

    fun addManualCodeToQueue(raw: String) {
        val settings = uiState.value.settings
        val extracted = CodeExtractor.extract(raw, settings.filterEnabled)
        if (extracted.isEmpty()) {
            emitToast("Enter a code first")
            return
        }
        val merged = (extracted + settings.queuedCodes).distinct().take(12)
        viewModelScope.launch {
            repository.updateCodes(extracted.first(), merged)
            emitToast("Queued ${extracted.first()}")
        }
    }

    fun removeQueuedCode(code: String) {
        val settings = uiState.value.settings
        val remaining = settings.queuedCodes.filterNot { it == code }
        val nextActive = if (settings.activeCode == code) remaining.firstOrNull().orEmpty() else settings.activeCode
        viewModelScope.launch {
            repository.updateCodes(nextActive, remaining)
        }
    }

    fun redeemAgain(targetProfileId: Long? = null) {
        val settings = uiState.value.settings
        val code = settings.activeCode.trim().ifEmpty { settings.queuedCodes.firstOrNull().orEmpty() }
        if (code.isEmpty()) {
            emitToast("Paste or enter a gift code first")
            return
        }
        val resolvedTarget = targetProfileId ?: if (settings.omniMode) null else uiState.value.activeProfileId
        dispatchRedeem(code, resolvedTarget)
    }

    private fun dispatchRedeem(code: String, profileId: Long?) {
        val settings = uiState.value.settings
        val targetName = if (profileId == null) {
            "All Enabled (${uiState.value.enabledProfiles.size})"
        } else {
            uiState.value.profiles.find { it.id == profileId }?.name ?: "Selected"
        }
        _webViewCommands.tryEmit(
            WebViewCommand.FillCode(
                profileId = profileId,
                code = code,
                autoTap = settings.multiTapEnabled
            )
        )
        viewModelScope.launch {
            repository.logCodeAction(code, targetName, "Redeem Again")
            _snackbarMessage.emit("Dispatched $code → $targetName")
        }
    }

    // Dialogs & Sheets
    fun openNewProfileSheet() {
        localState.update { it.copy(editingProfile = null, showProfileSheet = true) }
    }

    fun openEditProfileSheet(profile: AccountProfileEntity) {
        localState.update { it.copy(editingProfile = profile, showProfileSheet = true) }
    }

    fun dismissProfileSheet() {
        localState.update { it.copy(showProfileSheet = false, editingProfile = null) }
    }

    fun saveProfile(profile: AccountProfileEntity) {
        if (profile.name.isBlank()) {
            emitToast("Profile name is required")
            return
        }
        if (!CodeExtractor.isSafeWebUrl(profile.baseUrl)) {
            emitToast("Enter a valid https:// URL")
            return
        }
        viewModelScope.launch {
            val normalized = profile.copy(
                name = profile.name.trim(),
                accountTag = profile.accountTag.trim(),
                baseUrl = normalizeBaseUrl(profile.baseUrl)
            )
            repository.saveProfile(normalized)
            dismissProfileSheet()
            _snackbarMessage.emit("Saved profile: ${normalized.name}")
        }
    }

    private fun normalizeBaseUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun toggleProfileEnabled(profile: AccountProfileEntity) {
        viewModelScope.launch {
            repository.saveProfile(profile.copy(isEnabled = !profile.isEnabled))
        }
    }

    fun deleteProfile(profile: AccountProfileEntity) {
        viewModelScope.launch {
            repository.deleteProfile(profile)
            _snackbarMessage.emit("Removed profile: ${profile.name}")
        }
    }

    fun openAmountDialog() {
        localState.update { it.copy(showAmountDialog = true) }
    }

    fun dismissAmountDialog() {
        localState.update { it.copy(showAmountDialog = false) }
    }

    fun saveDefaultAmount(rawAmount: String) {
        val formatted = CodeExtractor.formatAmount(rawAmount)
        viewModelScope.launch {
            repository.setString(AppPreferences.Keys.DEFAULT_AMOUNT, formatted)
            dismissAmountDialog()
            _snackbarMessage.emit("Session amount set to $formatted")
        }
    }

    fun openTgApiDialog() {
        localState.update { it.copy(showTgApiDialog = true) }
    }

    fun dismissTgApiDialog() {
        localState.update { it.copy(showTgApiDialog = false) }
    }

    fun saveTgApiConfig(apiId: String, defaultChannel: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.updateTgApi(apiId, defaultChannel, enabled)
            dismissTgApiDialog()
            _snackbarMessage.emit(
                if (enabled && apiId.isNotBlank()) "Official TG API config saved locally"
                else "TG API set to offline / manual mode"
            )
        }
    }

    fun openNewMonitorSheet() {
        localState.update { it.copy(editingMonitor = null, showMonitorSheet = true) }
    }

    fun openEditMonitorSheet(monitor: TgMonitorEntity) {
        localState.update { it.copy(editingMonitor = monitor, showMonitorSheet = true) }
    }

    fun dismissMonitorSheet() {
        localState.update { it.copy(showMonitorSheet = false, editingMonitor = null) }
    }

    fun saveMonitor(monitor: TgMonitorEntity) {
        if (monitor.label.isBlank() || monitor.channelHandle.isBlank()) {
            emitToast("Label and channel handle are required")
            return
        }
        viewModelScope.launch {
            repository.saveMonitor(
                monitor.copy(
                    label = monitor.label.trim(),
                    channelHandle = monitor.channelHandle.trim().let {
                        if (it.startsWith("@") || it.startsWith("http")) it else "@$it"
                    },
                    gameTag = monitor.gameTag.trim().ifEmpty { "General" },
                    note = monitor.note.trim()
                )
            )
            dismissMonitorSheet()
            _snackbarMessage.emit("Saved TG monitor: ${monitor.label}")
        }
    }

    fun toggleMonitorActive(monitor: TgMonitorEntity) {
        viewModelScope.launch {
            repository.saveMonitor(monitor.copy(isActive = !monitor.isActive))
        }
    }

    fun deleteMonitor(monitor: TgMonitorEntity) {
        viewModelScope.launch {
            repository.deleteMonitor(monitor)
            _snackbarMessage.emit("Deleted monitor: ${monitor.label}")
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch { repository.deleteHistoryItem(id) }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _snackbarMessage.emit("Cleared redemption log")
        }
    }

    fun refreshCacheSize() {
        viewModelScope.launch {
            val bytes = withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                val dirs = listOf(
                    app.cacheDir,
                    app.codeCacheDir,
                    File(app.applicationInfo.dataDir, "app_webview")
                )
                dirs.sumOf { folderSize(it) }
            }
            localState.update { it.copy(cacheSizeBytes = bytes) }
        }
    }

    fun clearFullCache() {
        viewModelScope.launch {
            val before = localState.value.cacheSizeBytes
            _webViewCommands.tryEmit(WebViewCommand.ClearCache(includeMediaOnly = false))
            withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                deleteChildren(app.cacheDir)
                runCatching { WebStorage.getInstance().deleteAllData() }
                runCatching { CookieManager.getInstance().flush() }
            }
            refreshCacheSize()
            val after = localState.value.cacheSizeBytes
            val freed = (before - after).coerceAtLeast(0L)
            _snackbarMessage.emit("Cache cleared (${formatBytes(freed)} freed)")
        }
    }

    fun clearImageCssCache() {
        viewModelScope.launch {
            _webViewCommands.tryEmit(WebViewCommand.ClearCache(includeMediaOnly = true))
            withContext(Dispatchers.IO) {
                val app = getApplication<Application>()
                val webCache = File(app.cacheDir, "WebView")
                if (webCache.exists()) {
                    deleteChildren(webCache)
                }
            }
            refreshCacheSize()
            _snackbarMessage.emit("Image & CSS cache cleared")
        }
    }

    fun emitToast(message: String) {
        _snackbarMessage.tryEmit(message)
    }

    private fun folderSize(file: File?): Long {
        if (file == null || !file.exists()) return 0L
        if (file.isFile) return file.length()
        return file.listFiles()?.sumOf { folderSize(it) } ?: 0L
    }

    private fun deleteChildren(dir: File?) {
        if (dir == null || !dir.exists()) return
        dir.listFiles()?.forEach { child ->
            if (child.isDirectory) deleteChildren(child)
            runCatching { child.delete() }
        }
    }

    companion object {
        fun formatBytes(bytes: Long): String {
            return when {
                bytes < 1024L -> "$bytes B"
                bytes < 1024L * 1024L -> String.format(java.util.Locale.US, "%.1f KB", bytes / 1024.0)
                else -> String.format(java.util.Locale.US, "%.2f MB", bytes / (1024.0 * 1024.0))
            }
        }
    }
}
