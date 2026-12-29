package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.hubDataStore: DataStore<Preferences> by preferencesDataStore(name = "gift_claimer_prefs")

data class DeckSettings(
    val autoMode: Boolean = false,
    val omniMode: Boolean = false,
    val filterEnabled: Boolean = false,
    val popupXEnabled: Boolean = true,
    val autoCaptchaOcrEnabled: Boolean = false,
    val multiTapEnabled: Boolean = false,
    val keyboardFullEnabled: Boolean = false,
    val blockLoadingEnabled: Boolean = false,
    val fullUiEnabled: Boolean = true,
    val verticalScrollEnabled: Boolean = true,
    val gridViewEnabled: Boolean = false,
    val darkModeEnabled: Boolean = true,
    val webViewAnimationsEnabled: Boolean = false,
    val multiCodeSelectorEnabled: Boolean = false,
    val autoCrossSessionEnabled: Boolean = false,
    val deckHidden: Boolean = false,
    val defaultAmount: String = "15.00",
    val tgApiId: String = "",
    val tgChannelDefault: String = "",
    val tgApiEnabled: Boolean = false,
    val activeCode: String = "",
    val savedCodesCsv: String = ""
) {
    val queuedCodes: List<String>
        get() = savedCodesCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }.distinct()
}

class AppPreferences(private val context: Context) {
    object Keys {
        val AUTO_MODE = booleanPreferencesKey("auto_mode")
        val OMNI_MODE = booleanPreferencesKey("omni_mode")
        val FILTER_ENABLED = booleanPreferencesKey("filter_enabled")
        val POPUP_X_ENABLED = booleanPreferencesKey("popup_x_enabled")
        val AUTO_CAPTCHA_OCR = booleanPreferencesKey("auto_captcha_ocr")
        val MULTI_TAP = booleanPreferencesKey("multi_tap")
        val KEYBOARD_FULL = booleanPreferencesKey("keyboard_full")
        val BLOCK_LOADING = booleanPreferencesKey("block_loading")
        val FULL_UI = booleanPreferencesKey("full_ui")
        val VERTICAL_SCROLL = booleanPreferencesKey("vertical_scroll")
        val GRID_VIEW = booleanPreferencesKey("grid_view")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val WEBVIEW_ANIMATIONS = booleanPreferencesKey("webview_animations")
        val MULTI_CODE_SELECTOR = booleanPreferencesKey("multi_code_selector")
        val AUTO_CROSS_SESSION = booleanPreferencesKey("auto_cross_session")
        val DECK_HIDDEN = booleanPreferencesKey("deck_hidden")
        val DEFAULT_AMOUNT = stringPreferencesKey("default_amount")
        val TG_API_ID = stringPreferencesKey("tg_api_id")
        val TG_CHANNEL_DEFAULT = stringPreferencesKey("tg_channel_default")
        val TG_API_ENABLED = booleanPreferencesKey("tg_api_enabled")
        val ACTIVE_CODE = stringPreferencesKey("active_code")
        val SAVED_CODES_CSV = stringPreferencesKey("saved_codes_csv")
    }

    val settingsFlow: Flow<DeckSettings> = context.hubDataStore.data.map { prefs ->
        DeckSettings(
            autoMode = prefs[Keys.AUTO_MODE] ?: false,
            omniMode = prefs[Keys.OMNI_MODE] ?: false,
            filterEnabled = prefs[Keys.FILTER_ENABLED] ?: false,
            popupXEnabled = prefs[Keys.POPUP_X_ENABLED] ?: true,
            autoCaptchaOcrEnabled = prefs[Keys.AUTO_CAPTCHA_OCR] ?: false,
            multiTapEnabled = prefs[Keys.MULTI_TAP] ?: false,
            keyboardFullEnabled = prefs[Keys.KEYBOARD_FULL] ?: false,
            blockLoadingEnabled = prefs[Keys.BLOCK_LOADING] ?: false,
            fullUiEnabled = prefs[Keys.FULL_UI] ?: true,
            verticalScrollEnabled = prefs[Keys.VERTICAL_SCROLL] ?: true,
            gridViewEnabled = prefs[Keys.GRID_VIEW] ?: false,
            darkModeEnabled = prefs[Keys.DARK_MODE] ?: true,
            webViewAnimationsEnabled = prefs[Keys.WEBVIEW_ANIMATIONS] ?: false,
            multiCodeSelectorEnabled = prefs[Keys.MULTI_CODE_SELECTOR] ?: false,
            autoCrossSessionEnabled = prefs[Keys.AUTO_CROSS_SESSION] ?: false,
            deckHidden = prefs[Keys.DECK_HIDDEN] ?: false,
            defaultAmount = prefs[Keys.DEFAULT_AMOUNT] ?: "15.00",
            tgApiId = prefs[Keys.TG_API_ID] ?: "",
            tgChannelDefault = prefs[Keys.TG_CHANNEL_DEFAULT] ?: "",
            tgApiEnabled = prefs[Keys.TG_API_ENABLED] ?: false,
            activeCode = prefs[Keys.ACTIVE_CODE] ?: "",
            savedCodesCsv = prefs[Keys.SAVED_CODES_CSV] ?: ""
        )
    }

    suspend fun setBoolean(key: Preferences.Key<Boolean>, value: Boolean) {
        context.hubDataStore.edit { prefs -> prefs[key] = value }
    }

    suspend fun setString(key: Preferences.Key<String>, value: String) {
        context.hubDataStore.edit { prefs -> prefs[key] = value }
    }

    suspend fun updateTgApi(apiId: String, defaultChannel: String, enabled: Boolean) {
        context.hubDataStore.edit { prefs ->
            prefs[Keys.TG_API_ID] = apiId.trim()
            prefs[Keys.TG_CHANNEL_DEFAULT] = defaultChannel.trim()
            prefs[Keys.TG_API_ENABLED] = enabled
        }
    }

    suspend fun updateCodes(active: String, queued: List<String>) {
        context.hubDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_CODE] = active.trim()
            prefs[Keys.SAVED_CODES_CSV] = queued.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(12).joinToString("|")
        }
    }
}
