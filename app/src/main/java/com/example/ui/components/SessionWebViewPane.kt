package com.example.ui.components

import android.annotation.SuppressLint
import android.os.Build
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CloseFullscreen
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.R
import com.example.data.local.AccountProfileEntity
import com.example.data.local.ProfileRoute
import com.example.data.preferences.DeckSettings
import com.example.ui.WebViewCommand
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.TagAmber
import com.example.ui.theme.TagCoral
import com.example.ui.theme.TagCyan
import com.example.ui.theme.TagEmerald
import com.example.ui.theme.TagViolet
import kotlinx.coroutines.flow.SharedFlow
import org.json.JSONObject

fun profileAccentColor(index: Int): Color {
    return when (index % 5) {
        0 -> TagEmerald
        1 -> TagCyan
        2 -> TagAmber
        3 -> TagCoral
        else -> TagViolet
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SessionWebViewPane(
    profile: AccountProfileEntity,
    route: ProfileRoute,
    settings: DeckSettings,
    isActive: Boolean,
    isExpanded: Boolean,
    paneHeight: Dp,
    compact: Boolean,
    commands: SharedFlow<WebViewCommand>,
    onSelectActive: () -> Unit,
    onNavigateRoute: (ProfileRoute) -> Unit,
    onRefresh: () -> Unit,
    onToggleExpand: () -> Unit,
    onEditProfile: () -> Unit,
    onRedeemHere: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = profileAccentColor(profile.accentIndex)
    val resolvedUrl = remember(profile.baseUrl, route, profile.homePath, profile.giftPath, profile.accountPath, profile.gamePath, profile.loginPath) {
        profile.resolveUrl(route)
    }

    var progress by remember { mutableIntStateOf(0) }
    var currentUrlLabel by remember(resolvedUrl) { mutableStateOf(resolvedUrl) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val webViewRef = remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(commands, profile.id, profile.baseUrl) {
        commands.collect { cmd ->
            val wv = webViewRef.value
            when (cmd) {
                is WebViewCommand.NavigateRoute -> {
                    if (cmd.profileId == null || cmd.profileId == profile.id) {
                        val url = profile.resolveUrl(cmd.route)
                        if (url.isNotBlank() && wv != null) {
                            errorMessage = null
                            currentUrlLabel = url
                            wv.loadUrl(url)
                        }
                    }
                }
                is WebViewCommand.Reload -> {
                    if ((cmd.profileId == null || cmd.profileId == profile.id) && wv != null) {
                        errorMessage = null
                        wv.reload()
                    }
                }
                is WebViewCommand.FillCode -> {
                    if ((cmd.profileId == null || cmd.profileId == profile.id) && wv != null) {
                        val escaped = JSONObject.quote(cmd.code)
                        val js = """
                            (function(){
                              var code = $escaped;
                              var inputs = Array.from(document.querySelectorAll('input[type="text"], input[type="search"], input:not([type])'));
                              var target = inputs.find(function(el){
                                var p = (el.placeholder || '').toLowerCase() + ' ' + (el.name || '').toLowerCase();
                                return el.offsetParent !== null && (p.includes('gift') || p.includes('code') || p.includes('redeem') || p.includes('voucher'));
                              }) || inputs.find(function(el){ return el.offsetParent !== null && !el.readOnly; });
                              if (target) {
                                target.focus();
                                var setter = Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value').set;
                                if (setter) { setter.call(target, code); } else { target.value = code; }
                                target.dispatchEvent(new Event('input', { bubbles: true }));
                                target.dispatchEvent(new Event('change', { bubbles: true }));
                              }
                            })();
                        """.trimIndent()
                        wv.evaluateJavascript(js, null)
                    }
                }
                is WebViewCommand.ClearCache -> {
                    wv?.clearCache(!cmd.includeMediaOnly)
                }
                is WebViewCommand.LoadCustomUrl -> {
                    if (cmd.profileId == profile.id && wv != null && cmd.url.isNotBlank()) {
                        errorMessage = null
                        currentUrlLabel = cmd.url
                        wv.loadUrl(cmd.url)
                    }
                }
            }
        }
    }

    DisposableEffect(profile.id) {
        onDispose {
            webViewRef.value?.let { wv ->
                wv.stopLoading()
                wv.destroy()
            }
            webViewRef.value = null
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(paneHeight)
            .testTag("session_pane_${profile.id}")
            .clickable(onClick = onSelectActive),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isActive) 1.5.dp else 1.dp,
            color = if (isActive) accent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outlineVariant
        ),
        tonalElevation = if (isActive) 4.dp else 1.dp
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Pane Header Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                accent.copy(alpha = if (isActive) 0.16f else 0.08f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(start = 12.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (resolvedUrl.isNotBlank()) accent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!compact && profile.accountTag.isNotBlank()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = profile.accountTag,
                                style = MaterialTheme.typography.labelSmall,
                                color = accent,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (!compact) {
                        Text(
                            text = if (resolvedUrl.isNotBlank()) currentUrlLabel else "URL not configured",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("pane_refresh_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("pane_expand_${profile.id}")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.CloseFullscreen else Icons.Rounded.OpenInFull,
                        contentDescription = stringResource(if (isExpanded) R.string.cd_collapse else R.string.cd_expand),
                        tint = if (isExpanded) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (progress in 1..99) {
                LinearProgressIndicator(
                    progress = { progress / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            // Viewport Body
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            ) {
                if (resolvedUrl.isBlank()) {
                    UnconfiguredPanePlaceholder(
                        profile = profile,
                        settings = settings,
                        accent = accent,
                        compact = compact,
                        onEditProfile = onEditProfile,
                        onRedeemHere = onRedeemHere
                    )
                } else {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = {
                            WebView(context).apply {
                                webViewRef.value = this
                                applyWebSettings(this, settings)
                                webChromeClient = object : WebChromeClient() {
                                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                        progress = newProgress
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        if (!url.isNullOrBlank()) currentUrlLabel = url
                                        if (!settings.webViewAnimationsEnabled) {
                                            view?.evaluateJavascript(
                                                "(function(){var s=document.createElement('style');s.innerHTML='*{transition:none!important;animation:none!important;}';document.head&&document.head.appendChild(s);})();",
                                                null
                                            )
                                        }
                                    }

                                    override fun onReceivedError(
                                        view: WebView?,
                                        request: WebResourceRequest?,
                                        error: WebResourceError?
                                    ) {
                                        super.onReceivedError(view, request, error)
                                        if (request?.isForMainFrame == true) {
                                            errorMessage = error?.description?.toString() ?: "Unable to load page"
                                        }
                                    }
                                }
                                loadUrl(resolvedUrl)
                            }
                        },
                        update = { wv ->
                            applyWebSettings(wv, settings)
                            if (wv.url.isNullOrBlank() && errorMessage == null) {
                                wv.loadUrl(resolvedUrl)
                            }
                        }
                    )

                    if (errorMessage != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.94f))
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = errorMessage.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                FilledTonalButton(
                                    onClick = {
                                        errorMessage = null
                                        webViewRef.value?.loadUrl(resolvedUrl)
                                    },
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text("Retry", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            // Compact Pane Footer Route Controls
            if (!compact) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val quickRoutes = listOf(
                        ProfileRoute.HOME to Icons.Rounded.Home,
                        ProfileRoute.GIFT to Icons.Rounded.CardGiftcard,
                        ProfileRoute.WINGO to Icons.Rounded.SportsEsports,
                        ProfileRoute.ACCOUNT to Icons.Rounded.AccountCircle
                    )
                    quickRoutes.forEach { (r, icon) ->
                        val selected = route == r
                        IconButton(
                            onClick = { onNavigateRoute(r) },
                            modifier = Modifier.testTag("pane_route_${profile.id}_${r.name.lowercase()}")
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = r.label,
                                tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = onRedeemHere,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = accent.copy(alpha = 0.16f),
                            contentColor = accent
                        ),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("pane_redeem_${profile.id}")
                    ) {
                        Text(
                            text = "Fill Code",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnconfiguredPanePlaceholder(
    profile: AccountProfileEntity,
    settings: DeckSettings,
    accent: Color,
    compact: Boolean,
    onEditProfile: () -> Unit,
    onRedeemHere: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.06f),
                        MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            )
            .padding(if (compact) 10.dp else 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 34.dp else 44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Language,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(if (compact) 18.dp else 22.dp)
                )
            }
            Text(
                text = if (compact) "${profile.name} Ready" else "${profile.name} Session Ready",
                style = if (compact) MaterialTheme.typography.labelLarge else MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact) {
                Text(
                    text = "Add your site URL to launch a live isolated WebView session.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
            if (settings.activeCode.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = settings.activeCode,
                        fontFamily = JetBrainsMonoFamily,
                        fontSize = if (compact) 10.sp else 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(
                    onClick = onEditProfile,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = accent.copy(alpha = 0.18f),
                        contentColor = accent
                    ),
                    contentPadding = PaddingValues(horizontal = if (compact) 10.dp else 14.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("pane_set_url_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Set URL",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
                if (!compact && settings.activeCode.isNotBlank()) {
                    FilledTonalButton(
                        onClick = onRedeemHere,
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Log Code",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun applyWebSettings(webView: WebView, deckSettings: DeckSettings) {
    webView.settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowFileAccess = false
        allowContentAccess = false
        useWideViewPort = true
        loadWithOverviewMode = true
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        blockNetworkImage = deckSettings.blockLoadingEnabled
        loadsImagesAutomatically = !deckSettings.blockLoadingEnabled
        javaScriptCanOpenWindowsAutomatically = !deckSettings.popupXEnabled
        setSupportMultipleWindows(false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            isAlgorithmicDarkeningAllowed = deckSettings.darkModeEnabled
        }
    }
}
