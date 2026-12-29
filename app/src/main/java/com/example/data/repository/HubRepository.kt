package com.example.data.repository

import androidx.datastore.preferences.core.Preferences
import com.example.data.local.AccountProfileEntity
import com.example.data.local.AppDao
import com.example.data.local.CodeHistoryEntity
import com.example.data.local.TgMonitorEntity
import com.example.data.preferences.AppPreferences
import com.example.data.preferences.DeckSettings
import kotlinx.coroutines.flow.Flow

class HubRepository(
    private val dao: AppDao,
    private val prefs: AppPreferences
) {
    val profiles: Flow<List<AccountProfileEntity>> = dao.observeProfiles()
    val monitors: Flow<List<TgMonitorEntity>> = dao.observeMonitors()
    val history: Flow<List<CodeHistoryEntity>> = dao.observeHistory()
    val settings: Flow<DeckSettings> = prefs.settingsFlow

    suspend fun seedStarterProfilesIfEmpty() {
        if (dao.getProfileCount() == 0) {
            dao.insertProfiles(
                listOf(
                    AccountProfileEntity(
                        name = "Jalwa",
                        accountTag = "Primary Slot",
                        baseUrl = "",
                        accentIndex = 0,
                        isEnabled = true,
                        sortOrder = 0
                    ),
                    AccountProfileEntity(
                        name = "Peldo",
                        accountTag = "Secondary Slot",
                        baseUrl = "",
                        accentIndex = 1,
                        isEnabled = true,
                        sortOrder = 1
                    )
                )
            )
        }
    }

    suspend fun saveProfile(profile: AccountProfileEntity) {
        if (profile.id == 0L) {
            dao.insertProfile(profile)
        } else {
            dao.updateProfile(profile.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun deleteProfile(profile: AccountProfileEntity) = dao.deleteProfile(profile)

    suspend fun saveMonitor(monitor: TgMonitorEntity) {
        if (monitor.id == 0L) {
            dao.insertMonitor(monitor)
        } else {
            dao.updateMonitor(monitor)
        }
    }

    suspend fun deleteMonitor(monitor: TgMonitorEntity) = dao.deleteMonitor(monitor)

    suspend fun logCodeAction(code: String, scope: String, actionLabel: String) {
        if (code.isBlank()) return
        dao.insertHistory(
            CodeHistoryEntity(
                code = code.trim(),
                profileScope = scope,
                actionLabel = actionLabel
            )
        )
    }

    suspend fun deleteHistoryItem(id: Long) = dao.deleteHistoryItem(id)
    suspend fun clearHistory() = dao.clearHistory()

    suspend fun setToggle(key: Preferences.Key<Boolean>, value: Boolean) = prefs.setBoolean(key, value)
    suspend fun setString(key: Preferences.Key<String>, value: String) = prefs.setString(key, value)
    suspend fun updateTgApi(apiId: String, defaultChannel: String, enabled: Boolean) =
        prefs.updateTgApi(apiId, defaultChannel, enabled)
    suspend fun updateCodes(active: String, queued: List<String>) =
        prefs.updateCodes(active, queued)
}
